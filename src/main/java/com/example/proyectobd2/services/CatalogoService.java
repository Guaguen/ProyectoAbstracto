package com.example.proyectobd2.services;

import com.example.proyectobd2.repositories.CatalogoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class CatalogoService {

    private final CatalogoRepository catalogo;

    public CatalogoService(CatalogoRepository catalogo) {
        this.catalogo = catalogo;
    }

    public List<Map<String, Object>> colonias() {
        return catalogo.colonias();
    }

    public List<Map<String, Object>> viviendas() {
        return catalogo.viviendas();
    }

    // A cada ciudadano se le agregan las direcciones de las viviendas de sus reportes
    public List<Map<String, Object>> ciudadanos() {
        List<Map<String, Object>> lista = catalogo.ciudadanos();
        for (Map<String, Object> ciudadano : lista) {
            int idUsuario = (Integer) ciudadano.get("id_usuario");
            ciudadano.put("viviendas", catalogo.direccionesDeSusReportes(idUsuario));
        }
        return lista;
    }

    public List<Map<String, Object>> fuentes() {
        return catalogo.fuentes();
    }

    public List<Map<String, Object>> redes() {
        return catalogo.redes();
    }

    public List<Map<String, Object>> tuberias() {
        return catalogo.tuberias();
    }
}
