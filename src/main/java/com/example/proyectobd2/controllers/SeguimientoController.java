package com.example.proyectobd2.controllers;

import com.example.proyectobd2.security.RequiereRol;
import com.example.proyectobd2.security.Roles;
import com.example.proyectobd2.services.SeguimientoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class SeguimientoController {

    private final SeguimientoService seguimientoService;

    public SeguimientoController(SeguimientoService seguimientoService) {
        this.seguimientoService = seguimientoService;
    }

    // Las categorías las necesita el formulario de reportes: las ve cualquier usuario con sesión
    @GetMapping("/categorias")
    public List<Map<String, Object>> categorias() {
        return seguimientoService.categorias();
    }

    @GetMapping("/tecnicos")
    @RequiereRol(Roles.ADMIN)
    public List<Map<String, Object>> tecnicos() {
        return seguimientoService.tecnicos();
    }

    @GetMapping("/asignaciones")
    @RequiereRol(Roles.ADMIN)
    public List<Map<String, Object>> asignaciones() {
        return seguimientoService.asignaciones();
    }

    @GetMapping("/mantenimientos")
    @RequiereRol(Roles.ADMIN)
    public List<Map<String, Object>> mantenimientos() {
        return seguimientoService.mantenimientos();
    }

    @GetMapping("/notificaciones")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public List<Map<String, Object>> notificaciones() {
        return seguimientoService.notificaciones();
    }
}