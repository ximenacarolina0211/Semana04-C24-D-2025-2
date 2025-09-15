package com.example.laboratorio04

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.laboratorio04.ui.theme.Laboratorio04Theme
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Laboratorio04Theme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            "Registro rápido",
                            style = MaterialTheme.typography.headlineSmall
                        )

                        RegistrationScreen()

                        // Usar HorizontalDivider (Divider esta deprecado en Material3)
                        HorizontalDivider()

                        CountersScreen()

                        // Usar HorizontalDivider
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
fun LabelAndField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    isPassword: Boolean = false,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    validator: ((String) -> String?)? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelLarge)

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline)
                .padding(2.dp),
            placeholder = { if (placeholder.isNotEmpty()) Text(placeholder) },
            singleLine = singleLine,
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = keyboardOptions
        )

        if (validator != null) {
            val error = validator(value)
            if (!error.isNullOrEmpty()) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun RegistrationScreen() {
    val context = LocalContext.current
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var subscribeNewsletter by rememberSaveable { mutableStateOf(false) }
    var showResult by rememberSaveable { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LabelAndField(
            label = "Nombre",
            value = name,
            onValueChange = { name = it },
            placeholder = "Ingresa tu nombre",
            validator = { if (it.isBlank()) "Nombre obligatorio" else null }
        )

        LabelAndField(
            label = "Correo",
            value = email,
            onValueChange = { email = it },
            placeholder = "ejemplo@correo.com",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Done
            ),
            validator = {
                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(it).matches())
                    "Email inválido" else null
            }
        )

        // Toggle para suscripción al boletín
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Suscribirme al boletín",
                style = MaterialTheme.typography.bodyLarge
            )
            Switch(
                checked = subscribeNewsletter,
                onCheckedChange = { subscribeNewsletter = it }
            )
        }

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val nameErr = if (name.isBlank()) "Nombre obligatorio" else null
                val emailErr = if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) "Email inválido" else null

                if (nameErr == null && emailErr == null) {
                    showResult = true
                    Toast.makeText(context, "Registro exitoso", Toast.LENGTH_SHORT).show()
                } else {
                    val errores = listOfNotNull(nameErr, emailErr).joinToString("; ")
                    Toast.makeText(context, "Errores: $errores", Toast.LENGTH_LONG).show()
                }
            }
        ) {
            Text("Registrar")
        }

        // Panel de resultado con modifiers en orden correcto
        if (showResult) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline)
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "RESULTADO",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Nombre: $name",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Email: $email",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Boletín: ${if (subscribeNewsletter) "Sí" else "No"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun CountersScreen() {
    var ephemeralCount by remember { mutableIntStateOf(0) }      // no persiste al rotar
    var persistentCount by rememberSaveable { mutableIntStateOf(0) } // persiste tras rotar
    var blocked by rememberSaveable { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Comparando estados", style = MaterialTheme.typography.titleMedium)

        // Card principal con los contadores
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Contador Ephemeral (remember)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ephemeral (remember): $ephemeralCount",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Button(
                        onClick = { if (!blocked) ephemeralCount = ephemeralCount + 1 },
                        enabled = !blocked,
                        modifier = Modifier.size(48.dp)
                    ) { 
                        Text("+1") 
                    }
                }

                // Contador Persistente (rememberSaveable)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Persistente (rememberSaveable): $persistentCount",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Button(
                        onClick = { if (!blocked) persistentCount = persistentCount + 1 },
                        enabled = !blocked,
                        modifier = Modifier.size(48.dp)
                    ) { 
                        Text("+1") 
                    }
                }
            }
        }

        // Instrucción para rotar pantalla
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("🔄", style = MaterialTheme.typography.bodyLarge)
            Text(
                "Rota la pantalla y observa qué contador se reinicia.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Botón de bloqueo/desbloqueo
        Button(
            onClick = { blocked = !blocked },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (blocked) "Desbloquear" else "Bloquear contadores")
        }

        // Mensaje de bloqueo
        if (blocked) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("🚫", style = MaterialTheme.typography.bodyLarge)
                Text(
                    "Contador bloqueado",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}