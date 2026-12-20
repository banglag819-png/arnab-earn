package com.example.data

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

data class AdminUserSummary(
  val uid: String,
  val displayName: String,
  val email: String,
  val demoCoins: Long,
  val videosCompleted: Long,
  val withdrawRequestCount: Long,
  val createdAtMillis: Long,
)

data class PeriodActivityStat(
  val key: String,
  val label: String,
  val videosEarned: Int,
  val demoCoinsDistributed: Long,
  val withdrawRequests: Int,
)

data class AdminAnalyticsSnapshot(
  val users: List<AdminUserSummary> = emptyList(),
  val totalVideosWatched: Long = 0L,
  val totalDemoCoinsDistributed: Long = 0L,
  val dailyStats: List<PeriodActivityStat> = emptyList(),
  val monthlyStats: List<PeriodActivityStat> = emptyList(),
  val videoClaimsById: Map<String, Pair<Int, Long>> = emptyMap(),
  val fetchedAtMillis: Long = System.currentTimeMillis(),
)

class FirestoreAdminRepository(
  private val firestore: FirebaseFirestore,
) {
  suspend fun loadAdminAnalytics(): Result<AdminAnalyticsSnapshot> {
    return try {
      val usersSnap = firestore.collection("users").get().await()
      val users =
        usersSnap.documents
          .map { doc ->
            val data = doc.data.orEmpty()
            val created =
              doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            AdminUserSummary(
              uid = doc.id,
              displayName = (data["displayName"] as? String).orEmpty().ifBlank { "Arnab User" },
              email = (data["email"] as? String).orEmpty(),
              demoCoins = (data["demoCoins"] as? Number)?.toLong() ?: 0L,
              videosCompleted = (data["videosCompleted"] as? Number)?.toLong() ?: 0L,
              withdrawRequestCount = (data["withdrawRequestCount"] as? Number)?.toLong() ?: 0L,
              createdAtMillis = created?.toDate()?.time ?: System.currentTimeMillis(),
            )
          }
          .sortedByDescending { it.demoCoins }

      val totalVideosFromUsers = users.sumOf { it.videosCompleted }
      val totalCoinsFromUsers = users.sumOf { it.demoCoins }

      val activitiesSnap = firestore.collectionGroup("activities").get().await()
      val claimsSnap = firestore.collectionGroup("claimedVideos").get().await()

      val dayKeyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
      val dayLabelFormat = SimpleDateFormat("dd/MM", Locale.US)
      val monthKeyFormat = SimpleDateFormat("yyyy-MM", Locale.US)
      val monthLabelFormat = SimpleDateFormat("MMM", Locale.US)

      // Prepare last 7 days buckets (oldest -> newest)
      val dayBuckets = LinkedHashMap<String, MutablePeriodBucket>()
      val dayCal = Calendar.getInstance()
      dayCal.add(Calendar.DAY_OF_YEAR, -6)
      repeat(7) {
        val date = dayCal.time
        dayBuckets[dayKeyFormat.format(date)] = MutablePeriodBucket(dayLabelFormat.format(date))
        dayCal.add(Calendar.DAY_OF_YEAR, 1)
      }

      // Prepare last 6 months buckets (oldest -> newest)
      val monthBuckets = LinkedHashMap<String, MutablePeriodBucket>()
      val monthCal = Calendar.getInstance()
      monthCal.set(Calendar.DAY_OF_MONTH, 1)
      monthCal.add(Calendar.MONTH, -5)
      repeat(6) {
        val date = monthCal.time
        monthBuckets[monthKeyFormat.format(date)] = MutablePeriodBucket(monthLabelFormat.format(date))
        monthCal.add(Calendar.MONTH, 1)
      }

      var earnActivitiesCount = 0L
      var earnCoinsCount = 0L

      activitiesSnap.documents.forEach { doc ->
        val data = doc.data ?: return@forEach
        val type = data["type"] as? String ?: return@forEach
        val coins = (data["coinsDelta"] as? Number)?.toLong() ?: 0L
        val ts =
          doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            ?.toDate() ?: Date()
        val dayKey = dayKeyFormat.format(ts)
        val monthKey = monthKeyFormat.format(ts)

        if (type == ActivityType.EARN) {
          earnActivitiesCount += 1L
          earnCoinsCount += coins
          dayBuckets[dayKey]?.let {
            it.videosEarned += 1
            it.demoCoins += coins
          }
          monthBuckets[monthKey]?.let {
            it.videosEarned += 1
            it.demoCoins += coins
          }
        } else if (type == ActivityType.WITHDRAW_DEMO) {
          dayBuckets[dayKey]?.let { it.withdrawRequests += 1 }
          monthBuckets[monthKey]?.let { it.withdrawRequests += 1 }
        }
      }

      // Aggregate per-video unique claims and demo coins distributed
      val claimsMap = mutableMapOf<String, Pair<Int, Long>>()
      claimsSnap.documents.forEach { doc ->
        val data = doc.data ?: return@forEach
        val videoId = (data["videoId"] as? String)?.ifBlank { doc.id } ?: doc.id
        val coins = (data["coinsAwarded"] as? Number)?.toLong() ?: 2L
        val prev = claimsMap[videoId] ?: (0 to 0L)
        claimsMap[videoId] = (prev.first + 1) to (prev.second + coins)
      }

      Result.success(
        AdminAnalyticsSnapshot(
          users = users,
          totalVideosWatched = maxOf(totalVideosFromUsers, earnActivitiesCount),
          totalDemoCoinsDistributed = maxOf(totalCoinsFromUsers, earnCoinsCount),
          dailyStats =
            dayBuckets.entries.map { (k, v) ->
              PeriodActivityStat(
                key = k,
                label = v.label,
                videosEarned = v.videosEarned,
                demoCoinsDistributed = v.demoCoins,
                withdrawRequests = v.withdrawRequests,
              )
            },
          monthlyStats =
            monthBuckets.entries.map { (k, v) ->
              PeriodActivityStat(
                key = k,
                label = v.label,
                videosEarned = v.videosEarned,
                demoCoinsDistributed = v.demoCoins,
                withdrawRequests = v.withdrawRequests,
              )
            },
          videoClaimsById = claimsMap,
          fetchedAtMillis = System.currentTimeMillis(),
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.LIST, "admin_dashboard_analytics")
      Result.failure(e)
    }
  }

  private class MutablePeriodBucket(
    val label: String,
    var videosEarned: Int = 0,
    var demoCoins: Long = 0L,
    var withdrawRequests: Int = 0,
  )
}
