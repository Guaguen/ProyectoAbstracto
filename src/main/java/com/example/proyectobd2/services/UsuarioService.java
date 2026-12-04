package com.example.proyectobd2.services;

import com.example.proyectobd2.dto.UsuarioRequest;
import com.example.proyectobd2.repositories.UsuarioAdminRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class UsuarioService {

    private final UsuarioAdminRepository usuarios;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UsuarioService(UsuarioAdminRepository usuarios) {
        this.usuarios = usuarios;
    }

    public List<Map<String, Object>> obtenerTodos() {
        return usuarios.listar();
    }

    public Map<String, Object> obtenerPorId(int id) {
        List<Map<String, Object>> filas = usuarios.buscar(id);
        if (filas.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El usuario no existe");
        }
        return filas.get(0);
    }

    public List<Map<String, Object>> roles() {
        return usuarios.roles();
    }

    public Map<String, Object> crear(UsuarioRequest request) {
        String correo = request.correo().trim().toLowerCase();
        if (request.contrasena() == null || request.contrasena().length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La contraseña debe tener al menos 6 caracteres");
        }
        validarCorreo(correo, 0);

        int id = usuarios.crear(request.nombreUsuario().trim(), correo, encoder.encode(request.contrasena()),
                request.telefono(), estadoEnMinusculas(request.estado()), buscarRol(request.rol()));
        return obtenerPorId(id);
    }

    public Map<String, Object> actualizar(int id, UsuarioRequest request) {
        String correo = request.correo().trim().toLowerCase();
        validarCorreo(correo, id);

        // Si la contraseña viene vacía no se cambia
        String hash = null;
        if (request.contrasena() != null && !request.contrasena().isBlank()) {
            if (request.contrasena().length() < 6) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "La contraseña debe tener al menos 6 caracteres");
            }
            hash = encoder.encode(request.contrasena());
        }

        int filas = usuarios.actualizar(id, request.nombreUsuario().trim(), correo, hash, request.telefono(),
                estadoEnMinusculas(request.estado()), buscarRol(request.rol()));
        if (filas == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El usuario no existe");
        }
        return obtenerPorId(id);
    }

    // idDelToken es el usuario que está haciendo la petición: no puede borrarse a sí mismo
    public void eliminar(int id, int idDelToken) {
        if (id == idDelToken) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No puedes eliminar tu propia cuenta");
        }
        if (usuarios.eliminar(id) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El usuario no existe");
        }
    }

    private void validarCorreo(String correo, int idExcluido) {
        if (usuarios.correoEnUso(correo, idExcluido)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo");
        }
    }

    private int buscarRol(String nombre) {
        List<Integer> ids = usuarios.idsDeRol(nombre.trim().toLowerCase());
        if (ids.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El rol " + nombre + " no existe");
        }
        return ids.get(0);
    }

    // El login revisa el estado sin importar mayúsculas, pero en la base se guarda en minúsculas
    private String estadoEnMinusculas(String estado) {
        return estado == null ? null : estado.toLowerCase();
    }
}