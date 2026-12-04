package com.example.proyectobd2.repositories;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

// Consultas de lectura: colonias, viviendas, ciudadanos, fuentes, redes y tuberías
@Repository
public class CatalogoRepository {

    private final JdbcTemplate jdbc;

    public CatalogoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Map<String, Object>> colonias() {
        String sql = """
                SELECT idcolonia AS id, nombre_colonia, municipio, codigo_postal, descripcion,
                       latitud, longitud, estado
                FROM colonias
                ORDER BY idcolonia
                """;
        return jdbc.queryForList(sql);
    }

    public List<Map<String, Object>> viviendas() {
        String sql = """
                SELECT v.idvivienda AS id,
                       v.idcolonia AS id_colonia,
                       v.calle,
                       v.numero_exterior,
                       v.numero_interior,
                       v.referencia,
                       v.numero_habitantes,
                       v.tipo_vivienda,
                       c.nombre_colonia AS colonia,
                       v.calle || ' ' || v.numero_exterior
                           || CASE WHEN v.numero_interior IS NULL OR v.numero_interior = ''
                                   THEN '' ELSE ' int. ' || v.numero_interior END AS direccion
                FROM viviendas v
                JOIN colonias c ON c.idcolonia = v.idcolonia
                ORDER BY v.idvivienda
                """;
        return jdbc.queryForList(sql);
    }

    public List<Map<String, Object>> ciudadanos() {
        String sql = """
                SELECT c.idciudadano AS id,
                       c.idusuario AS id_usuario,
                       c.nombre,
                       c.apellido_paterno,
                       c.apellido_materno,
                       concat_ws(' ', c.nombre, c.apellido_paterno, c.apellido_materno) AS nombre_completo,
                       u.nombre_usuario,
                       u.correo,
                       (SELECT COUNT(*) FROM reportes r WHERE r.idusuario = c.idusuario)::int AS reportes_enviados
                FROM ciudadanos c
                JOIN usuarios u ON u.idusuario = c.idusuario
                ORDER BY c.idciudadano
                """;
        return jdbc.queryForList(sql);
    }

    // Direcciones de las viviendas que aparecen en los reportes de un usuario
    public List<String> direccionesDeSusReportes(int idUsuario) {
        String sql = """
                SELECT DISTINCT v.calle || ' ' || v.numero_exterior
                           || CASE WHEN v.numero_interior IS NULL OR v.numero_interior = ''
                                   THEN '' ELSE ' int. ' || v.numero_interior END AS direccion
                FROM reportes r
                JOIN reporte_vivienda rv ON rv.idreporte = r.idreporte
                JOIN viviendas v ON v.idvivienda = rv.idvivienda
                WHERE r.idusuario = ?
                ORDER BY direccion
                """;
        return jdbc.queryForList(sql, String.class, idUsuario);
    }

    public List<Map<String, Object>> fuentes() {
        String sql = """
                SELECT idfuente AS id, nombre_fuente, tipo_fuente, ubicacion,
                       capacidad_suministro_litros, descripcion, estado
                FROM fuentes_abastecimiento
                ORDER BY idfuente
                """;
        return jdbc.queryForList(sql);
    }

    public List<Map<String, Object>> redes() {
        String sql = """
                SELECT r.idred AS id,
                       r.nombre_red,
                       r.tipo_red,
                       r.longitud_metros,
                       r.fecha_instalacion::text AS fecha_instalacion,
                       r.estado,
                       r.descripcion,
                       (SELECT COUNT(*) FROM tuberias t WHERE t.idred = r.idred)::int AS total_tuberias
                FROM redes_hidraulicas r
                ORDER BY r.idred
                """;
        return jdbc.queryForList(sql);
    }

    public List<Map<String, Object>> tuberias() {
        String sql = """
                SELECT t.idtuberia AS id,
                       t.idred AS id_red,
                       t.codigo_tuberia,
                       t.material,
                       t.diametro,
                       t.longitud_metros,
                       t.fecha_instalacion::text AS fecha_instalacion,
                       t.estado,
                       t.ubicacion,
                       r.nombre_red AS red
                FROM tuberias t
                JOIN redes_hidraulicas r ON r.idred = t.idred
                ORDER BY t.idtuberia
                """;
        return jdbc.queryForList(sql);
    }
}
