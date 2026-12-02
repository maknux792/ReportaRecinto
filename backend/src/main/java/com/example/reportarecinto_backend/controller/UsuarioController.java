package com.example.reportarecinto_backend.controller;

import com.example.reportarecinto_backend.model.Usuario;
import com.example.reportarecinto_backend.repository.UsuarioRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

    private final UsuarioRepository repository;

    public UsuarioController(UsuarioRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    public void cargarAdminPorDefecto() {
        if (!repository.existsByCorreo("admin@reportedu.cl")) {
            repository.save(new Usuario("Administrador", "admin@reportedu.cl", "admin123", "ADMIN"));
        }
    }

    @GetMapping
    public List<Usuario> obtenerTodos() {
        return repository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> registrarUsuario(@RequestBody Usuario usuario) {
        if (usuario.getCorreo() != null && repository.existsByCorreo(usuario.getCorreo())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "El correo ya está registrado"));
        }
        return ResponseEntity.ok(repository.save(usuario));
    }

    @PostMapping("/login")
    public ResponseEntity<?> iniciarSesion(@RequestBody Map<String, String> credenciales) {
        String correo = credenciales.get("correo");
        String password = credenciales.get("password");

        return repository.findByCorreo(correo)
                .filter(u -> u.getPassword() != null && u.getPassword().equals(password))
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Credenciales incorrectas")));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Usuario> actualizarUsuario(@PathVariable String id, @RequestBody Usuario detalles) {
        return repository.findById(id)
                .map(usuario -> {
                    usuario.setNombre(detalles.getNombre());
                    usuario.setCorreo(detalles.getCorreo());
                    usuario.setRol(detalles.getRol());
                    if (detalles.getPassword() != null && !detalles.getPassword().isBlank()) {
                        usuario.setPassword(detalles.getPassword());
                    }
                    return ResponseEntity.ok(repository.save(usuario));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable String id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}