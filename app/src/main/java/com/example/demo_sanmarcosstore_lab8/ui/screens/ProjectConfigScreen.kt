package com.example.demo_sanmarcosstore_lab8.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectConfigScreen(
    currentSlug: String,
    onBack: () -> Unit,
    onSave: (
        slug: String,
        onResult: (Boolean) -> Unit
    ) -> Unit
) {
    var slug by remember {
        mutableStateOf(currentSlug)
    }

    var slugError by remember {
        mutableStateOf("")
    }

    var generalError by remember {
        mutableStateOf("")
    }

    var saving by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(currentSlug) {
        slug = currentSlug
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Configuración del proyecto")
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack
                    ) {
                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp)
        ) {
            Text(
                text = "PROJECT_SLUG",
                style =
                    MaterialTheme.typography.headlineSmall
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text =
                    "El slug identifica el proyecto de Platform API " +
                            "que utilizarán el registro y el inicio de sesión.",
                style =
                    MaterialTheme.typography.bodyMedium,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            OutlinedTextField(
                value = slug,
                onValueChange = {
                    slug = it.lowercase()

                    if (slugError.isNotEmpty()) {
                        slugError = ""
                    }

                    if (generalError.isNotEmpty()) {
                        generalError = ""
                    }
                },
                label = {
                    Text("Slug del proyecto")
                },
                placeholder = {
                    Text("layout_example")
                },
                singleLine = true,
                enabled = !saving,
                isError = slugError.isNotEmpty(),
                supportingText = {
                    if (slugError.isNotEmpty()) {
                        Text(
                            text = slugError,
                            color =
                                MaterialTheme.colorScheme.error
                        )
                    } else {
                        Text(
                            "Ejemplo: layout_example"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            if (generalError.isNotEmpty()) {
                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Text(
                    text = generalError,
                    color =
                        MaterialTheme.colorScheme.error
                )
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            Button(
                onClick = {
                    val normalizedSlug =
                        slug.trim().lowercase()

                    val validationMessage =
                        validateProjectSlug(
                            normalizedSlug
                        )

                    if (validationMessage != null) {
                        slugError = validationMessage
                        return@Button
                    }

                    slugError = ""
                    generalError = ""
                    saving = true

                    onSave(
                        normalizedSlug
                    ) { success ->

                        saving = false

                        if (!success) {
                            generalError =
                                "No se pudo guardar el slug."
                        }
                    }
                },
                enabled =
                    !saving &&
                            slug.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (saving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        color =
                            MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Guardar configuración")
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            Text(
                text = "Slug actualmente guardado:",
                style =
                    MaterialTheme.typography.labelMedium
            )

            Text(
                text = currentSlug,
                style =
                    MaterialTheme.typography.bodyLarge,
                color =
                    MaterialTheme.colorScheme.primary
            )
        }
    }
}

private fun validateProjectSlug(
    slug: String
): String? {
    if (slug.isBlank()) {
        return "El slug es obligatorio."
    }

    if (slug.length !in 2..63) {
        return "El slug debe tener entre 2 y 63 caracteres."
    }

    val validSlug =
        Regex("^[a-z0-9][a-z0-9_-]*$")

    if (!validSlug.matches(slug)) {
        return "Usa solo minúsculas, números, guion o guion bajo."
    }

    return null
}