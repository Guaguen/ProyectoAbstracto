package com.example.proyectobd2.controllers;

import com.example.proyectobd2.dto.DepositoRequest;
import com.example.proyectobd2.security.RequiereRol;
import com.example.proyectobd2.security.Roles;
import com.example.proyectobd2.services.DepositoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/depositos")
public class DepositoController {

    private final DepositoService depositoService;

    public DepositoController(DepositoService depositoService) {
        this.depositoService = depositoService;
    }

    // Cualquier usuario con sesión puede ver los depósitos (el ciudadano ve su porcentaje)
    @GetMapping
    public List<Map<String, Object>> obtenerTodos() {
        return depositoService.obtenerTodos();
    }

    @GetMapping("/{id}")
    public Map<String, Object> obtenerPorId(@PathVariable int id) {
        return depositoService.obtenerPorId(id);
    }

    @PostMapping
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> crear(@Valid @RequestBody DepositoRequest request) {
        return depositoService.crear(request);
    }

    @PutMapping("/{id}")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public Map<String, Object> actualizar(@PathVariable int id, @Valid @RequestBody DepositoRequest request) {
        return depositoService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable int id) {
        depositoService.eliminar(id);
    }
}