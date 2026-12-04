package com.example.proyectobd2.repositories;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

// Consultas de la administración de usuarios (el login usa UsuarioRepository)
@Repository
public class UsuarioAdminRepository {

    private final JdbcTemplate jdbc;

    public UsuarioAdminRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Nunca se regresa la contraseña. El nombre completo sale de ciudadanos o de técnicos.
    private static final String SELECT_USUARIO = """
            SELECT u.idusuario AS id,
                   u.nombre_usuario,
                   u.correo,
                   u.telefono,
                   u.fecha_registro::text AS fecha_registro,
                   u.estado,
                   u.idrol AS id_rol,
                   r.nombre_rol AS rol,
                   r.descripcion AS descripcion_rol,
                   COALESCE(
                       (SELECT concat_ws(' ', c.nombre, c.apellido_paterno, c.apellido_materno)
                        FROM ciudadanos c WHERE c.idusuario = u.idusuario LIMIT 1),
                       (SELECT concat_ws(' ', t.nombre, t.apellido_paterno, t.apellido_materno)
                        FROM tecnicos t WHERE LOWER(t.correo) = LOWER(u.correo) LIMIT 1),
                       '') AS nombre_completo
            FROM usuarios u
            JOIN roles r ON r.idrol = u.idrol
            """;

    public List<Map<String, Object>> listar() {
        return jdbc.queryForList(SELECT_USUARIO + " ORDER BY u.idusuario");
    }

    public List<Map<String, Object>> buscar(int id) {
        return jdbc.queryForList(SELECT_USUARIO + " WHERE u.idusuario = ?", id);
    }

    public List<Map<String, Object>> roles() {
        String sql = "SELECT idrol AS id, nombre_rol, descripcion, estado FROM roles ORDER BY idrol";
        return jdbc.queryForList(sql);
    }

    public List<Integer> idsDeRol(String nombre) {
        return jdbc.queryForList("SELECT idrol FROM roles WHERE nombre_rol = ?", Integer.class, nombre);
    }

    // Revisa si el correo ya lo usa otro usuario (idExcluido es el usuario que se está editando)
    public boolean correoEnUso(String correo, int idExcluido) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE LOWER(correo) = LOWER(?) AND idusuario <> ?";
        return jdbc.queryForObject(sql, Integer.class, correo, idExcluido) > 0;
    }

    public int crear(String nombre, String correo, String contrasenaHash, String telefono,
                     String estado, int idRol) {
        String sql = """
                INSERT INTO usuarios (nombre_usuario, correo, contrasena_hash, telefono, estado, idrol)
                VALUES (?, ?, ?, ?, COALESCE(?::varchar, 'activo'), ?)
                RETURNING idusuario
                """;
        return jdbc.queryForObject(sql, Integer.class, nombre, correo, contrasenaHash, telefono, estado, idRol);
    }

    // Si contrasenaHash es null, la contraseña se queda como estaba
    public int actualizar(int id, String nombre, String correo, String contrasenaHash, String telefono,
                          String estado, int idRol) {
        String sql = """
                UPDATE usuarios
                SET nombre_usuario = ?,
                    correo = ?,
                    contrasena_hash = COALESCE(?::varchar, contrasena_hash),
                    telefono = ?,
                    estado = COALESCE(?::varchar, estado),
                    idrol = ?
                WHERE idusuario = ?
                """;
        return jdbc.update(sql, nombre, correo, contrasenaHash, telefono, estado, idRol, id);
    }

    public int eliminar(int id) {
        return jdbc.update("DELETE FROM usuarios WHERE idusuario = ?", id);
    }
}