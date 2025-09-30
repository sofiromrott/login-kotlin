package com.example.login_user

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.password
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.login_user.ui.theme.LoginUserTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LoginUserTheme {
                LoginApp()
            }
        }
    }
}

@Composable
fun LoginApp() {
    var currentScreen by remember { mutableStateOf(Screen.Login) }
    var loggedInUser by remember { mutableStateOf<User?>(null) }

    // Datos de prueba
    val testUser = User("Pedro Pe", "pedro@pe.com.ar", "abc123")

    Scaffold { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            when (currentScreen) {
                Screen.Login -> LoginScreen(
                    onLoginSuccess = { email, password ->
                        if (email == testUser.email && password == testUser.password) {
                            loggedInUser = testUser
                            currentScreen = Screen.Welcome
                            true // Indica que el login fue exitoso
                        } else {
                            // Mostrar mensaje de error (se maneja dentro de LoginScreen)
                            false // Indica que el login falló
                        }
                    }
                )
                Screen.Welcome -> WelcomeScreen(user = loggedInUser, onLogout = {
                    loggedInUser = null
                    currentScreen = Screen.Login
                   }
                )
            }
        }
    }
}

enum class Screen {
    Login,
    Welcome
}

data class User(val name: String, val email: String, val password: String) // No almacenar contraseñas en texto plano en producción

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(onLoginSuccess: (String, String) -> Boolean) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Iniciar Sesión", fontSize = 24.sp, modifier = Modifier.padding(bottom = 24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it; showError = false },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it; showError = false },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val loginSuccessful = onLoginSuccess(email, password)
                if (!loginSuccessful) {
                    showError = true
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ingresar")
        }

        if (showError) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Email o contraseña incorrectos",
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
fun WelcomeScreen(user: User?, onLogout: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image (
            painter = painterResource(id = R.drawable.happyandroid),
            contentDescription = "Android feliz de bienvenida",      // Descripción para accesibilidad
            modifier = Modifier
            .size(150.dp) // Ajusta el tamaño como desees
            .padding(bottom = 24.dp)
        )

        Text(
            text = "¡Bienvenido!",
            fontSize = 32.sp, // Tamaño grande para el título
            style = MaterialTheme.typography.headlineLarge // Estilo de título
        )
        Spacer(modifier = Modifier.height(16.dp))
        user?.let {
            Text(
                text = it.name,
                fontSize = 20.sp, // Tamaño más pequeño para el nombre
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { onLogout() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cerrar Sesión")
        }
    }
}

@Preview(showBackground = true, name = "Login Screen Preview")
@Composable
fun LoginScreenPreview() {
    LoginUserTheme {
        LoginScreen(onLoginSuccess = { _, _ -> false }) // Simula un fallo de login para el preview
    }
}

@Preview(showBackground = true, name = "Welcome Screen Preview")
@Composable
fun WelcomeScreenPreview() {
    LoginUserTheme {
        WelcomeScreen(user = User("Pedro Pe", "pedro@pe.com.ar", "abc123"),
                      onLogout = {}
        )
    }
}

