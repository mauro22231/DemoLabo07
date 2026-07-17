package com.example.demo_sanmarcosstore_lab8.model

data class Producto(
    val id: Int,
    val nombre: String,
    val precio: String,
    val categoria: String,
    val favorito: Boolean = false
)

val productosDePrueba = listOf(
    Producto(
        id = 1,
        nombre = "Café Premium 500g",
        precio = "S/ 45.00",
        categoria = "Bebidas",
        favorito = true
    ),
    Producto(
        id = 2,
        nombre = "Chocolate artesanal 70%",
        precio = "S/ 28.00",
        categoria = "Dulces"
    ),
    Producto(
        id = 3,
        nombre = "Pan de masa madre",
        precio = "S/ 18.00",
        categoria = "Panadería"
    ),
    Producto(
        id = 4,
        nombre = "Miel de abeja orgánica",
        precio = "S/ 35.00",
        categoria = "Endulzantes",
        favorito = true
    ),
    Producto(
        id = 5,
        nombre = "Mermelada de fresa",
        precio = "S/ 22.00",
        categoria = "Conservas"
    ),
    Producto(
        id = 6,
        nombre = "Té verde matcha",
        precio = "S/ 55.00",
        categoria = "Bebidas"
    ),
    Producto(
        id = 7,
        nombre = "Galletas de avena",
        precio = "S/ 15.00",
        categoria = "Dulces"
    ),
    Producto(
        id = 8,
        nombre = "Aceite de oliva extra virgen",
        precio = "S/ 68.00",
        categoria = "Aceites"
    )
)