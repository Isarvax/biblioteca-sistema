package com.biblioteca.prestamos.repository;

import com.biblioteca.prestamos.entity.Prestamo;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface PrestamoRepository extends R2dbcRepository<Prestamo, Integer> {

    @Query("SELECT * FROM prestamos WHERE usuario_id = :usuarioId")
    Flux<Prestamo> findByUsuarioId(Integer usuarioId);

    @Query("SELECT * FROM prestamos WHERE libro_id = :libroId")
    Flux<Prestamo> findByLibroId(Integer libroId);

    @Query("SELECT * FROM prestamos WHERE estado = :estado")
    Flux<Prestamo> findByEstado(String estado);

    @Query("SELECT * FROM prestamos WHERE usuario_id = :usuarioId AND estado = 'ACTIVO'")
    Flux<Prestamo> findPrestamosActivosPorUsuario(Integer usuarioId);

    @Query("SELECT * FROM prestamos WHERE estado = 'VENCIDO'")
    Flux<Prestamo> findPrestamosVencidos();
}