package com.example.proyectobd2.repositories;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

// Consultas de lectura: categorías, técnicos, asignaciones, mantenimientos y notificaciones
@Repository
public class SeguimientoRepository {

    private final JdbcTemplate jdbc;

    public SeguimientoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Mantenimientos y notificaciones guardan solo el tipo y el id del elemento.
    // Este texto SQL arma el nombre del elemento según su tipo.
    private static String nombreDelElemento(String tipo, String id) {
        return """
                COALESCE(CASE
                    WHEN %1$s IN ('Deposito', 'Depósito') THEN
                        (SELECT d.nombre_deposito FROM depositos d WHERE d.iddeposito = %2$s)
                    WHEN %1$s = 'Red' THEN
                        (SELECT rh.nombre_red FROM redes_hidraulicas rh WHERE rh.idred = %2$s)
                    WHEN %1$s = 'Reporte' THEN
                        (SELECT rp.titulo FROM reportes rp WHERE rp.idreporte = %2$s)
                    WHEN %1$s IN ('Tuberia', 'Tubería') THEN
                        (SELECT tu.codigo_tuberia || ' (' || tu.ubicacion || ')'
                         FROM tuberias tu WHERE tu.idtuberia = %2$s)
                    WHEN %1$s = 'Sensor' THEN
                        (SELECT 'Sensor ' || se.idsensor || ' (' || de.nombre_deposito || ')'
                         FROM sensores se JOIN depositos de ON de.iddeposito = se.iddeposito
                         WHERE se.idsensor = %2$s)
                END, %1$s || ' ' || %2$s)
                """.formatted(tipo, id);
    }

    public List<Map<String, Object>> categorias() {
        String sql = """
                SELECT idcategoria AS id, nombre_categoria, descripcion, nivel_gravedad, estado
                FROM categorias_incidencia
                ORDER BY idcategoria
                """;
        return jdbc.queryForList(sql);
    }

    public List<Map<String, Object>> tecnicos() {
        String sql = """
                SELECT t.idtecnico AS id,
                       t.nombre,
                       t.apellido_paterno,
                       t.apellido_materno,
                       t.telefono,
                       t.correo,
                       t.especialidad,
                       t.fecha_contratacion::text AS fecha_contratacion,
                       t.disponibilidad,
                       concat_ws(' ', t.nombre, t.apellido_paterno, t.apellido_materno) AS nombre_completo,
                       (SELECT COUNT(*) FROM asignaciones a WHERE a.idtecnico = t.idtecnico)::int AS reportes_asignados
                FROM tecnicos t
                ORDER BY t.idtecnico
                """;
        return jdbc.queryForList(sql);
    }

    public List<Map<String, Object>> asignaciones() {
        String sql = """
                SELECT a.idasignacion AS id,
                       a.idreporte AS id_reporte,
                       a.idtecnico AS id_tecnico,
                       a.fecha_asignacion::text AS fecha_asignacion,
                       a.fecha_inicio::text AS fecha_inicio,
                       a.fecha_termino::text AS fecha_termino,
                       a.observaciones,
                       a.estado,
                       a.resultado_atencion,
                       r.titulo AS reporte,
                       concat_ws(' ', t.nombre, t.apellido_paterno, t.apellido_materno) AS tecnico
                FROM asignaciones a
                JOIN reportes r ON r.idreporte = a.idreporte
                JOIN tecnicos t ON t.idtecnico = a.idtecnico
                ORDER BY a.idasignacion
                """;
        return jdbc.queryForList(sql);
    }

    public List<Map<String, Object>> mantenimientos() {
        String sql = """
                SELECT m.idmantenimiento AS id,
                       m.idtecnico AS id_tecnico,
                       m.tipo_elemento,
                       m.id_elemento,
                       m.tipo_mantenimiento,
                       m.fecha::text AS fecha,
                       m.costo,
                       m.observaciones,
                       concat_ws(' ', t.nombre, t.apellido_paterno, t.apellido_materno) AS tecnico,
                       %s AS elemento
                FROM mantenimientos m
                JOIN tecnicos t ON t.idtecnico = m.idtecnico
                ORDER BY m.idmantenimiento
                """.formatted(nombreDelElemento("m.tipo_elemento", "m.id_elemento"));
        return jdbc.queryForList(sql);
    }

    public List<Map<String, Object>> notificaciones() {
        String sql = """
                SELECT n.idnotificacion AS id,
                       n.idusuario AS id_usuario,
                       n.tipo_origen,
                       n.id_origen,
                       n.tipo_alerta,
                       n.mensaje,
                       n.fecha::text AS fecha,
                       to_char(n.hora, 'HH24:MI') AS hora,
                       n.estado,
                       u.nombre_usuario AS usuario,
                       %s AS origen
                FROM notificaciones n
                JOIN usuarios u ON u.idusuario = n.idusuario
                ORDER BY n.idnotificacion
                """.formatted(nombreDelElemento("n.tipo_origen", "n.id_origen"));
        return jdbc.queryForList(sql);
    }
}