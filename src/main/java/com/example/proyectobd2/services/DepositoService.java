package com.example.proyectobd2.services;

import com.example.proyectobd2.dto.DepositoRequest;
import com.example.proyectobd2.repositories.DepositoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class DepositoService {

    private final DepositoRepository depositos;

    public DepositoService(DepositoRepository depositos) {
        this.depositos = depositos;
    }

    public List<Map<String, Object>> obtenerTodos() {
        List<Map<String, Object>> lista = depositos.listar();
        for (Map<String, Object> deposito : lista) {
            completar(deposito);
        }
        return lista;
    }

    public Map<String, Object> obtenerPorId(int id) {
        List<Map<String, Object>> filas = depositos.buscar(id);
        if (filas.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El depósito no existe");
        }
        return completar(filas.get(0));
    }

    @Transactional
    public Map<String, Object> crear(DepositoRequest request) {
        validarNivel(request);
        int id = depositos.crear(buscarColonia(request.colonia()), request);
        return obtenerPorId(id);
    }

    @Transactional
    public Map<String, Object> actualizar(int id, DepositoRequest request) {
        validarNivel(request);
        if (depositos.actualizar(id, buscarColonia(request.colonia()), request) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El depósito no existe");
        }
        return obtenerPorId(id);
    }

    // Si el depósito tiene sensores o abastecimientos, la base no lo deja borrar (responde 400)
    public void eliminar(int id) {
        if (depositos.eliminar(id) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El depósito no existe");
        }
    }

    private void validarNivel(DepositoRequest request) {
        if (request.nivelActualLitros().compareTo(request.capacidadLitros()) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El nivel no puede ser mayor que la capacidad");
        }
    }

    private int buscarColonia(String nombre) {
        List<Integer> ids = depositos.idsDeColonia(nombre.trim());
        if (ids.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La colonia " + nombre + " no existe");
        }
        return ids.get(0);
    }

    // Agrega al depósito sus sensores, lecturas y abastecimientos
    private Map<String, Object> completar(Map<String, Object> deposito) {
        int id = (Integer) deposito.get("id");
        deposito.put("sensores", depositos.sensoresDe(id));
        deposito.put("lecturas", depositos.lecturasDe(id));
        deposito.put("abastecimientos", depositos.abastecimientosDe(id));
        return deposito;
    }
}

