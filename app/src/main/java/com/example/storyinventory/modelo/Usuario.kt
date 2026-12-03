package com.example.storyinventory.modelo

// datos que escribe la persona al iniciar sesion o al registrar un usuario
// la contrasena aqui va en texto normal, solo se guarda cifrada en la base de datos
data class Usuario(
    val nombreUsuario: String,
    val contrasena: String
)
