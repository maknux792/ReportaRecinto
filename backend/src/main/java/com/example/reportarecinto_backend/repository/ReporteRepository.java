package com.example.reportarecinto_backend.repository;

import com.example.reportarecinto_backend.model.Reporte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReporteRepository extends JpaRepository<Reporte, String> {
}