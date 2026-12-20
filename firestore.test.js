const test = require('node:test');
const fs = require('node:fs');
const assert = require('node:assert/strict');
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require('@firebase/rules-unit-testing');

const PROJECT_ID = 'gen-lang-client-0678293646';
const DB_ID = 'ai-studio-android-arnabear-af1ecd18-3c14-4bf5-b676-d402b8b7c1f9';
const ADMIN_EMAIL = 'banglag819@gmail.com';

let testEnv;

test.before(async () => {
  const rules = fs.readFileSync('firestore.rules', 'utf8');
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      databaseId: DB_ID,
      host: '127.0.0.1',
      port: 8085,
    },
  });
});

test.beforeEach(async () => {
  await testEnv.clearFirestore();
});

test.after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

function makeUserDb(uid, token = {}) {
  return testEnv.authenticatedContext(uid, token).firestore();
}

function makePastTimestamp(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function makeFutureTimestamp(offsetMs = 60 * 60 * 1000) {
  return new Date(Date.now() + offsetMs);
}

function validUserProfile(uid, email, overrides = {}) {
  const ts = makePastTimestamp();
  return {
    userId: uid,
    displayName: 'Arnab User',
    email,
    photoUrl: 'https://lh3.googleusercontent.com/a/example-photo',
    demoCoins: 0,
    videosCompleted: 0,
    withdrawRequestCount: 0,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validVideoPayload(ownerUid, overrides = {}) {
  const ts = makePastTimestamp();
  return {
    title: 'প্রকৃতির সুন্দর দৃশ্য',
    description: 'Authorized Pexels nature clip',
    videoUrl: 'https://www.pexels.com/video/nature-clip-12345/',
    thumbnailUrl: 'https://images.pexels.com/photos/12345/nature.jpeg',
    sourceType: 'PEXELS',
    category: 'প্রকৃতি',
    creatorName: 'Pexels Creator',
    sponsored: false,
    published: true,
    rightsConfirmed: true,
    createdBy: ownerUid,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

// ---------------------------------------------------------------------------
// 1. Unauthenticated access denied everywhere
// ---------------------------------------------------------------------------
test('unauthenticated users are denied read and write everywhere', async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection('users').doc('u1').get());
  await assertFails(unauth.collection('users').doc('u1').set(validUserProfile('u1', 'u1@test.com')));
  await assertFails(unauth.collection('managedVideos').doc('v1').get());
  await assertFails(unauth.collection('managedVideos').where('published', '==', true).get());
  await assertFails(unauth.collection('admins').doc('u1').get());
});

// ---------------------------------------------------------------------------
// 2. User profile & wallet strict isolation
// ---------------------------------------------------------------------------
test('user can create and read own profile, cannot read/write another user wallet', async () => {
  const aliceDb = makeUserDb('alice', { email: 'alice@test.com', email_verified: true });
  const bobDb = makeUserDb('bob', { email: 'bob@test.com', email_verified: true });

  await assertSucceeds(aliceDb.collection('users').doc('alice').set(validUserProfile('alice', 'alice@test.com')));
  await assertSucceeds(aliceDb.collection('users').doc('alice').get());

  // Cannot list /users (prevents PII leakage)
  await assertFails(aliceDb.collection('users').get());

  // Cross-user isolation
  await assertFails(bobDb.collection('users').doc('alice').get());
  await assertFails(
    bobDb.collection('users').doc('alice').update({
      demoCoins: 2,
      videosCompleted: 1,
      updatedAt: makePastTimestamp(1000),
    })
  );
  await assertFails(
    bobDb.collection('users').doc('alice').collection('activities').get()
  );
  await assertFails(
    bobDb.collection('users').doc('alice').collection('claimedVideos').doc('vid1').set({
      userId: 'alice',
      videoId: 'vid1',
      coinsAwarded: 2,
      claimedAt: makePastTimestamp(),
    })
  );
});

// ---------------------------------------------------------------------------
// 3. Wallet integrity, coin-to-video ratio, reset & immutability
// ---------------------------------------------------------------------------
test('wallet enforces 0 initial coins, +2 coin / +1 video step, createdAt immutability, and reset', async () => {
  const aliceDb = makeUserDb('alice', { email: 'alice@test.com', email_verified: true });
  const aliceRef = aliceDb.collection('users').doc('alice');

  // Cannot initialize wallet with free coins
  await assertFails(
    aliceRef.set(validUserProfile('alice', 'alice@test.com', { demoCoins: 100, videosCompleted: 50 }))
  );

  // Reject ghost / shadow fields and @DocumentId "id" field
  await assertFails(
    aliceRef.set({ ...validUserProfile('alice', 'alice@test.com'), id: 'alice' })
  );
  await assertFails(
    aliceRef.set({ ...validUserProfile('alice', 'alice@test.com'), role: 'admin' })
  );

  // Reject future timestamps
  await assertFails(
    aliceRef.set(validUserProfile('alice', 'alice@test.com', { createdAt: makeFutureTimestamp() }))
  );

  // Valid create
  const createdTs = makePastTimestamp(10000);
  await assertSucceeds(
    aliceRef.set(validUserProfile('alice', 'alice@test.com', { createdAt: createdTs, updatedAt: createdTs }))
  );

  // Cannot mint arbitrary coins
  await assertFails(
    aliceRef.update({ demoCoins: 1000, videosCompleted: 500, updatedAt: makePastTimestamp(1000) })
  );
  // Cannot break demoCoins == videosCompleted * 2 ratio
  await assertFails(
    aliceRef.update({ demoCoins: 5, videosCompleted: 1, updatedAt: makePastTimestamp(1000) })
  );
  // Cannot mutate createdAt
  await assertFails(
    aliceRef.update({ createdAt: makePastTimestamp(2000), updatedAt: makePastTimestamp(1000) })
  );

  // Valid +2 demo coin / +1 video increment
  await assertSucceeds(
    aliceRef.update({ demoCoins: 2, videosCompleted: 1, updatedAt: makePastTimestamp(1000) })
  );

  // Cannot submit withdraw step before 1000 coins
  await assertFails(
    aliceRef.update({ withdrawRequestCount: 1, updatedAt: makePastTimestamp(500) })
  );

  // Valid reset back to 0
  await assertSucceeds(
    aliceRef.update({
      demoCoins: 0,
      videosCompleted: 0,
      withdrawRequestCount: 0,
      updatedAt: makePastTimestamp(100),
    })
  );

  // Delete denied on user profile
  await assertFails(aliceRef.delete());
});

// ---------------------------------------------------------------------------
// 4. Activities & once-per-video claim locks
// ---------------------------------------------------------------------------
test('activities are immutable and claimedVideos blocks duplicate reward claims', async () => {
  const aliceDb = makeUserDb('alice', { email: 'alice@test.com', email_verified: true });
  const activitiesRef = aliceDb.collection('users').doc('alice').collection('activities');
  const claimedRef = aliceDb.collection('users').doc('alice').collection('claimedVideos');

  // Valid EARN activity
  await assertSucceeds(
    activitiesRef.doc('act_1').set({
      userId: 'alice',
      type: 'EARN',
      coinsDelta: 2,
      amountBdt: 0.2,
      paymentMethod: '',
      phoneNumber: '',
      title: 'ভিডিও দেখা সম্পন্ন',
      createdAt: makePastTimestamp(),
    })
  );

  // Wrong coin amount rejected
  await assertFails(
    activitiesRef.doc('act_bad').set({
      userId: 'alice',
      type: 'EARN',
      coinsDelta: 50,
      amountBdt: 5.0,
      paymentMethod: '',
      phoneNumber: '',
      title: 'Fake reward',
      createdAt: makePastTimestamp(),
    })
  );

  // Withdraw below 100 BDT rejected
  await assertFails(
    activitiesRef.doc('act_bad_wd').set({
      userId: 'alice',
      type: 'WITHDRAW_DEMO',
      coinsDelta: 0,
      amountBdt: 10.0,
      paymentMethod: 'বিকাশ',
      phoneNumber: '01700000000',
      title: 'বিকাশ ডেমো উত্তোলন',
      createdAt: makePastTimestamp(),
    })
  );

  // Valid withdraw >= 100 BDT
  await assertSucceeds(
    activitiesRef.doc('act_wd').set({
      userId: 'alice',
      type: 'WITHDRAW_DEMO',
      coinsDelta: 0,
      amountBdt: 100.0,
      paymentMethod: 'বিকাশ',
      phoneNumber: '01700000000',
      title: 'বিকাশ ডেমো উত্তোলন',
      createdAt: makePastTimestamp(),
    })
  );

  // Cannot update activity record
  await assertFails(activitiesRef.doc('act_1').update({ title: 'Tampered' }));

  // First claim succeeds
  await assertSucceeds(
    claimedRef.doc('video_abc').set({
      userId: 'alice',
      videoId: 'video_abc',
      coinsAwarded: 2,
      claimedAt: makePastTimestamp(),
    })
  );

  // Updating existing claim fails (no overwrite / duplicate claim)
  await assertFails(
    claimedRef.doc('video_abc').update({ coinsAwarded: 2 })
  );

  // Owner can reset (delete) activities and claimedVideos
  await assertSucceeds(activitiesRef.doc('act_1').delete());
  await assertSucceeds(claimedRef.doc('video_abc').delete());
});

// ---------------------------------------------------------------------------
// 5. Managed Videos: published read vs draft isolation & verified admin CRUD
// ---------------------------------------------------------------------------
test('regular users read only published videos; spoofed admin denied; verified admin has full CRUD', async () => {
  const adminDb = makeUserDb('admin_uid', { email: ADMIN_EMAIL, email_verified: true });
  const spoofAdminDb = makeUserDb('spoof_uid', { email: ADMIN_EMAIL, email_verified: false });
  const regularDb = makeUserDb('alice', { email: 'alice@test.com', email_verified: true });

  // Admin creates published and draft videos
  await assertSucceeds(
    adminDb.collection('managedVideos').doc('pub_1').set(validVideoPayload('admin_uid', { published: true }))
  );
  await assertSucceeds(
    adminDb.collection('managedVideos').doc('draft_1').set(validVideoPayload('admin_uid', { published: false }))
  );

  // Regular user can list published videos
  const pubSnap = await assertSucceeds(
    regularDb.collection('managedVideos').where('published', '==', true).get()
  );
  assert.equal(pubSnap.size, 1);

  // Regular user CANNOT list all videos (would expose drafts) or get draft doc
  await assertFails(regularDb.collection('managedVideos').get());
  await assertFails(regularDb.collection('managedVideos').doc('draft_1').get());

  // Regular user and unverified spoofed admin CANNOT write videos
  await assertFails(
    regularDb.collection('managedVideos').doc('bad_1').set(validVideoPayload('alice'))
  );
  await assertFails(
    spoofAdminDb.collection('managedVideos').doc('bad_2').set(validVideoPayload('spoof_uid'))
  );
  await assertFails(regularDb.collection('managedVideos').doc('pub_1').delete());

  // Admin rejects http:// (non-HTTPS) URL and unconfirmed rights
  await assertFails(
    adminDb.collection('managedVideos').doc('bad_http').set(
      validVideoPayload('admin_uid', { videoUrl: 'http://example.com/v.mp4' })
    )
  );
  await assertFails(
    adminDb.collection('managedVideos').doc('bad_rights').set(
      validVideoPayload('admin_uid', { rightsConfirmed: false })
    )
  );

  // Admin can list all, update (keeping createdAt/createdBy immutable), and delete
  const allSnap = await assertSucceeds(adminDb.collection('managedVideos').get());
  assert.equal(allSnap.size, 2);

  await assertSucceeds(
    adminDb.collection('managedVideos').doc('draft_1').update({
      published: true,
      updatedAt: makePastTimestamp(500),
    })
  );
  await assertFails(
    adminDb.collection('managedVideos').doc('draft_1').update({
      createdBy: 'someone_else',
      updatedAt: makePastTimestamp(500),
    })
  );
  await assertSucceeds(adminDb.collection('managedVideos').doc('draft_1').delete());
});

// ---------------------------------------------------------------------------
// 6. Demo Withdrawal Requests: owner privacy, 1000-coin min, admin review
// ---------------------------------------------------------------------------
test('withdrawal requests enforce owner privacy, 1000-coin min, DEMO ONLY, and admin-only review', async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const aliceDb = makeUserDb('alice', { email: 'alice@test.com', email_verified: true });
  const bobDb = makeUserDb('bob', { email: 'bob@test.com', email_verified: true });
  const adminDb = makeUserDb('admin_uid', { email: ADMIN_EMAIL, email_verified: true });
  const spoofAdminDb = makeUserDb('spoof_uid', { email: ADMIN_EMAIL, email_verified: false });

  const ts = makePastTimestamp(5000);
  const validReq = (uid, email, overrides = {}) => ({
    userId: uid,
    userDisplayName: 'Alice Demo',
    userEmail: email,
    paymentMethod: 'বিকাশ',
    demoNumber: '01700000000',
    coinsRequested: 1000,
    amountBdt: 100.0,
    status: 'PENDING',
    demoOnly: true,
    adminNote: '',
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  });

  // Unauthenticated denied
  await assertFails(unauth.collection('withdrawalRequests').get());
  await assertFails(unauth.collection('withdrawalRequests').doc('w1').set(validReq('u1', 'u1@test.com')));

  // Below 1000 coins denied
  await assertFails(
    aliceDb.collection('withdrawalRequests').doc('w_low').set(
      validReq('alice', 'alice@test.com', { coinsRequested: 500, amountBdt: 50.0 })
    )
  );

  // Spoofed APPROVED status or demoOnly: false denied on create
  await assertFails(
    aliceDb.collection('withdrawalRequests').doc('w_spoof').set(
      validReq('alice', 'alice@test.com', { status: 'APPROVED' })
    )
  );
  await assertFails(
    aliceDb.collection('withdrawalRequests').doc('w_real').set(
      validReq('alice', 'alice@test.com', { demoOnly: false })
    )
  );

  // Mismatched amount vs coins denied
  await assertFails(
    aliceDb.collection('withdrawalRequests').doc('w_mismatch').set(
      validReq('alice', 'alice@test.com', { coinsRequested: 1000, amountBdt: 500.0 })
    )
  );

  // Invalid payment method denied
  await assertFails(
    aliceDb.collection('withdrawalRequests').doc('w_bad_method').set(
      validReq('alice', 'alice@test.com', { paymentMethod: 'Bank' })
    )
  );

  // Invalid demo phone number formats denied
  await assertFails(
    aliceDb.collection('withdrawalRequests').doc('w_bad_num_alpha').set(
      validReq('alice', 'alice@test.com', { demoNumber: 'abc' })
    )
  );
  await assertFails(
    aliceDb.collection('withdrawalRequests').doc('w_bad_num_short').set(
      validReq('alice', 'alice@test.com', { demoNumber: '12345' })
    )
  );
  await assertFails(
    aliceDb.collection('withdrawalRequests').doc('w_bad_num_prefix').set(
      validReq('alice', 'alice@test.com', { demoNumber: '01100000000' })
    )
  );

  // Valid Nagad PENDING create succeeds
  await assertSucceeds(
    aliceDb.collection('withdrawalRequests').doc('w_alice_nagad').set(
      validReq('alice', 'alice@test.com', { paymentMethod: 'নগদ', demoNumber: '01800000000' })
    )
  );
  await assertSucceeds(aliceDb.collection('withdrawalRequests').doc('w_alice_nagad').delete());

  // Valid bKash PENDING create succeeds
  await assertSucceeds(
    aliceDb.collection('withdrawalRequests').doc('w_alice_1').set(validReq('alice', 'alice@test.com'))
  );

  // Alice can query her own requests; cannot list all or read Bob's
  const aliceSnap = await assertSucceeds(
    aliceDb.collection('withdrawalRequests').where('userId', '==', 'alice').get()
  );
  assert.equal(aliceSnap.size, 1);
  await assertFails(aliceDb.collection('withdrawalRequests').get());
  await assertFails(bobDb.collection('withdrawalRequests').doc('w_alice_1').get());
  await assertFails(bobDb.collection('withdrawalRequests').where('userId', '==', 'alice').get());

  // Regular user & spoofed admin CANNOT approve or reject
  await assertFails(
    aliceDb.collection('withdrawalRequests').doc('w_alice_1').update({
      status: 'APPROVED',
      adminNote: 'self approve',
      reviewedBy: 'alice',
      reviewedAt: makePastTimestamp(500),
      updatedAt: makePastTimestamp(500),
    })
  );
  await assertFails(
    spoofAdminDb.collection('withdrawalRequests').doc('w_alice_1').update({
      status: 'APPROVED',
      adminNote: 'spoof',
      reviewedBy: 'spoof_uid',
      reviewedAt: makePastTimestamp(500),
      updatedAt: makePastTimestamp(500),
    })
  );

  // Verified admin can list all and update status to APPROVED / REJECTED
  const adminSnap = await assertSucceeds(adminDb.collection('withdrawalRequests').get());
  assert.equal(adminSnap.size, 1);

  await assertSucceeds(
    adminDb.collection('withdrawalRequests').doc('w_alice_1').update({
      status: 'APPROVED',
      adminNote: 'ডেমো যাচাই সম্পন্ন',
      reviewedBy: 'admin_uid',
      reviewedAt: makePastTimestamp(500),
      updatedAt: makePastTimestamp(500),
    })
  );

  // Admin cannot tamper with immutable request fields (e.g., coinsRequested or demoOnly)
  await assertFails(
    adminDb.collection('withdrawalRequests').doc('w_alice_1').update({
      coinsRequested: 9999,
      status: 'REJECTED',
      adminNote: 'tamper',
      reviewedBy: 'admin_uid',
      reviewedAt: makePastTimestamp(200),
      updatedAt: makePastTimestamp(200),
    })
  );

  // Owner can delete own request on demo reset; Bob cannot
  await assertFails(bobDb.collection('withdrawalRequests').doc('w_alice_1').delete());
  await assertSucceeds(aliceDb.collection('withdrawalRequests').doc('w_alice_1').delete());
});

// ---------------------------------------------------------------------------
// 7. Admin Dashboard Analytics: admin-only read on users & collectionGroups
// ---------------------------------------------------------------------------
test('admin dashboard reads allowed strictly for verified admin; regular and spoofed users denied', async () => {
  const aliceDb = makeUserDb('alice', { email: 'alice@test.com', email_verified: true });
  const bobDb = makeUserDb('bob', { email: 'bob@test.com', email_verified: true });
  const adminDb = makeUserDb('admin_uid', { email: ADMIN_EMAIL, email_verified: true });
  const spoofAdminDb = makeUserDb('spoof_uid', { email: ADMIN_EMAIL, email_verified: false });

  await assertSucceeds(aliceDb.collection('users').doc('alice').set(validUserProfile('alice', 'alice@test.com')));
  await assertSucceeds(bobDb.collection('users').doc('bob').set(validUserProfile('bob', 'bob@test.com')));

  await assertSucceeds(
    aliceDb.collection('users').doc('alice').collection('activities').doc('act_1').set({
      userId: 'alice',
      type: 'EARN',
      coinsDelta: 2,
      amountBdt: 0.2,
      paymentMethod: '',
      phoneNumber: '',
      title: 'ভিডিও দেখা সম্পন্ন',
      createdAt: makePastTimestamp(),
    })
  );
  await assertSucceeds(
    aliceDb.collection('users').doc('alice').collection('claimedVideos').doc('vid_1').set({
      userId: 'alice',
      videoId: 'vid_1',
      coinsAwarded: 2,
      claimedAt: makePastTimestamp(),
    })
  );

  // Regular users and spoofed admin CANNOT list /users or collectionGroups
  await assertFails(aliceDb.collection('users').get());
  await assertFails(spoofAdminDb.collection('users').get());
  await assertFails(aliceDb.collectionGroup('activities').get());
  await assertFails(spoofAdminDb.collectionGroup('activities').get());
  await assertFails(bobDb.collectionGroup('claimedVideos').get());

  // Verified admin CAN read all three (read-only)
  const usersSnap = await assertSucceeds(adminDb.collection('users').get());
  assert.equal(usersSnap.size, 2);

  const actSnap = await assertSucceeds(adminDb.collectionGroup('activities').get());
  assert.equal(actSnap.size, 1);

  const claimSnap = await assertSucceeds(adminDb.collectionGroup('claimedVideos').get());
  assert.equal(claimSnap.size, 1);

  // Admin still CANNOT mutate a user's personal wallet balance
  await assertFails(
    adminDb.collection('users').doc('alice').update({
      demoCoins: 1000,
      videosCompleted: 500,
      updatedAt: makePastTimestamp(100),
    })
  );
});

// ---------------------------------------------------------------------------
// 8. Profile Editing & Support Tickets privacy / validation / admin reply
// ---------------------------------------------------------------------------
test('profile edit updates displayName/bio safely; support tickets stay private with admin-only reply', async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const aliceDb = makeUserDb('alice', { email: 'alice@test.com', email_verified: true });
  const bobDb = makeUserDb('bob', { email: 'bob@test.com', email_verified: true });
  const adminDb = makeUserDb('admin_uid', { email: ADMIN_EMAIL, email_verified: true });
  const spoofAdminDb = makeUserDb('spoof_uid', { email: ADMIN_EMAIL, email_verified: false });

  await assertSucceeds(
    aliceDb.collection('users').doc('alice').set(validUserProfile('alice', 'alice@test.com'))
  );

  // Valid profile edit (displayName + bio) without mutating wallet or createdAt
  await assertSucceeds(
    aliceDb.collection('users').doc('alice').update({
      displayName: 'Alice Rahman',
      bio: 'Arnab Earn demo tester from Dhaka',
      updatedAt: makePastTimestamp(200),
    })
  );

  // Reject overlong bio (> 160 chars) or blank displayName
  await assertFails(
    aliceDb.collection('users').doc('alice').update({
      bio: 'a'.repeat(161),
      updatedAt: makePastTimestamp(100),
    })
  );
  await assertFails(
    aliceDb.collection('users').doc('alice').update({
      displayName: '',
      updatedAt: makePastTimestamp(100),
    })
  );
  await assertFails(
    aliceDb.collection('users').doc('alice').update({
      displayName: '   ',
      updatedAt: makePastTimestamp(100),
    })
  );
  // Bengali Unicode displayName must be accepted
  await assertSucceeds(
    aliceDb.collection('users').doc('alice').update({
      displayName: 'অর্নব ইউজার',
      updatedAt: makePastTimestamp(50),
    })
  );

  // Support tickets
  const ts = makePastTimestamp(3000);
  const validTicket = (uid, email, overrides = {}) => ({
    userId: uid,
    userDisplayName: 'Alice Rahman',
    userEmail: email,
    category: 'DEMO_COINS',
    subject: 'ডেমো কয়েন সম্পর্কে প্রশ্ন',
    message: 'আমার ডেমো কয়েন ব্যালেন্স কীভাবে হিসাব হয় জানতে চাই।',
    status: 'OPEN',
    demoOnly: true,
    adminReply: '',
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  });

  // Unauthenticated denied
  await assertFails(unauth.collection('supportTickets').doc('t1').set(validTicket('u1', 'u1@test.com')));
  await assertFails(unauth.collection('supportTickets').get());

  // Invalid category, short message, spoofed status, demoOnly false denied
  await assertFails(
    aliceDb.collection('supportTickets').doc('t_bad_cat').set(
      validTicket('alice', 'alice@test.com', { category: 'PAYMENTS' })
    )
  );
  await assertFails(
    aliceDb.collection('supportTickets').doc('t_short').set(
      validTicket('alice', 'alice@test.com', { message: 'short' })
    )
  );
  await assertFails(
    aliceDb.collection('supportTickets').doc('t_spoof').set(
      validTicket('alice', 'alice@test.com', { status: 'RESOLVED' })
    )
  );
  await assertFails(
    aliceDb.collection('supportTickets').doc('t_real').set(
      validTicket('alice', 'alice@test.com', { demoOnly: false })
    )
  );

  // Valid ticket create succeeds
  await assertSucceeds(
    aliceDb.collection('supportTickets').doc('t_alice_1').set(validTicket('alice', 'alice@test.com'))
  );

  // Owner can query own tickets; cannot list all or let Bob read
  const aliceTickets = await assertSucceeds(
    aliceDb.collection('supportTickets').where('userId', '==', 'alice').get()
  );
  assert.equal(aliceTickets.size, 1);
  await assertFails(aliceDb.collection('supportTickets').get());
  await assertFails(bobDb.collection('supportTickets').doc('t_alice_1').get());
  await assertFails(bobDb.collection('supportTickets').where('userId', '==', 'alice').get());

  // Regular user & spoofed admin cannot reply or change status
  await assertFails(
    aliceDb.collection('supportTickets').doc('t_alice_1').update({
      status: 'RESOLVED',
      adminReply: 'self resolve',
      repliedBy: 'alice',
      repliedAt: makePastTimestamp(500),
      updatedAt: makePastTimestamp(500),
    })
  );
  await assertFails(
    spoofAdminDb.collection('supportTickets').doc('t_alice_1').update({
      status: 'RESOLVED',
      adminReply: 'spoof',
      repliedBy: 'spoof_uid',
      repliedAt: makePastTimestamp(500),
      updatedAt: makePastTimestamp(500),
    })
  );

  // Verified admin can read all and reply safely without mutating user message
  const adminTickets = await assertSucceeds(adminDb.collection('supportTickets').get());
  assert.equal(adminTickets.size, 1);

  await assertSucceeds(
    adminDb.collection('supportTickets').doc('t_alice_1').update({
      status: 'RESOLVED',
      adminReply: '১০০০ ডেমো কয়েন = ১০০.০০ টাকা (DEMO ONLY)।',
      repliedBy: 'admin_uid',
      repliedAt: makePastTimestamp(400),
      updatedAt: makePastTimestamp(400),
    })
  );
  await assertFails(
    adminDb.collection('supportTickets').doc('t_alice_1').update({
      message: 'tampered',
      status: 'RESOLVED',
      adminReply: 'ok',
      repliedBy: 'admin_uid',
      repliedAt: makePastTimestamp(300),
      updatedAt: makePastTimestamp(300),
    })
  );

  // Bob cannot delete Alice's ticket; Alice can
  await assertFails(bobDb.collection('supportTickets').doc('t_alice_1').delete());
  await assertSucceeds(aliceDb.collection('supportTickets').doc('t_alice_1').delete());
});
