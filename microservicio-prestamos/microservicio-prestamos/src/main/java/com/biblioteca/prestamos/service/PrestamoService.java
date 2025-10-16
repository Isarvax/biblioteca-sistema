package com.biblioteca.prestamos.service;

import com.biblioteca.prestamos.dto.CrearPrestamoRequest;
import com.biblioteca.prestamos.dto.PrestamoDTO;
import com.biblioteca.prestamos.entity.Prestamo;
import com.biblioteca.prestamos.repository.PrestamoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class PrestamoService {
    private final PrestamoRepository prestamoRepository;
    private final WebClient webClient;

    public Flux<PrestamoDTO> obtenerTodos() {
        log.info("Obteniendo todos los préstamos");
        return prestamoRepository.findAll().map(this::mapearADTO);
    }

    public Mono<PrestamoDTO> obtenerPorId(Integer id) {
        log.info("Obteniendo préstamo con ID: {}", id);
        return prestamoRepository.findById(id)
                .map(this::mapearADTO)
                .switchIfEmpty(Mono.error(new RuntimeException("Préstamo no encontrado")));
    }

    public Mono<PrestamoDTO> crear(CrearPrestamoRequest request) {
        log.info("Creando préstamo para usuario: {}, libro: {}", request.getUsuarioId(), request.getLibroId());

        Prestamo prestamo = Prestamo.builder()
                .usuarioId(request.getUsuarioId())
                .libroId(request.getLibroId())
                .fechaPrestamo(LocalDateTime.now())
                .fechaDevolucionEstimada(request.getFechaDevolucionEstimada())
                .estado("ACTIVO")
                .multa(BigDecimal.ZERO)
                .build();

        return prestamoRepository.save(prestamo)
                .flatMap(p -> decrementarLibroDisponible(p.getLibroId()).thenReturn(p))
                .map(this::mapearADTO);
    }

    public Mono<PrestamoDTO> actualizar(Integer id, PrestamoDTO prestamoDTO) {
        log.info("Actualizando préstamo: {}", id);
        return prestamoRepository.findById(id)
                .flatMap(prestamo -> {
                    prestamo.setObservaciones(prestamoDTO.getObservaciones());
                    prestamo.setEstado(prestamoDTO.getEstado());
                    return prestamoRepository.save(prestamo);
                })
                .map(this::mapearADTO);
    }

    public Mono<Void> eliminar(Integer id) {
        log.info("Eliminando préstamo: {}", id);
        return prestamoRepository.deleteById(id);
    }

    public Mono<PrestamoDTO> devolverLibro(Integer prestamoId) {
        log.info("Devolviendo libro del préstamo: {}", prestamoId);
        return prestamoRepository.findById(prestamoId)
                .flatMap(prestamo -> {
                    prestamo.setFechaDevolucionReal(LocalDateTime.now());
                    prestamo.setEstado("DEVUELTO");

                    if (LocalDateTime.now().isAfter(prestamo.getFechaDevolucionEstimada())) {
                        long diasVencidos = ChronoUnit.DAYS.between(
                                prestamo.getFechaDevolucionEstimada(), LocalDateTime.now());
                        prestamo.setMulta(BigDecimal.valueOf(diasVencidos * 5));
                    }

                    return prestamoRepository.save(prestamo)
                            .flatMap(p -> incrementarLibroDisponible(p.getLibroId()).thenReturn(p));
                })
                .map(this::mapearADTO);
    }

    public Mono<PrestamoDTO> renovarPrestamo(Integer prestamoId, LocalDateTime nuevaFechaDevolucion) {
        log.info("Renovando préstamo: {}", prestamoId);
        return prestamoRepository.findById(prestamoId)
                .flatMap(prestamo -> {
                    if (!"ACTIVO".equals(prestamo.getEstado())) {
                        return Mono.error(new RuntimeException("Solo se pueden renovar préstamos activos"));
                    }
                    prestamo.setFechaDevolucionEstimada(nuevaFechaDevolucion);
                    return prestamoRepository.save(prestamo);
                })
                .map(this::mapearADTO);
    }

    public Flux<PrestamoDTO> obtenerPrestamosUsuario(Integer usuarioId) {
        log.info("Obteniendo préstamos del usuario: {}", usuarioId);
        return prestamoRepository.findByUsuarioId(usuarioId)
                .map(this::mapearADTO);
    }

    public Flux<PrestamoDTO> obtenerPrestamosActivosUsuario(Integer usuarioId) {
        log.info("Obteniendo préstamos activos del usuario: {}", usuarioId);
        return prestamoRepository.findPrestamosActivosPorUsuario(usuarioId)
                .map(this::mapearADTO);
    }

    public Flux<PrestamoDTO> obtenerPrestamosVencidos() {
        log.info("Obteniendo préstamos vencidos");
        return prestamoRepository.findPrestamosVencidos()
                .map(this::mapearADTO);
    }

    private Mono<Void> decrementarLibroDisponible(Integer libroId) {
        log.debug("Decrementando disponibilidad del libro: {}", libroId);
        return webClient.put()
                .uri("http://localhost:8081/libros/{id}/decrementar", libroId)
                .retrieve()
                .bodyToMono(Void.class)
                .onErrorResume(e -> {
                    log.warn("Error al decrementar libro: {}", e.getMessage());
                    return Mono.empty();
                });
    }

    private Mono<Void> incrementarLibroDisponible(Integer libroId) {
        log.debug("Incrementando disponibilidad del libro: {}", libroId);
        return webClient.put()
                .uri("http://localhost:8081/libros/{id}/incrementar", libroId)
                .retrieve()
                .bodyToMono(Void.class)
                .onErrorResume(e -> {
                    log.warn("Error al incrementar libro: {}", e.getMessage());
                    return Mono.empty();
                });
    }

    private PrestamoDTO mapearADTO(Prestamo prestamo) {
        return PrestamoDTO.builder()
                .id(prestamo.getId())
                .usuarioId(prestamo.getUsuarioId())
                .libroId(prestamo.getLibroId())
                .fechaPrestamo(prestamo.getFechaPrestamo())
                .fechaDevolucionEstimada(prestamo.getFechaDevolucionEstimada())
                .fechaDevolucionReal(prestamo.getFechaDevolucionReal())
                .estado(prestamo.getEstado())
                .multa(prestamo.getMulta())
                .observaciones(prestamo.getObservaciones())
                .build();
    }
}