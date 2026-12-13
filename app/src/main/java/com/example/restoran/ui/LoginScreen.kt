package com.example.restoran.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.restoran.vm.LoginViewModel

@Composable
fun LoginScreen(vm: LoginViewModel) {
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, androidx.compose.ui.Alignment.CenterVertically)
    ) {
        Text("\uD83C\uDF7D\uFE0F", style = MaterialTheme.typography.displayLarge)
        Text("Restoran", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
        Text("Masuk sebagai pelayan untuk mencatat pesanan.")
        OutlinedTextField(user, { user = it }, label = { Text("Username") },
            singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(pass, { pass = it }, label = { Text("Kata sandi") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = { vm.login(user.trim(), pass) },
            enabled = !vm.loading && user.isNotBlank() && pass.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (vm.loading) "Memeriksa..." else "Masuk") }
        vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}
