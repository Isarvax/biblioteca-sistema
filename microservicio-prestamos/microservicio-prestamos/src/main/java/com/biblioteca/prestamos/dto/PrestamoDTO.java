package com.biblioteca.prestamos.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrestamoDTO {
    private Integer id;

    @NotNull(message = "El usuario ID no puede ser nulo")
    private Integer usuarioId;

    @NotNull(message = "El libro ID no puede ser nulo")
    private Integer libroId;

    private LocalDateTime fechaPrestamo;
    private LocalDateTime fechaDevolucionEstimada;
    private LocalDateTime fechaDevolucionReal;
    private String estado;
    private BigDecimal multa;
    private String observaciones;
}