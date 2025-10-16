package com.biblioteca.prestamos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CrearPrestamoRequest {
    @NotNull(message = "Usuario ID requerido")
    private Integer usuarioId;

    @NotNull(message = "Libro ID requerido")
    private Integer libroId;

    @NotNull(message = "Fecha devolución requerida")
    private LocalDateTime fechaDevolucionEstimada;
}