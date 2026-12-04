package com.example.proyectobd2.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Lo que manda el front al crear o editar un usuario (los nombres son los del formulario).
// La contraseña es obligatoria al crear y opcional al editar (si va vacía no se cambia).
public record UsuarioRequest(
        @NotBlank(message = "El campo nombre_usuario es obligatorio")
        @Size(max = 50, message = "El nombre de usuario no puede pasar de 50 caracteres")
        @JsonProperty("nombre_usuario") String nombreUsuario,

        @NotBlank(message = "El campo correo es obligatorio")
        @Email(message = "El correo no es válido") String correo,

        String contrasena,

        @Size(max = 20, message = "El teléfono no puede pasar de 20 caracteres") String telefono,

        @NotBlank(message = "El campo rol es obligatorio") String rol,

        @Pattern(regexp = "Activo|Inactivo|activo|inactivo",
                message = "estado debe ser Activo o Inactivo") String estado) {
}