package com.skillpulse.app.ui.screens.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.skillpulse.app.data.model.UserProfile
import com.skillpulse.app.ui.components.CornerWaveBackground
import com.skillpulse.app.ui.components.SkillPulseBookMarkIcon
import com.skillpulse.app.ui.components.SkillPulseWordmark
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    currentUser: UserProfile?,
    onNavigateToSignIn: () -> Unit,
    onNavigateToIntroQuiz: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val latestUser by rememberUpdatedState(currentUser)

    LaunchedEffect(Unit) {
        delay(1200)
        val user = latestUser
        when {
            user == null -> onNavigateToSignIn()
            !user.onboardingCompleted -> onNavigateToIntroQuiz()
            else -> onNavigateToHome()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CornerWaveBackground(showTopLeft = true, showBottomRight = true)
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            SkillPulseBookMarkIcon(
                size = 104.dp,
                modifier = Modifier.offset(x = 6.dp)
            )
            Spacer(Modifier.height(6.dp))
            SkillPulseWordmark(fontSizeSp = 53)
        }
    }
}
