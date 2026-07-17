package com.example.demo_sanmarcosstore_lab8.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.demo_sanmarcosstore_lab8.model.productosDePrueba
import com.example.demo_sanmarcosstore_lab8.ui.components.ProductoItem

@Composable
fun TiendaScreen() {
    var busqueda by remember { mutableStateOf("") }
    var mostrarFormulario by remember { mutableStateOf(false) }

    val productosFiltrados = productosDePrueba.filter { producto ->
        producto.nombre.contains(busqueda, ignoreCase = true) ||
                producto.categoria.contains(busqueda, ignoreCase = true)
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                label = {
                    Text("Buscar producto")
                },
                placeholder = {
                    Text("Ej: Café, Chocolate…")
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Buscar"
                    )
                },
                supportingText = {
                    Text("Escribe para filtrar la lista")
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    )
            )

            if (mostrarFormulario) {
                FormularioRapido()
            }

            if (productosFiltrados.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No se encontraron productos",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = productosFiltrados,
                        key = { producto -> producto.id }
                    ) { producto ->
                        ProductoItem(
                            producto = producto
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                mostrarFormulario = !mostrarFormulario
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Agregar producto"
            )
        }
    }
}

@Composable
private fun FormularioRapido() {
    var nombreProducto by remember { mutableStateOf("") }

    val esError = nombreProducto.length > 30

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Agregar producto rápido",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            OutlinedTextField(
                value = nombreProducto,
                onValueChange = {
                    nombreProducto = it
                },
                label = {
                    Text("Nombre del producto")
                },
                supportingText = {
                    if (esError) {
                        Text(
                            text = "Máximo 30 caracteres",
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        Text(
                            text = "${nombreProducto.length}/30"
                        )
                    }
                },
                trailingIcon = {
                    if (esError) {
                        Icon(
                            imageVector = Icons.Filled.Error,
                            contentDescription = "Error de longitud",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                },
                isError = esError,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Text(
                text = "Acciones: los 5 niveles de énfasis",
                style = MaterialTheme.typography.labelMedium
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Button(
                    onClick = {
                        // Guardar producto
                    },
                    enabled = nombreProducto.isNotBlank() && !esError,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Guardar",
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                FilledTonalButton(
                    onClick = {
                        // Guardar como borrador
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Borrador",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ElevatedButton(
                    onClick = {
                        // Mostrar vista previa
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Vista previa",
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                OutlinedButton(
                    onClick = {
                        nombreProducto = ""
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Limpiar",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            TextButton(
                onClick = {
                    nombreProducto = ""
                }
            ) {
                Text("Cancelar")
            }
        }
    }
}