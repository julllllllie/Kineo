package es.uam.esalud.kineo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import es.uam.esalud.kineo.logica.formatearTiempo
import kotlinx.coroutines.delay

@Composable
fun CronometroEjercicio(duracionSegundos: Int) {
    var restante by remember { mutableStateOf(duracionSegundos) }
    var activo by remember { mutableStateOf(false) }
    val avisador = remember { Avisador() }

    LaunchedEffect(activo) {
        if (activo) {
            avisador.avisar() // inicio
            while (restante > 0) {
                delay(1000)
                restante--
            }
            activo = false
            avisador.avisar() // fin
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(formatearTiempo(restante), style = MaterialTheme.typography.displayMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { if (restante == 0) restante = duracionSegundos; activo = true },
                enabled = !activo
            ) { Text("Iniciar") }
            OutlinedButton(
                onClick = { activo = false; restante = duracionSegundos },
                enabled = activo || restante != duracionSegundos
            ) { Text("Reiniciar") }
        }
    }
}