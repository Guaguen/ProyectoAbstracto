package com.example.proyectobd2.controllers;

import com.example.proyectobd2.dto.ReporteRequest;
import com.example.proyectobd2.dto.UsuarioToken;
import com.example.proyectobd2.security.RequiereRol;
import com.example.proyectobd2.security.Roles;
import com.example.proyectobd2.services.ReporteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    // Cualquier usuario con sesión puede ver los reportes
    @GetMapping
    public List<Map<String, Object>> obtenerTodos() {
        return reporteService.obtenerTodos();
    }

    @GetMapping("/{id}")
    public Map<String, Object> obtenerPorId(@PathVariable int id) {
        return reporteService.obtenerPorId(id);
    }

    // Cualquier usuario con sesión puede crear un reporte; el usuario sale del token
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> crear(@Valid @RequestBody ReporteRequest request,
                                     @RequestAttribute("usuario") UsuarioToken usuario) {
        return reporteService.crear(usuario.id(), request);
    }

    @PutMapping("/{id}")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public Map<String, Object> actualizar(@PathVariable int id, @Valid @RequestBody ReporteRequest request) {
        return reporteService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable int id) {
        reporteService.eliminar(id);
    }
}