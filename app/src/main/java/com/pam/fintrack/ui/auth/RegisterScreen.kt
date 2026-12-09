package com.pam.fintrack.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pam.fintrack.ui.components.FintrackTextField
import com.pam.fintrack.ui.components.GoogleAuthButton
import com.pam.fintrack.ui.theme.*

@Composable
fun RegisterScreen(
    onBackClick: () -> Unit,
    onRegisterClick: (String, String, String, String) -> Unit,
    onGoogleRegisterClick: () -> Unit,
    onNavigateToLogin: () -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null
) {
    var fullName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.offset(x = (-10).dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(PR01.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = NE09,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Buat akun baru",
            style = MaterialTheme.typography.headlineMedium,
            color = NE09
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Daftar gratis dan mulai catat keuanganmu.",
            style = MaterialTheme.typography.bodyMedium,
            color = NE06
        )

        Spacer(modifier = Modifier.height(22.dp))
        FintrackTextField(
            label = "Nama lengkap",
            value = fullName,
            onValueChange = { fullName = it },
            placeholder = "Masukkan nama lengkap",
            leadingIcon = Icons.Outlined.Person
        )

        Spacer(modifier = Modifier.height(14.dp))
        FintrackTextField(
            label = "Email",
            value = email,
            onValueChange = { email = it },
            placeholder = "contoh@email.com",
            leadingIcon = Icons.Outlined.Email
        )

        Spacer(modifier = Modifier.height(14.dp))
        FintrackTextField(
            label = "Password",
            value = password,
            onValueChange = { password = it },
            placeholder = "Minimal 8 karakter",
            leadingIcon = Icons.Outlined.Lock,
            isPassword = true
        )

        Spacer(modifier = Modifier.height(14.dp))
        FintrackTextField(
            label = "Konfirmasi password",
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            placeholder = "Ulangi password",
            leadingIcon = Icons.Outlined.Lock,
            isPassword = true
        )

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = DR00
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { onRegisterClick(fullName.trim(), email.trim(), password, confirmPassword) },
            enabled = !isLoading,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PR05),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Text(
                    text = "Daftar",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = NE02)
            Text(
                text = "atau",
                style = MaterialTheme.typography.bodySmall,
                color = NE05,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = NE02)
        }

        Spacer(modifier = Modifier.height(18.dp))
        GoogleAuthButton(
            text = "Daftar dengan Google",
            onClick = onGoogleRegisterClick
        )

        Spacer(modifier = Modifier.height(22.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Sudah punya akun? ",
                style = MaterialTheme.typography.bodyMedium,
                color = NE06
            )
            Text(
                text = "Masuk",
                style = MaterialTheme.typography.labelMedium,
                color = PR05,
                modifier = Modifier.clickable { onNavigateToLogin() }
            )
        }
    }
}