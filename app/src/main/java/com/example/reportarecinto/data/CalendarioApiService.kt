package com.example.reportarecinto.data

import com.example.reportarecinto.model.EventoCalendario
import retrofit2.http.GET
import retrofit2.http.Path

interface CalendarioApiService {

    @GET("api/v3/PublicHolidays/{anio}/{pais}")
    suspend fun obtenerFeriados(
        @Path("anio") anio: Int = 2026,
        @Path("pais") pais: String = "CL"
    ): List<EventoCalendario>
}