package com.example.reportarecinto_backend.controller;

import com.example.reportarecinto_backend.model.Reporte;
import com.example.reportarecinto_backend.repository.ReporteRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reportes")
@CrossOrigin(origins = "*")
public class ReporteController {

    private final ReporteRepository repository;

    public ReporteController(ReporteRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Reporte> obtenerTodos() {
        return repository.findAll();
    }

    @PostMapping
    public Reporte crearReporte(@RequestBody Reporte reporte) {
        return repository.save(reporte);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Reporte> actualizarReporte(@PathVariable String id, @RequestBody Reporte detalles) {
        return repository.findById(id)
                .map(reporte -> {
                    reporte.setEstado(detalles.getEstado());
                    reporte.setRespuestaAdmin(detalles.getRespuestaAdmin());
                    return ResponseEntity.ok(repository.save(reporte));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarReporte(@PathVariable String id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}