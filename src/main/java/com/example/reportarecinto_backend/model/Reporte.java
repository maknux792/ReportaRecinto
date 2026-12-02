package com.example.reportarecinto_backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "reportes")
public class Reporte {

    @Id
    private String id;
    private String titulo;
    private String nombreUsuario;
    private String correoUsuario;
    private String lugar;

    @Column(length = 1000)
    private String descripcion;
    private String prioridad;

    @Column(length = 1000)
    private String fotoUri;
    private String estado;

    @Column(length = 1000)
    private String respuestaAdmin;

    @Column(length = 1000)
    private String solucion;
    private Long fechaCreacionMs;

    public Reporte() {
    }

    @PrePersist
    public void generarIdSiEsNulo() {
        if (this.id == null || this.id.isBlank()) {
            this.id = UUID.randomUUID().toString();
        }
        if (this.fechaCreacionMs == null) {
            this.fechaCreacionMs = System.currentTimeMillis();
        }
        if (this.estado == null || this.estado.isBlank()) {
            this.estado = "Pendiente";
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    public String getCorreoUsuario() { return correoUsuario; }
    public void setCorreoUsuario(String correoUsuario) { this.correoUsuario = correoUsuario; }

    public String getLugar() { return lugar; }
    public void setLugar(String lugar) { this.lugar = lugar; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getPrioridad() { return prioridad; }
    public void setPrioridad(String prioridad) { this.prioridad = prioridad; }

    public String getFotoUri() { return fotoUri; }
    public void setFotoUri(String fotoUri) { this.fotoUri = fotoUri; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getRespuestaAdmin() { return respuestaAdmin; }
    public void setRespuestaAdmin(String respuestaAdmin) { this.respuestaAdmin = respuestaAdmin; }

    public Long getFechaCreacionMs() { return fechaCreacionMs; }
    public void setFechaCreacionMs(Long fechaCreacionMs) { this.fechaCreacionMs = fechaCreacionMs; }
}