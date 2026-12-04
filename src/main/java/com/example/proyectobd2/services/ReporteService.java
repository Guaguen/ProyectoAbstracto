package com.example.proyectobd2.services;

import com.example.proyectobd2.dto.ReporteRequest;
import com.example.proyectobd2.repositories.ReporteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class ReporteService {

    private final ReporteRepository reportes;

    public ReporteService(ReporteRepository reportes) {
        this.reportes = reportes;
    }

    public List<Map<String, Object>> obtenerTodos() {
        List<Map<String, Object>> lista = reportes.listar();
        for (Map<String, Object> reporte : lista) {
            completar(reporte);
        }
        return lista;
    }

    public Map<String, Object> obtenerPorId(int id) {
        List<Map<String, Object>> filas = reportes.buscar(id);
        if (filas.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El reporte no existe");
        }
        return completar(filas.get(0));
    }

    @Transactional
    public Map<String, Object> crear(int idUsuario, ReporteRequest request) {
        int id = reportes.crear(idUsuario, request);
        reportes.vincularVivienda(id, request.idVivienda());
        return obtenerPorId(id);
    }

    @Transactional
    public Map<String, Object> actualizar(int id, ReporteRequest request) {
        if (reportes.actualizar(id, request) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El reporte no existe");
        }
        reportes.quitarViviendas(id);
        reportes.vincularVivienda(id, request.idVivienda());
        return obtenerPorId(id);
    }

    // Antes de borrar el reporte se borran sus viviendas y asignaciones, que dependen de él
    @Transactional
    public void eliminar(int id) {
        reportes.quitarViviendas(id);
        reportes.quitarAsignaciones(id);
        if (reportes.eliminar(id) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El reporte no existe");
        }
    }

    // Agrega al reporte sus viviendas afectadas y sus asignaciones
    private Map<String, Object> completar(Map<String, Object> reporte) {
        int id = (Integer) reporte.get("id");
        reporte.put("viviendas", reportes.viviendasDe(id));
        reporte.put("asignaciones", reportes.asignacionesDe(id));
        return reporte;
    }
}