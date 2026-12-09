package com.pam.fintrack.ui.auth

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pam.fintrack.ui.theme.PR02
import com.pam.fintrack.ui.theme.PR05
import kotlinx.coroutines.delay
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.pam.fintrack.R

@Composable
fun SplashScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToHome: () -> Unit,
    isLoggedIn: Boolean = false
) {
    LaunchedEffect(Unit) {
        delay(2000L)
        if (isLoggedIn) onNavigateToHome() else onNavigateToLogin()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "dots")
    val activeDot by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "activeDot"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PR05)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_mark),
                contentDescription = "Logo Fintrack",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(92.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Fintrack",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Track Every Rupiah.",
                style = MaterialTheme.typography.bodyLarge,
                color = PR02
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in 0..2) {
                    val alpha = if (activeDot.toInt() == i) 1f else 0.35f
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = alpha))
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "v1.0.0",
                style = MaterialTheme.typography.bodySmall,
                color = PR02
            )
        }
    }
}