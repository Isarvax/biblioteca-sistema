package com.biblioteca.inventario.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table("libros")
public class Libro {
    @Id
    private Integer id;

    @Column("titulo")
    private String titulo;

    @Column("autor")
    private String autor;

    @Column("isbn")
    private String isbn;

    @Column("categoria")
    private String categoria;

    @Column("cantidad_total")
    private Integer cantidadTotal;

    @Column("cantidad_disponible")
    private Integer cantidadDisponible;

    @Column("ubicacion")
    private String ubicacion;

    @Column("estado")
    private String estado;

    @Column("fecha_ingreso")
    private LocalDateTime fechaIngreso;
}