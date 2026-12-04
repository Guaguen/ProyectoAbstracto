package com.example.proyectobd2.services;

import com.example.proyectobd2.repositories.SeguimientoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class SeguimientoService {

    private final SeguimientoRepository seguimiento;

    public SeguimientoService(SeguimientoRepository seguimiento) {
        this.seguimiento = seguimiento;
    }

    public List<Map<String, Object>> categorias() {
        return seguimiento.categorias();
    }

    public List<Map<String, Object>> tecnicos() {
        return seguimiento.tecnicos();
    }

    public List<Map<String, Object>> asignaciones() {
        return seguimiento.asignaciones();
    }

    public List<Map<String, Object>> mantenimientos() {
        return seguimiento.mantenimientos();
    }

    public List<Map<String, Object>> notificaciones() {
        return seguimiento.notificaciones();
    }
}