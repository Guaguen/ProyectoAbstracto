package com.example.proyectobd2.controllers;

import com.example.proyectobd2.security.RequiereRol;
import com.example.proyectobd2.security.Roles;
import com.example.proyectobd2.services.CatalogoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    // Colonias, viviendas y fuentes las ven todos los roles (las usan los formularios y los depósitos)
    @GetMapping("/colonias")
    public List<Map<String, Object>> colonias() {
        return catalogoService.colonias();
    }

    @GetMapping("/viviendas")
    public List<Map<String, Object>> viviendas() {
        return catalogoService.viviendas();
    }

    @GetMapping("/fuentes")
    public List<Map<String, Object>> fuentes() {
        return catalogoService.fuentes();
    }

    @GetMapping("/ciudadanos")
    @RequiereRol(Roles.ADMIN)
    public List<Map<String, Object>> ciudadanos() {
        return catalogoService.ciudadanos();
    }

    @GetMapping("/redes")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public List<Map<String, Object>> redes() {
        return catalogoService.redes();
    }

    @GetMapping("/tuberias")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public List<Map<String, Object>> tuberias() {
        return catalogoService.tuberias();
    }
}