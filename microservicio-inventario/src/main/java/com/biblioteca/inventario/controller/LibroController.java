package com.biblioteca.inventario.controller;

import com.biblioteca.inventario.dto.LibroDTO;
import com.biblioteca.inventario.service.LibroService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import jakarta.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/libros")
@RequiredArgsConstructor
public class LibroController {
    private final LibroService libroService;

    @GetMapping
    public Flux<LibroDTO> obtenerTodos() {
        log.info("GET /libros - Obtener todos");
        return libroService.obtenerTodos();
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<LibroDTO>> obtenerPorId(@PathVariable Integer id) {
        log.info("GET /libros/{} - Obtener por ID", id);
        return libroService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .onErrorResume(e -> Mono.just(ResponseEntity.notFound().build()));
    }

    @PostMapping
    public Mono<ResponseEntity<LibroDTO>> crear(@Valid @RequestBody LibroDTO libroDTO) {
        log.info("POST /libros - Crear nuevo libro");
        return libroService.crear(libroDTO)
                .map(libro -> ResponseEntity.status(HttpStatus.CREATED).body(libro));
    }

    @PutMapping("/{id}")
    public Mono<ResponseEntity<LibroDTO>> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody LibroDTO libroDTO) {
        log.info("PUT /libros/{} - Actualizar", id);
        return libroService.actualizar(id, libroDTO)
                .map(ResponseEntity::ok)
                .onErrorResume(e -> Mono.just(ResponseEntity.notFound().build()));
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> eliminar(@PathVariable Integer id) {
        log.info("DELETE /libros/{} - Eliminar", id);
        return libroService.eliminar(id)
                .then(Mono.just(ResponseEntity.noContent().<Void>build()));
    }

    @GetMapping("/disponibles/listar")
    public Flux<LibroDTO> obtenerDisponibles() {
        log.info("GET /libros/disponibles/listar");
        return libroService.obtenerDisponibles();
    }

    @GetMapping("/categoria/{categoria}")
    public Flux<LibroDTO> buscarPorCategoria(@PathVariable String categoria) {
        log.info("GET /libros/categoria/{}", categoria);
        return libroService.buscarPorCategoria(categoria);
    }

    @GetMapping("/buscar")
    public Flux<LibroDTO> buscarPorTitulo(@RequestParam String titulo) {
        log.info("GET /libros/buscar?titulo={}", titulo);
        return libroService.buscarPorTitulo(titulo);
    }

    @PutMapping("/{id}/decrementar")
    public Mono<ResponseEntity<LibroDTO>> decrementarDisponibilidad(@PathVariable Integer id) {
        log.info("PUT /libros/{}/decrementar", id);
        return libroService.decrementarDisponibilidad(id)
                .map(ResponseEntity::ok)
                .onErrorResume(e -> Mono.just(ResponseEntity.badRequest().build()));
    }

    @PutMapping("/{id}/incrementar")
    public Mono<ResponseEntity<LibroDTO>> incrementarDisponibilidad(@PathVariable Integer id) {
        log.info("PUT /libros/{}/incrementar", id);
        return libroService.incrementarDisponibilidad(id)
                .map(ResponseEntity::ok)
                .onErrorResume(e -> Mono.just(ResponseEntity.badRequest().build()));
    }
}