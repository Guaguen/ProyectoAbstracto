package com.example.proyectobd2.controllers;

import com.example.proyectobd2.dto.UsuarioRequest;
import com.example.proyectobd2.dto.UsuarioToken;
import com.example.proyectobd2.security.RequiereRol;
import com.example.proyectobd2.security.Roles;
import com.example.proyectobd2.services.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

// Todo lo de usuarios y roles es solo para admin
@RestController
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/api/usuarios")
    @RequiereRol(Roles.ADMIN)
    public List<Map<String, Object>> obtenerTodos() {
        return usuarioService.obtenerTodos();
    }

    @GetMapping("/api/usuarios/{id}")
    @RequiereRol(Roles.ADMIN)
    public Map<String, Object> obtenerPorId(@PathVariable int id) {
        return usuarioService.obtenerPorId(id);
    }

    @PostMapping("/api/usuarios")
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> crear(@Valid @RequestBody UsuarioRequest request) {
        return usuarioService.crear(request);
    }

    @PutMapping("/api/usuarios/{id}")
    @RequiereRol(Roles.ADMIN)
    public Map<String, Object> actualizar(@PathVariable int id, @Valid @RequestBody UsuarioRequest request) {
        return usuarioService.actualizar(id, request);
    }

    @DeleteMapping("/api/usuarios/{id}")
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable int id, @RequestAttribute("usuario") UsuarioToken usuario) {
        usuarioService.eliminar(id, usuario.id());
    }

    @GetMapping("/api/roles")
    @RequiereRol(Roles.ADMIN)
    public List<Map<String, Object>> roles() {
        return usuarioService.roles();
    }
}