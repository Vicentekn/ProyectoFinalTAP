package dao;

import model.Usuario;
import security.HashUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación concreta del patrón Data Access Object (DAO) para la tabla 'usuarios'.
 *
 * PATRÓN DE DISEÑO IMPLEMENTADO: DAO (Data Access Object).
 * Justificación: Encapsula toda la lógica de acceso a datos y sentencias SQL en una capa
 * independiente, utilizando {@link PreparedStatement} para prevenir ataques de inyección SQL.
 *
 * @author Vicente Soto García
 * @version 1.0
 */
public class UsuarioDAOImpl extends GenericDAO<Usuario> implements UsuarioDAO {

    /**
     * Constructor que inyecta la conexión JDBC hacia la superclase genérica.
     * @param connection Conexión activa a MySQL.
     */
    public UsuarioDAOImpl(Connection connection) {
        super(connection);
    }

    /**
     * Verifica las credenciales de un usuario aplicando hash SHA-1 a la contraseña
     * ingresada y comparándola con la almacenada en la base de datos.
     *
     * @param username      Nombre de usuario ingresado en el formulario.
     * @param passwordPlano Contraseña en texto plano.
     * @return Objeto {@link Usuario} si las credenciales son válidas y la cuenta está activa;
     *         {@code null} en caso contrario.
     */
    @Override
    public Usuario autenticar(String username, String passwordPlano) {
        String sql = "SELECT * FROM usuarios WHERE username = ? AND password = ? AND activo = TRUE";
        // Encripta la entrada del usuario a SHA-1 antes de compararla con la BD
        String passwordEncriptada = HashUtil.sha1(passwordPlano);

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, passwordEncriptada);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEntity(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error SQL al autenticar usuario: " + e.getMessage());
        }
        return null;
    }

    /**
     * Inserta un nuevo usuario en la base de datos cifrando su contraseña con SHA-1
     * y recupera el ID autogenerado.
     *
     * @param u Objeto {@link Usuario} con los datos a persistir (password en texto plano).
     * @return {@code true} si el registro fue exitoso.
     */
    @Override
    public boolean save(Usuario u) {
        String sql = "INSERT INTO usuarios (nombre, username, password, rol, activo) VALUES (?, ?, ?, ?, ?)";
        // Solicita el retorno de las llaves primarias autogeneradas por MySQL
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, u.getNombre());
            stmt.setString(2, u.getUsername());
            stmt.setString(3, HashUtil.sha1(u.getPassword())); // Aplica hash SHA-1 antes de persistir
            stmt.setString(4, u.getRol());
            stmt.setBoolean(5, u.isActivo());

            if (stmt.executeUpdate() > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        u.setId(keys.getLong(1)); // Asigna el ID generado al objeto en memoria
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error SQL al guardar nuevo usuario: " + e.getMessage());
        }
        return false;
    }

    /**
     * Actualiza los datos de un usuario existente en la base de datos.
     *
     * @param u Objeto {@link Usuario} con los valores modificados.
     * @return {@code true} si la actualización fue exitosa.
     */
    @Override
    public boolean update(Usuario u) {
        String sql = "UPDATE usuarios SET nombre = ?, username = ?, password = ?, rol = ?, activo = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, u.getNombre());
            stmt.setString(2, u.getUsername());
            stmt.setString(3, u.getPassword());
            stmt.setString(4, u.getRol());
            stmt.setBoolean(5, u.isActivo());
            stmt.setLong(6, u.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error SQL al actualizar usuario: " + e.getMessage());
            return false;
        }
    }

    /**
     * Elimina un usuario de la base de datos por su identificador.
     *
     * @param id Identificador único del usuario a eliminar.
     * @return {@code true} si el registro fue eliminado.
     */
    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM usuarios WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error SQL al eliminar usuario: " + e.getMessage());
            return false;
        }
    }

    /**
     * Obtiene el listado completo de usuarios registrados en el sistema.
     *
     * @return Lista de todos los objetos {@link Usuario}.
     */
    @Override
    public List<Usuario> findAll() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapResultSetToEntity(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error SQL al obtener el listado de usuarios: " + e.getMessage());
        }
        return lista;
    }

    /**
     * Convierte una fila del {@link ResultSet} en un objeto {@link Usuario}.
     *
     * @param rs Resultado de una consulta SQL sobre la tabla 'usuarios'.
     * @return Objeto {@link Usuario} con los datos mapeados.
     * @throws SQLException Si ocurre un error al leer las columnas.
     */
    @Override
    protected Usuario mapResultSetToEntity(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getLong("id"));
        u.setNombre(rs.getString("nombre"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setRol(rs.getString("rol"));
        u.setActivo(rs.getBoolean("activo"));

        Timestamp ts = rs.getTimestamp("fecha_creacion");
        if (ts != null) {
            u.setFechaCreacion(ts.toLocalDateTime());
        }
        return u;
    }
}