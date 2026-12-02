package pe.ferreteria.dao;

import pe.ferreteria.infraestructura.ConexionBD;
import pe.ferreteria.modelo.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) de Usuario: concentra las consultas JDBC (con
 * PreparedStatement) sobre las tablas relacionadas. No contiene reglas de
 * negocio.
 */
public class UsuarioDAO {

    public boolean insertar(Usuario usuario) {

        String sql = """
                INSERT INTO Usuario
                (username, nombre, apellidos, correo, password, rol, activo)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, usuario.getUsername());
            ps.setString(2, usuario.getNombre());
            ps.setString(3, usuario.getApellidos());
            ps.setString(4, usuario.getCorreo());
            ps.setString(5, usuario.getPassword());
            ps.setString(6, usuario.getRol());
            ps.setBoolean(7, usuario.isActivo());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al insertar usuario: " + e.getMessage());
            return false;
        }
    }

    public List<Usuario> listar() {

        List<Usuario> lista = new ArrayList<>();

        String sql = "SELECT * FROM Usuario WHERE activo = true AND rol <> 'WEB' ORDER BY id_usuario";

        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Usuario usuario = new Usuario();

                usuario.setIdUsuario(rs.getInt("id_usuario"));
                usuario.setUsername(rs.getString("username"));
                usuario.setNombre(rs.getString("nombre"));
                usuario.setApellidos(rs.getString("apellidos"));
                usuario.setCorreo(rs.getString("correo"));
                usuario.setPassword(rs.getString("password"));
                usuario.setRol(rs.getString("rol"));
                usuario.setActivo(rs.getBoolean("activo"));

                lista.add(usuario);
            }

        } catch (SQLException e) {
            System.out.println("Error al listar usuarios: " + e.getMessage());
        }

        return lista;
    }

    public List<Usuario> listarTodos() {

        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM Usuario WHERE rol <> 'WEB' ORDER BY id_usuario";

        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Usuario usuario = new Usuario();
                usuario.setIdUsuario(rs.getInt("id_usuario"));
                usuario.setUsername(rs.getString("username"));
                usuario.setNombre(rs.getString("nombre"));
                usuario.setApellidos(rs.getString("apellidos"));
                usuario.setCorreo(rs.getString("correo"));
                usuario.setPassword(rs.getString("password"));
                usuario.setRol(rs.getString("rol"));
                usuario.setActivo(rs.getBoolean("activo"));
                lista.add(usuario);
            }

        } catch (SQLException e) {
            System.out.println("Error al listar todos los usuarios: " + e.getMessage());
        }

        return lista;
    }

    public List<Usuario> listarKardex() {

        List<Usuario> lista = new ArrayList<>();

        String sql = "SELECT * FROM Usuario WHERE activo = true ORDER BY id_usuario";

        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Usuario usuario = new Usuario();

                usuario.setIdUsuario(rs.getInt("id_usuario"));
                usuario.setUsername(rs.getString("username"));
                usuario.setNombre(rs.getString("nombre"));
                usuario.setApellidos(rs.getString("apellidos"));
                usuario.setCorreo(rs.getString("correo"));
                usuario.setPassword(rs.getString("password"));
                usuario.setRol(rs.getString("rol"));
                usuario.setActivo(rs.getBoolean("activo"));

                lista.add(usuario);
            }

        } catch (SQLException e) {
            System.out.println("Error al listar usuarios para Kardex: " + e.getMessage());
        }

        return lista;
    }

    public boolean actualizar(Usuario usuario) {

        String sql = """
                UPDATE Usuario
                SET username = ?, nombre = ?, apellidos = ?,
                    correo = ?, rol = ?
                WHERE id_usuario = ?
                """;

        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, usuario.getUsername());
            ps.setString(2, usuario.getNombre());
            ps.setString(3, usuario.getApellidos());
            ps.setString(4, usuario.getCorreo());
            ps.setString(5, usuario.getRol());
            ps.setInt(6, usuario.getIdUsuario());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar usuario: " + e.getMessage());
            return false;
        }
    }

    public boolean cambiarEstado(int idUsuario, boolean activo) {

        String sql = "UPDATE Usuario SET activo = ? WHERE id_usuario = ?";

        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setBoolean(1, activo);
            ps.setInt(2, idUsuario);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al cambiar el estado del usuario: " + e.getMessage());
            return false;
        }
    }

    public int contarAdministradoresActivos() {

        String sql = """
            SELECT COUNT(*)
            FROM Usuario
            WHERE rol = 'Administrador'
              AND activo = true
            """;

        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.out.println("Error al contar administradores activos: " + e.getMessage());
        }

        return 0;
    }

    public boolean existeUsername(String username) {

        String sql = "SELECT COUNT(*) FROM Usuario WHERE username = ?";

        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al verificar usuario: " + e.getMessage());
        }

        return false;
    }

    public boolean cambiarPassword(int idUsuario, String nuevaPassword) {

        String sql = "UPDATE Usuario SET password = ? WHERE id_usuario = ?";

        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, nuevaPassword);
            ps.setInt(2, idUsuario);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al cambiar contraseña: " + e.getMessage());
            return false;
        }
    }

    public Usuario buscarActivoPorUsername(String username) {
        String sql = """
            SELECT *
            FROM Usuario
            WHERE username = ?
              AND activo = true
            """;

        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario usuario = new Usuario();
                    usuario.setIdUsuario(rs.getInt("id_usuario"));
                    usuario.setUsername(rs.getString("username"));
                    usuario.setNombre(rs.getString("nombre"));
                    usuario.setApellidos(rs.getString("apellidos"));
                    usuario.setCorreo(rs.getString("correo"));
                    usuario.setPassword(rs.getString("password"));
                    usuario.setRol(rs.getString("rol"));
                    usuario.setActivo(rs.getBoolean("activo"));
                    return usuario;
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar usuario activo: " + e.getMessage());
        }

        return null;
    }

    public Usuario buscarPorId(int idUsuario) {

        String sql = """
            SELECT *
            FROM Usuario
            WHERE id_usuario = ?
            """;

        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Usuario usuario = new Usuario();

                    usuario.setIdUsuario(
                            rs.getInt("id_usuario")
                    );

                    usuario.setUsername(
                            rs.getString("username")
                    );

                    usuario.setNombre(
                            rs.getString("nombre")
                    );

                    usuario.setApellidos(
                            rs.getString("apellidos")
                    );

                    usuario.setCorreo(
                            rs.getString("correo")
                    );

                    usuario.setRol(
                            rs.getString("rol")
                    );

                    usuario.setActivo(
                            rs.getBoolean("activo")
                    );

                    return usuario;
                }
            }

        } catch (SQLException e) {

            System.out.println(
                    "Error al buscar usuario por ID: "
                    + e.getMessage()
            );
        }

        return null;
    }

    public String obtenerPassword(int idUsuario) {

        String sql = "SELECT password FROM Usuario WHERE id_usuario = ?";

        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getString("password");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al obtener contraseña: " + e.getMessage());
        }

        return null;
    }

    /*
 * Actualiza solo los datos personales de la propia cuenta.
 * No toca usuario, rol ni estado. Si passwordHash es null,
 * la contraseña se mantiene igual.
     */
    public boolean actualizarPerfil(int idUsuario, String nombre,
            String apellidos, String correo, String passwordHash) {

        String sql = """
            UPDATE Usuario
            SET nombre = ?, apellidos = ?, correo = ?,
                password = COALESCE(?, password)
            WHERE id_usuario = ?
            """;

        try (Connection cn = ConexionBD.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, nombre);
            ps.setString(2, apellidos);
            ps.setString(3, correo);
            ps.setString(4, passwordHash);
            ps.setInt(5, idUsuario);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar perfil: " + e.getMessage());
            return false;
        }
    }

}
