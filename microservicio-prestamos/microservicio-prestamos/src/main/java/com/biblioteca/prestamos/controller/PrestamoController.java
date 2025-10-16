package com.biblioteca.prestamos.controller;

import com.biblioteca.prestamos.dto.CrearPrestamoRequest;
import com.biblioteca.prestamos.dto.PrestamoDTO;
import com.biblioteca.prestamos.service.PrestamoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import jakarta.validation.Valid;
import java.time.LocalDateTime;

@Slf4j
@RestController
@RequestMapping("/prestamos")
@RequiredArgsConstructor
public class PrestamoController {
    private final PrestamoService prestamoService;

    @GetMapping
    public Flux<PrestamoDTO> obtenerTodos() {
        log.info("GET /prestamos - Obtener todos");
        return prestamoService.obtenerTodos();
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<PrestamoDTO>> obtenerPorId(@PathVariable Integer id) {
        log.info("GET /prestamos/{}", id);
        return prestamoService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .onErrorResume(e -> Mono.just(ResponseEntity.notFound().build()));
    }

    @PostMapping
    public Mono<ResponseEntity<PrestamoDTO>> crear(@Valid @RequestBody CrearPrestamoRequest request) {
        log.info("POST /prestamos - Crear nuevo");
        return prestamoService.crear(request)
                .map(prestamo -> ResponseEntity.status(HttpStatus.CREATED).body(prestamo));
    }

    @PutMapping("/{id}")
    public Mono<ResponseEntity<PrestamoDTO>> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody PrestamoDTO prestamoDTO) {
        log.info("PUT /prestamos/{}", id);
        return prestamoService.actualizar(id, prestamoDTO)
                .map(ResponseEntity::ok)
                .onErrorResume(e -> Mono.just(ResponseEntity.notFound().build()));
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> eliminar(@PathVariable Integer id) {
        log.info("DELETE /prestamos/{}", id);
        return prestamoService.eliminar(id)
                .then(Mono.just(ResponseEntity.noContent().<Void>build()));
    }

    @PutMapping("/{id}/devolver")
    public Mono<ResponseEntity<PrestamoDTO>> devolverLibro(@PathVariable Integer id) {
        log.info("PUT /prestamos/{}/devolver", id);
        return prestamoService.devolverLibro(id)
                .map(ResponseEntity::ok)
                .onErrorResume(e -> Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).build()));
    }

    @PutMapping("/{id}/renovar")
    public Mono<ResponseEntity<PrestamoDTO>> renovarPrestamo(
            @PathVariable Integer id,
            @RequestParam LocalDateTime nuevaFechaDevolucion) {
        log.info("PUT /prestamos/{}/renovar", id);
        return prestamoService.renovarPrestamo(id, nuevaFechaDevolucion)
                .map(ResponseEntity::ok)
                .onErrorResume(e -> Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).build()));
    }

    @GetMapping("/usuario/{usuarioId}")
    public Flux<PrestamoDTO> obtenerPrestamosUsuario(@PathVariable Integer usuarioId) {
        log.info("GET /prestamos/usuario/{}", usuarioId);
        return prestamoService.obtenerPrestamosUsuario(usuarioId);
    }

    @GetMapping("/usuario/{usuarioId}/activos")
    public Flux<PrestamoDTO> obtenerPrestamosActivosUsuario(@PathVariable Integer usuarioId) {
        log.info("GET /prestamos/usuario/{}/activos", usuarioId);
        return prestamoService.obtenerPrestamosActivosUsuario(usuarioId);
    }

    @GetMapping("/vencidos/listar")
    public Flux<PrestamoDTO> obtenerPrestamosVencidos() {
        log.info("GET /prestamos/vencidos/listar");
        return prestamoService.obtenerPrestamosVencidos();
    }
}