package com.biblioteca.prestamos.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table("prestamos")
public class Prestamo {
    @Id
    private Integer id;

    @Column("usuario_id")
    private Integer usuarioId;

    @Column("libro_id")
    private Integer libroId;

    @Column("fecha_prestamo")
    private LocalDateTime fechaPrestamo;

    @Column("fecha_devolucion_estimada")
    private LocalDateTime fechaDevolucionEstimada;

    @Column("fecha_devolucion_real")
    private LocalDateTime fechaDevolucionReal;

    @Column("estado")
    private String estado;

    @Column("multa")
    private BigDecimal multa;

    @Column("observaciones")
    private String observaciones;
}