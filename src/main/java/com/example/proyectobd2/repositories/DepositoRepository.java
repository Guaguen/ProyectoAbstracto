package com.example.proyectobd2.repositories;

import com.example.proyectobd2.dto.DepositoRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class DepositoRepository {

    private final JdbcTemplate jdbc;

    public DepositoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Los alias (AS) dejan las columnas con los mismos nombres que usa el front
    private static final String SELECT_DEPOSITO = """
            SELECT d.iddeposito AS id,
                   d.idcolonia AS id_colonia,
                   d.nombre_deposito,
                   d.capacidad_litros,
                   d.nivel_actual_litros,
                   d.tipo_deposito,
                   d.ubicacion,
                   d.fecha_instalacion::text AS fecha_instalacion,
                   d.estado,
                   c.nombre_colonia AS colonia
            FROM depositos d
            JOIN colonias c ON c.idcolonia = d.idcolonia
            """;

    private static final String SELECT_SENSORES_DEL_DEPOSITO = """
            SELECT s.idsensor AS id,
                   s.iddeposito AS id_deposito,
                   s.tipo_sensor,
                   s.marca,
                   s.modelo,
                   s.fecha_instalacion::text AS fecha_instalacion,
                   s.ultima_conexion::text AS ultima_conexion,
                   s.estado,
                   (SELECT l.nivel_agua_litros
                    FROM lecturas l
                    WHERE l.idsensor = s.idsensor
                    ORDER BY l.fecha DESC, l.hora DESC
                    LIMIT 1) AS ultimo_nivel_litros
            FROM sensores s
            WHERE s.iddeposito = ?
            ORDER BY s.idsensor
            """;

    private static final String SELECT_LECTURAS_DEL_DEPOSITO = """
            SELECT l.idlectura AS id,
                   l.idsensor AS id_sensor,
                   l.fecha::text AS fecha,
                   to_char(l.hora, 'HH24:MI') AS hora,
                   l.nivel_agua_litros,
                   l.porcentaje_llenado,
                   l.temperatura,
                   l.observaciones
            FROM lecturas l
            JOIN sensores s ON s.idsensor = l.idsensor
            WHERE s.iddeposito = ?
            ORDER BY l.fecha DESC, l.hora DESC
            """;

    private static final String SELECT_ABASTECIMIENTOS_DEL_DEPOSITO = """
            SELECT a.idabastecimiento AS id,
                   a.iddeposito AS id_deposito,
                   a.idfuente AS id_fuente,
                   a.responsable,
                   a.fecha::text AS fecha,
                   to_char(a.hora, 'HH24:MI') AS hora,
                   a.litros_recibidos,
                   f.nombre_fuente AS fuente,
                   f.tipo_fuente
            FROM abastecimientos a
            JOIN fuentes_abastecimiento f ON f.idfuente = a.idfuente
            WHERE a.iddeposito = ?
            ORDER BY a.idabastecimiento
            """;

    public List<Map<String, Object>> listar() {
        return jdbc.queryForList(SELECT_DEPOSITO + " ORDER BY d.iddeposito");
    }

    public List<Map<String, Object>> buscar(int id) {
        return jdbc.queryForList(SELECT_DEPOSITO + " WHERE d.iddeposito = ?", id);
    }

    public List<Map<String, Object>> sensoresDe(int idDeposito) {
        return jdbc.queryForList(SELECT_SENSORES_DEL_DEPOSITO, idDeposito);
    }

    public List<Map<String, Object>> lecturasDe(int idDeposito) {
        return jdbc.queryForList(SELECT_LECTURAS_DEL_DEPOSITO, idDeposito);
    }

    public List<Map<String, Object>> abastecimientosDe(int idDeposito) {
        return jdbc.queryForList(SELECT_ABASTECIMIENTOS_DEL_DEPOSITO, idDeposito);
    }

    // El formulario manda el nombre de la colonia; aquí se busca su id
    public List<Integer> idsDeColonia(String nombre) {
        return jdbc.queryForList("SELECT idcolonia FROM colonias WHERE nombre_colonia = ?", Integer.class, nombre);
    }

    public int crear(int idColonia, DepositoRequest d) {
        String sql = """
                INSERT INTO depositos (idcolonia, nombre_deposito, capacidad_litros, nivel_actual_litros,
                                       tipo_deposito, ubicacion, fecha_instalacion, estado)
                VALUES (?, ?, ?, ?, ?, ?, ?, COALESCE(?::varchar, 'Activo'))
                RETURNING iddeposito
                """;
        return jdbc.queryForObject(sql, Integer.class,
                idColonia, d.nombreDeposito(), d.capacidadLitros(), d.nivelActualLitros(),
                d.tipoDeposito(), d.ubicacion(), d.fechaInstalacion(), d.estado());
    }

    public int actualizar(int id, int idColonia, DepositoRequest d) {
        String sql = """
                UPDATE depositos
                SET idcolonia = ?,
                    nombre_deposito = ?,
                    capacidad_litros = ?,
                    nivel_actual_litros = ?,
                    tipo_deposito = ?,
                    ubicacion = ?,
                    fecha_instalacion = ?,
                    estado = COALESCE(?::varchar, estado)
                WHERE iddeposito = ?
                """;
        return jdbc.update(sql,
                idColonia, d.nombreDeposito(), d.capacidadLitros(), d.nivelActualLitros(),
                d.tipoDeposito(), d.ubicacion(), d.fechaInstalacion(), d.estado(), id);
    }

    public int eliminar(int id) {
        return jdbc.update("DELETE FROM depositos WHERE iddeposito = ?", id);
    }
}