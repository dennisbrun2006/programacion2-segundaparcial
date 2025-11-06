package com.uninorte.clienteapp

data class ClienteRequest(
    val ci: String,
    val nombreCompleto: String,
    val direccion: String,
    val telefono: String
)
