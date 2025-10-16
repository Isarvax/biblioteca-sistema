package com.biblioteca.inventario.repository;

import com.biblioteca.inventario.entity.Libro;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface LibroRepository extends R2dbcRepository<Libro, Integer> {

    Mono<Libro> findByIsbn(String isbn);

    @Query("SELECT * FROM libros WHERE categoria = :categoria")
    Flux<Libro> findByCategoria(String categoria);

    @Query("SELECT * FROM libros WHERE estado = 'DISPONIBLE' AND cantidad_disponible > 0")
    Flux<Libro> findDisponibles();

    @Query("SELECT * FROM libros WHERE titulo LIKE %:titulo%")
    Flux<Libro> buscarPorTitulo(String titulo);
}