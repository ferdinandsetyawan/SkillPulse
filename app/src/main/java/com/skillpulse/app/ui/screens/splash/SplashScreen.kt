package com.skillpulse.app.ui.screens.splash

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
    LaunchedEffect(Unit) {
        delay(900)
        when {
            currentUser == null -> onNavigateToSignIn()
            !currentUser.onboardingCompleted -> onNavigateToIntroQuiz()
            else -> onNavigateToHome()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CornerWaveBackground(showTopLeft = true, showBottomRight = true)
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            SkillPulseBookMarkIcon(size = 88.dp)
            Spacer(Modifier.height(8.dp))
            SkillPulseWordmark(fontSizeSp = 53)
            Spacer(Modifier.height(26.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(26.dp),
                strokeWidth = 2.5.dp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
