package com.pam.fintrack.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pam.fintrack.R
import com.pam.fintrack.ui.components.FintrackTextField
import com.pam.fintrack.ui.components.GoogleAuthButton
import com.pam.fintrack.ui.theme.*

@Composable
fun LoginScreen(
    onLoginClick: (String, String) -> Unit,
    onGoogleLoginClick: () -> Unit,
    onNavigateToRegister: () -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PR05)
            .verticalScroll(rememberScrollState())
    ) {
        // Header Biru Atas
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.logo_mark),
                    contentDescription = "Logo Fintrack",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Fintrack",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Kelola keuanganmu jadi lebih mudah",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                lineHeight = 32.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Catat pemasukan & pengeluaran, pantau saldomu kapan saja.",
                style = MaterialTheme.typography.bodyMedium,
                color = PR02
            )
        }

        // Card Putih Form Masuk
        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp)
            ) {
                Text(
                    text = "Masuk",
                    style = MaterialTheme.typography.headlineMedium,
                    color = NE09
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Masuk ke akunmu untuk melanjutkan",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NE06
                )

                Spacer(modifier = Modifier.height(22.dp))
                FintrackTextField(
                    label = "Email",
                    value = email,
                    onValueChange = { email = it },
                    placeholder = "contoh@email.com",
                    leadingIcon = Icons.Outlined.Email
                )

                Spacer(modifier = Modifier.height(16.dp))
                FintrackTextField(
                    label = "Password",
                    value = password,
                    onValueChange = { password = it },
                    placeholder = "Masukkan password",
                    leadingIcon = Icons.Outlined.Lock,
                    isPassword = true
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Lupa password?",
                    style = MaterialTheme.typography.labelMedium,
                    color = PR05,
                    modifier = Modifier
                        .align(Alignment.End)
                        .clickable { }
                )

                // Tampilkan pesan error dari Supabase / Google Sign-In jika gagal
                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = DR00
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { onLoginClick(email.trim(), password) },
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
                            text = "Masuk",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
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

                Spacer(modifier = Modifier.height(20.dp))
                GoogleAuthButton(
                    text = "Lanjutkan dengan Google",
                    onClick = onGoogleLoginClick
                )

                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Belum punya akun? ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NE06
                    )
                    Text(
                        text = "Daftar",
                        style = MaterialTheme.typography.labelMedium,
                        color = PR05,
                        modifier = Modifier.clickable { onNavigateToRegister() }
                    )
                }
            }
        }
    }
}