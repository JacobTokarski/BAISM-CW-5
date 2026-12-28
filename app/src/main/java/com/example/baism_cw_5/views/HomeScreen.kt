package com.example.baism_cw_5.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.baism_cw_5.Colors

@Composable
fun HomeScreen() {
    var statusText by remember { mutableStateOf("Status: Oczekiwanie na akcję użytkownika") }
    var ciphertextText by remember { mutableStateOf("") }
    var plaintextText by remember { mutableStateOf("") }

    HomeScreenContent(
        statusText = statusText,
        ciphertextText = ciphertextText,
        plaintextText = plaintextText,
        onRegisterClick = {
            statusText = "" // na razie zostawiamy empty
        },
        onGetSecretClick = {
            statusText = "" // na razie zostawiamy empty
        },
        onGetMessageClick = {
            statusText = "" // na razie zostawiamy empty
        }
    )
}

@Composable
fun HomeScreenContent(
   statusText: String,
   ciphertextText: String,
   plaintextText: String,
   onRegisterClick: () -> Unit,
   onGetSecretClick: () -> Unit,
   onGetMessageClick: () -> Unit,
) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize(),
        contentColor = Colors.BackgroundColor
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Text(
                text = "Szyfrowanie hybrydowe",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Colors.UniversalColor
            )

            Surface(
                color = Colors.ProgressBarColor,
                shape = RoundedCornerShape(15.dp),
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Text(
                    text = statusText,
                    color = Colors.UniversalColor,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .padding(12.dp)
                )
            }

            Button(
                onClick = onRegisterClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Colors.UniversalColor
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Text(
                    text = "1. Generuj i wyślij klucz publiczny",
                    color = Color.White
                )
            }

            Button(
                onClick = onGetSecretClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Colors.ButtonColor
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Text(
                    text = "2. Odbierz wspólny sekret AES",
                    color = Color.White
                )
            }

            Button(
                onClick = onGetMessageClick,
                colors = ButtonDefaults.buttonColors(containerColor = Colors.ButtonColor_v2),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("3. Odbierz i odszyfruj wiadomość", color = Color.White)
            }

            Spacer(modifier = Modifier.height(5.dp))

            OutlinedTextField(
                value = ciphertextText,
                onValueChange = {},
                readOnly = true,
                label = {
                    Text(
                        text = "Zaszyfrowana wiadomość (Base64: IV || ciphertext || tag)"
                    )
                },
                placeholder = {
                    Text(
                        text = "Tutaj pojawi się odebrany szyfrogram"
                    )
                },
                minLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Colors.CardSurfaceColor,
                    unfocusedContainerColor = Colors.CardSurfaceColor,
                    focusedBorderColor = Colors.UniversalColor,
                    focusedLabelColor = Colors.UniversalColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
            )

            OutlinedTextField(
                value = plaintextText,
                onValueChange = {},
                readOnly = true,
                label = {
                    Text(
                        text = "Odszyfrowana wiadomość (AES-GCM)"
                    )
                },
                placeholder = {
                    Text(
                        text = "Tutaj pojawi się odszyfrowana treść"
                    )
                },
                minLines = 2,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Colors.CardSurfaceColor,
                    unfocusedContainerColor = Colors.CardSurfaceColor,
                    focusedBorderColor = Colors.ProgressBarColor,
                    focusedLabelColor = Colors.ProgressBarColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
            )
        }
    }
}