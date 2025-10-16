package com.biblioteca.inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LibroDTO {
    private Integer id;

    @NotBlank(message = "El título no puede estar vacío")
    private String titulo;

    @NotBlank(message = "El autor no puede estar vacío")
    private String autor;

    @NotBlank(message = "El ISBN no puede estar vacío")
    private String isbn;

    private String categoria;

    @NotNull(message = "La cantidad total no puede ser nula")
    @Positive(message = "La cantidad debe ser positiva")
    private Integer cantidadTotal;

    @NotNull(message = "La cantidad disponible no puede ser nula")
    @Positive(message = "La cantidad debe ser positiva")
    private Integer cantidadDisponible;

    private String ubicacion;

    private String estado;

    private LocalDateTime fechaIngreso;
}