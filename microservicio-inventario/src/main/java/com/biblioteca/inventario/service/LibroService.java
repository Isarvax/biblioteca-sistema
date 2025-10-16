package com.biblioteca.inventario.service;

import com.biblioteca.inventario.dto.LibroDTO;
import com.biblioteca.inventario.entity.Libro;
import com.biblioteca.inventario.repository.LibroRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class LibroService {
    private final LibroRepository libroRepository;

    public Flux<LibroDTO> obtenerTodos() {
        log.info("Obteniendo todos los libros");
        return libroRepository.findAll().map(this::mapearADTO);
    }

    public Mono<LibroDTO> obtenerPorId(Integer id) {
        log.info("Obteniendo libro con ID: {}", id);
        return libroRepository.findById(id)
                .map(this::mapearADTO)
                .switchIfEmpty(Mono.error(new RuntimeException("Libro no encontrado")));
    }

    public Mono<LibroDTO> crear(LibroDTO libroDTO) {
        log.info("Creando libro: {}", libroDTO.getTitulo());
        Libro libro = mapearAEntity(libroDTO);
        libro.setFechaIngreso(LocalDateTime.now());
        return libroRepository.save(libro).map(this::mapearADTO);
    }

    public Mono<LibroDTO> actualizar(Integer id, LibroDTO libroDTO) {
        log.info("Actualizando libro con ID: {}", id);
        return libroRepository.findById(id)
                .flatMap(libro -> {
                    libro.setTitulo(libroDTO.getTitulo());
                    libro.setAutor(libroDTO.getAutor());
                    libro.setCategoria(libroDTO.getCategoria());
                    libro.setCantidadDisponible(libroDTO.getCantidadDisponible());
                    libro.setCantidadTotal(libroDTO.getCantidadTotal());
                    libro.setUbicacion(libroDTO.getUbicacion());
                    libro.setEstado(libroDTO.getEstado());
                    return libroRepository.save(libro);
                })
                .map(this::mapearADTO);
    }

    public Mono<Void> eliminar(Integer id) {
        log.info("Eliminando libro con ID: {}", id);
        return libroRepository.deleteById(id);
    }

    public Flux<LibroDTO> obtenerDisponibles() {
        log.info("Obteniendo libros disponibles");
        return libroRepository.findDisponibles().map(this::mapearADTO);
    }

    public Flux<LibroDTO> buscarPorCategoria(String categoria) {
        log.info("Buscando por categoría: {}", categoria);
        return libroRepository.findByCategoria(categoria).map(this::mapearADTO);
    }

    public Flux<LibroDTO> buscarPorTitulo(String titulo) {
        log.info("Buscando por título: {}", titulo);
        return libroRepository.buscarPorTitulo(titulo).map(this::mapearADTO);
    }

    public Mono<LibroDTO> decrementarDisponibilidad(Integer id) {
        log.info("Decrementando disponibilidad del libro: {}", id);
        return libroRepository.findById(id)
                .flatMap(libro -> {
                    if (libro.getCantidadDisponible() > 0) {
                        libro.setCantidadDisponible(libro.getCantidadDisponible() - 1);
                        return libroRepository.save(libro);
                    }
                    return Mono.error(new RuntimeException("No hay copias disponibles"));
                })
                .map(this::mapearADTO);
    }

    public Mono<LibroDTO> incrementarDisponibilidad(Integer id) {
        log.info("Incrementando disponibilidad del libro: {}", id);
        return libroRepository.findById(id)
                .flatMap(libro -> {
                    if (libro.getCantidadDisponible() < libro.getCantidadTotal()) {
                        libro.setCantidadDisponible(libro.getCantidadDisponible() + 1);
                        return libroRepository.save(libro);
                    }
                    return Mono.error(new RuntimeException("No se puede exceder cantidad total"));
                })
                .map(this::mapearADTO);
    }

    private LibroDTO mapearADTO(Libro libro) {
        return LibroDTO.builder()
                .id(libro.getId())
                .titulo(libro.getTitulo())
                .autor(libro.getAutor())
                .isbn(libro.getIsbn())
                .categoria(libro.getCategoria())
                .cantidadTotal(libro.getCantidadTotal())
                .cantidadDisponible(libro.getCantidadDisponible())
                .ubicacion(libro.getUbicacion())
                .estado(libro.getEstado())
                .fechaIngreso(libro.getFechaIngreso())
                .build();
    }

    private Libro mapearAEntity(LibroDTO dto) {
        return Libro.builder()
                .titulo(dto.getTitulo())
                .autor(dto.getAutor())
                .isbn(dto.getIsbn())
                .categoria(dto.getCategoria())
                .cantidadTotal(dto.getCantidadTotal())
                .cantidadDisponible(dto.getCantidadDisponible())
                .ubicacion(dto.getUbicacion())
                .estado(dto.getEstado() != null ? dto.getEstado() : "DISPONIBLE")
                .build();
    }
}