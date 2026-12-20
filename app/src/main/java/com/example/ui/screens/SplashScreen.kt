package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CoinGoldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.PureWhite

@Composable
fun SplashScreen(modifier: Modifier = Modifier) {
  val logoScale = remember { Animatable(0.84f) }
  val contentAlpha = remember { Animatable(0f) }
  val splashEmerald = colorResource(id = R.color.splash_emerald)

  LaunchedEffect(Unit) {
    logoScale.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
    )
  }
  LaunchedEffect(Unit) {
    contentAlpha.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
    )
  }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(EmeraldDeep, splashEmerald, EmeraldDeep)
          )
        )
        .safeDrawingPadding()
        .testTag("splash_screen"),
  ) {
    Column(
      modifier =
        Modifier.align(Alignment.Center)
          .fillMaxWidth()
          .widthIn(max = 420.dp)
          .padding(horizontal = 32.dp)
          .alpha(contentAlpha.value),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Surface(
        modifier =
          Modifier.size(144.dp)
            .scale(logoScale.value)
            .testTag("splash_logo"),
        shape = CircleShape,
        color = splashEmerald,
        border = BorderStroke(2.dp, CoinGoldBright.copy(alpha = 0.78f)),
        shadowElevation = 12.dp,
      ) {
        Image(
          painter = painterResource(id = R.drawable.ic_ae_logo_mark),
          contentDescription = stringResource(R.string.cd_app_logo),
          contentScale = ContentScale.Fit,
          modifier = Modifier.fillMaxSize().clip(CircleShape),
        )
      }

      Spacer(modifier = Modifier.height(22.dp))

      Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineLarge,
        color = PureWhite,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = stringResource(R.string.demo_mode_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = PureWhite.copy(alpha = 0.86f),
        textAlign = TextAlign.Center,
      )
    }

    Surface(
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .padding(horizontal = 24.dp, vertical = 28.dp)
          .alpha(contentAlpha.value),
      shape = RoundedCornerShape(50),
      color = PureWhite.copy(alpha = 0.14f),
      border = BorderStroke(1.dp, CoinGoldBright.copy(alpha = 0.45f)),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = stringResource(R.string.demo_only_badge),
          style = MaterialTheme.typography.labelSmall,
          color = CoinGoldBright,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = stringResource(R.string.demo_badge),
          style = MaterialTheme.typography.labelSmall,
          color = PureWhite.copy(alpha = 0.9f),
        )
      }
    }
  }
}
