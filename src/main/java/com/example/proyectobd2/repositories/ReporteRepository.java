package com.example.proyectobd2.repositories;

import com.example.proyectobd2.dto.ReporteRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class ReporteRepository {

    private final JdbcTemplate jdbc;

    public ReporteRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Los alias (AS) dejan las columnas con los mismos nombres que usa el front
    private static final String SELECT_REPORTE = """
            SELECT r.idreporte AS id,
                   r.idusuario AS id_usuario,
                   r.idcategoria AS id_categoria,
                   r.idtuberia AS id_tuberia,
                   r.titulo,
                   r.descripcion,
                   r.fecha_reporte::text AS fecha_reporte,
                   to_char(r.hora_reporte, 'HH24:MI') AS hora_reporte,
                   r.ubicacion,
                   r.fotografia,
                   r.nivel_prioridad,
                   r.estado,
                   u.nombre_usuario AS usuario,
                   c.nombre_categoria AS categoria,
                   c.nivel_gravedad,
                   COALESCE(t.codigo_tuberia || ' (' || t.ubicacion || ')', '') AS tuberia,
                   COALESCE((SELECT co.nombre_colonia
                             FROM reporte_vivienda rv
                             JOIN viviendas v ON v.idvivienda = rv.idvivienda
                             JOIN colonias co ON co.idcolonia = v.idcolonia
                             WHERE rv.idreporte = r.idreporte
                             ORDER BY rv.idreportevivienda
                             LIMIT 1), '') AS colonia
            FROM reportes r
            JOIN usuarios u ON u.idusuario = r.idusuario
            JOIN categorias_incidencia c ON c.idcategoria = r.idcategoria
            LEFT JOIN tuberias t ON t.idtuberia = r.idtuberia
            """;

    private static final String SELECT_VIVIENDAS_DEL_REPORTE = """
            SELECT v.idvivienda AS id,
                   v.idcolonia AS id_colonia,
                   v.calle,
                   v.numero_exterior,
                   v.numero_interior,
                   v.referencia,
                   v.numero_habitantes,
                   v.tipo_vivienda,
                   co.nombre_colonia AS colonia,
                   v.calle || ' ' || v.numero_exterior
                       || CASE WHEN v.numero_interior IS NULL OR v.numero_interior = ''
                               THEN '' ELSE ' int. ' || v.numero_interior END AS direccion
            FROM reporte_vivienda rv
            JOIN viviendas v ON v.idvivienda = rv.idvivienda
            JOIN colonias co ON co.idcolonia = v.idcolonia
            WHERE rv.idreporte = ?
            ORDER BY rv.idreportevivienda
            """;

    private static final String SELECT_ASIGNACIONES_DEL_REPORTE = """
            SELECT a.idasignacion AS id,
                   a.idreporte AS id_reporte,
                   a.idtecnico AS id_tecnico,
                   a.fecha_asignacion::text AS fecha_asignacion,
                   a.fecha_inicio::text AS fecha_inicio,
                   a.fecha_termino::text AS fecha_termino,
                   a.observaciones,
                   a.estado,
                   a.resultado_atencion,
                   concat_ws(' ', t.nombre, t.apellido_paterno, t.apellido_materno) AS tecnico
            FROM asignaciones a
            JOIN tecnicos t ON t.idtecnico = a.idtecnico
            WHERE a.idreporte = ?
            ORDER BY a.idasignacion
            """;

    public List<Map<String, Object>> listar() {
        return jdbc.queryForList(SELECT_REPORTE + " ORDER BY r.idreporte");
    }

    public List<Map<String, Object>> buscar(int id) {
        return jdbc.queryForList(SELECT_REPORTE + " WHERE r.idreporte = ?", id);
    }

    public List<Map<String, Object>> viviendasDe(int idReporte) {
        return jdbc.queryForList(SELECT_VIVIENDAS_DEL_REPORTE, idReporte);
    }

    public List<Map<String, Object>> asignacionesDe(int idReporte) {
        return jdbc.queryForList(SELECT_ASIGNACIONES_DEL_REPORTE, idReporte);
    }

    // Si no mandan fecha se usa la de hoy; la hora siempre es la actual (hora de México)
    public int crear(int idUsuario, ReporteRequest r) {
        String sql = """
                INSERT INTO reportes (idusuario, idcategoria, idtuberia, titulo, descripcion,
                                      fecha_reporte, hora_reporte, ubicacion, fotografia,
                                      nivel_prioridad, estado)
                VALUES (?, ?, ?::int, ?, ?,
                        COALESCE(?::date, (now() AT TIME ZONE 'America/Mexico_City')::date),
                        (now() AT TIME ZONE 'America/Mexico_City')::time(0),
                        ?, ?, ?, COALESCE(?::varchar, 'Pendiente'))
                RETURNING idreporte
                """;
        return jdbc.queryForObject(sql, Integer.class,
                idUsuario, r.idCategoria(), r.idTuberia(), r.titulo(), r.descripcion(),
                r.fechaReporte(), r.ubicacion(), r.fotografia(), r.nivelPrioridad(), r.estado());
    }

    public int actualizar(int id, ReporteRequest r) {
        String sql = """
                UPDATE reportes
                SET idcategoria = ?,
                    idtuberia = ?::int,
                    titulo = ?,
                    descripcion = ?,
                    fecha_reporte = COALESCE(?::date, fecha_reporte),
                    ubicacion = ?,
                    fotografia = COALESCE(?::varchar, fotografia),
                    nivel_prioridad = ?,
                    estado = COALESCE(?::varchar, estado)
                WHERE idreporte = ?
                """;
        return jdbc.update(sql,
                r.idCategoria(), r.idTuberia(), r.titulo(), r.descripcion(), r.fechaReporte(),
                r.ubicacion(), r.fotografia(), r.nivelPrioridad(), r.estado(), id);
    }

    public void vincularVivienda(int idReporte, int idVivienda) {
        jdbc.update("INSERT INTO reporte_vivienda (idreporte, idvivienda) VALUES (?, ?)", idReporte, idVivienda);
    }

    public void quitarViviendas(int idReporte) {
        jdbc.update("DELETE FROM reporte_vivienda WHERE idreporte = ?", idReporte);
    }

    public void quitarAsignaciones(int idReporte) {
        jdbc.update("DELETE FROM asignaciones WHERE idreporte = ?", idReporte);
    }

    public int eliminar(int id) {
        return jdbc.update("DELETE FROM reportes WHERE idreporte = ?", id);
    }
}