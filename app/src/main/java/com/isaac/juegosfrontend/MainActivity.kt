package com.isaac.juegosfrontend

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/* -------------------------
   Utilidad HTTP (Backend)
-------------------------- */
suspend fun httpGet(url: String): String {
    return withContext(Dispatchers.IO) {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.inputStream.bufferedReader().readText()
    }
}

/* -------------------------
   Navegación
-------------------------- */
enum class Screen {
    HOME,
    PAR_IMPAR,
    PIEDRA_PAPEL_TIJERA
}

/* -------------------------
   Activity principal
-------------------------- */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JuegosApp()
        }
    }
}

@Composable
fun JuegosApp() {
    var currentScreen by remember { mutableStateOf(Screen.HOME) }

    when (currentScreen) {
        Screen.HOME -> HomeScreen(
            onParImparClick = { currentScreen = Screen.PAR_IMPAR },
            onPPTClick = { currentScreen = Screen.PIEDRA_PAPEL_TIJERA }
        )

        Screen.PAR_IMPAR -> ParImparScreen(
            onBack = { currentScreen = Screen.HOME }
        )

        Screen.PIEDRA_PAPEL_TIJERA -> PiedraPapelTijeraScreen(
            onBack = { currentScreen = Screen.HOME }
        )
    }
}

/* -------------------------
   Pantalla Home
-------------------------- */
@Composable
fun HomeScreen(
    onParImparClick: () -> Unit,
    onPPTClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Juegos App 🎮", fontSize = 28.sp)

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onParImparClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Par o Impar")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onPPTClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Piedra, Papel o Tijera")
        }
    }
}

/* -------------------------
   Par o Impar (Backend)
-------------------------- */
@Composable
fun ParImparScreen(onBack: () -> Unit) {

    var numero by remember { mutableStateOf("") }
    var resultado by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Par o Impar", fontSize = 26.sp)

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = numero,
            onValueChange = { numero = it },
            label = { Text("Número") }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            GlobalScope.launch {
                val response =
                    httpGet("http://localhost:8080/api/par-impar?numero=$numero")
                resultado = response
            }
        }) {
            Text("Consultar")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(resultado)

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = onBack) {
            Text("Volver")
        }
    }
}

/* -------------------------
   Piedra, Papel o Tijera
-------------------------- */
@Composable
fun PiedraPapelTijeraScreen(onBack: () -> Unit) {

    var resultado by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Piedra, Papel o Tijera", fontSize = 26.sp)

        Spacer(modifier = Modifier.height(16.dp))

        listOf("piedra", "papel", "tijera").forEach { opcion ->
            Button(
                onClick = {
                    GlobalScope.launch {
                        val response = httpGet(
                            "http://localhost:8080/piedra-papel-tijera?eleccionUsuario=$opcion"
                        )
                        resultado = response
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(opcion.capitalize())
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(resultado)

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = onBack) {
            Text("Volver")
        }
    }
}
