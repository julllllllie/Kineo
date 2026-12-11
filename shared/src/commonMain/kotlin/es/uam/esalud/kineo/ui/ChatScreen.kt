package es.uam.esalud.kineo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import es.uam.esalud.kineo.datos.Mensaje

@Composable
fun ChatScreen(
    titulo: String,
    mensajes: List<Mensaje>,
    miUid: String,
    onEnviar: (String) -> Unit,
    onVolver: () -> Unit
) {
    var texto by remember { mutableStateOf("") }
    val estado = rememberLazyListState()

    LaunchedEffect(mensajes.size) {
        if (mensajes.isNotEmpty()) estado.animateScrollToItem(mensajes.size - 1)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        TextButton(onClick = onVolver) { Text("← Volver") }
        Text(titulo, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))

        LazyColumn(
            state = estado,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (mensajes.isEmpty()) {
                item { Text("Todavía no hay mensajes. Escribe el primero.") }
            }
            items(mensajes) { m ->
                val mio = m.autorUid == miUid
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (mio) Alignment.End else Alignment.Start
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (mio) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (!mio) Text(m.autorNombre, style = MaterialTheme.typography.labelSmall)
                            Text(m.texto)
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = texto,
                onValueChange = { texto = it },
                label = { Text("Mensaje") },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = { onEnviar(texto.trim()); texto = "" },
                enabled = texto.isNotBlank()
            ) { Text("Enviar") }
        }
    }
}