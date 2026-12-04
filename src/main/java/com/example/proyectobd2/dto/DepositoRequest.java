package com.example.proyectobd2.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

// Lo que manda el front al crear o editar un depósito (los nombres son los del formulario)
public record DepositoRequest(
        @NotBlank(message = "El campo nombre_deposito es obligatorio")
        @Size(max = 100, message = "El nombre no puede pasar de 100 caracteres")
        @JsonProperty("nombre_deposito") String nombreDeposito,

        @NotBlank(message = "El campo tipo_deposito es obligatorio")
        @Size(max = 50, message = "El tipo no puede pasar de 50 caracteres")
        @JsonProperty("tipo_deposito") String tipoDeposito,

        @NotBlank(message = "El campo colonia es obligatorio") String colonia,

        @NotBlank(message = "El campo ubicacion es obligatorio")
        @Size(max = 100, message = "La ubicacion no puede pasar de 100 caracteres") String ubicacion,

        @NotNull(message = "El campo capacidad_litros es obligatorio")
        @DecimalMin(value = "1", message = "La capacidad debe ser mayor a 0")
        @JsonProperty("capacidad_litros") BigDecimal capacidadLitros,

        @NotNull(message = "El campo nivel_actual_litros es obligatorio")
        @DecimalMin(value = "0", message = "El nivel no puede ser negativo")
        @JsonProperty("nivel_actual_litros") BigDecimal nivelActualLitros,

        @NotNull(message = "El campo fecha_instalacion es obligatorio")
        @JsonProperty("fecha_instalacion") LocalDate fechaInstalacion,

        @Pattern(regexp = "Activo|Mantenimiento|Inactivo",
                message = "estado debe ser Activo, Mantenimiento o Inactivo") String estado) {
}
