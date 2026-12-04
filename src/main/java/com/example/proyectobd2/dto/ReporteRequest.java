package com.example.proyectobd2.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

// Lo que manda el front al crear o editar un reporte (los nombres son los del formulario)
public record ReporteRequest(
        @NotBlank(message = "El campo titulo es obligatorio")
        @Size(max = 100, message = "El titulo no puede pasar de 100 caracteres") String titulo,

        @NotBlank(message = "El campo descripcion es obligatorio")
        @Size(max = 300, message = "La descripcion no puede pasar de 300 caracteres") String descripcion,

        @NotNull(message = "El campo id_categoria es obligatorio")
        @JsonProperty("id_categoria") Integer idCategoria,

        @NotNull(message = "El campo id_vivienda es obligatorio")
        @JsonProperty("id_vivienda") Integer idVivienda,

        @JsonProperty("id_tuberia") Integer idTuberia,

        @NotBlank(message = "El campo ubicacion es obligatorio")
        @Size(max = 100, message = "La ubicacion no puede pasar de 100 caracteres") String ubicacion,

        @JsonProperty("fecha_reporte") LocalDate fechaReporte,

        @NotBlank(message = "El campo nivel_prioridad es obligatorio")
        @Pattern(regexp = "Baja|Media|Alta", message = "nivel_prioridad debe ser Baja, Media o Alta")
        @JsonProperty("nivel_prioridad") String nivelPrioridad,

        @Pattern(regexp = "Pendiente|En proceso|Resuelto",
                message = "estado debe ser Pendiente, En proceso o Resuelto") String estado,

        @Size(max = 300, message = "La fotografia no puede pasar de 300 caracteres") String fotografia) {
}