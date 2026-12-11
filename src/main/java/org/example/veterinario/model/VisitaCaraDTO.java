package org.example.veterinario.model;
import java.math.BigDecimal;
import java.time.LocalDate;

public record VisitaCaraDTO(
            LocalDate fecha,
            String motivo,
            BigDecimal importe,
            String nombreMascota,
            String nombreDueno
    ) {}
