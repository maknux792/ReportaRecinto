package com.example.reportarecinto.model

data class EventoCalendario(
    val id: String = "",
    val date: String = "",
    val localName: String = "",
    val name: String = "",
    val tipo: String = "Feriado Oficial",
    val esManual: Boolean = false
)