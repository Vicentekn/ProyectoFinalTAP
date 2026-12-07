package dao;

import model.Tarifa;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación concreta del patrón DAO para la tabla 'tarifas'.
 *
 * PATRÓN DE DISEÑO IMPLEMENTADO: DAO (Data Access Object).
 * Hereda de {@link GenericDAO} aplicando programación genérica {@code <Tarifa>}.
 *
 * @author Vicente Soto García
 * @version 1.0
 */
public class TarifaDAOImpl extends GenericDAO<Tarifa> implements TarifaDAO {

    /**
     * Constructor que inyecta la conexión JDBC hacia la superclase genérica.
     *
     * @param connection Conexión activa a MySQL.
     */
    public TarifaDAOImpl(Connection connection) {
        super(connection);
    }

    /**
     * Busca la tarifa activa correspondiente a un tipo de vehículo.
     *
     * @param tipoVehiculo Categoría del vehículo (Automóvil, Motocicleta, Camioneta).
     * @return Objeto {@link Tarifa} encontrada, o {@code null} si no existe tarifa activa.
     */
    @Override
    public Tarifa buscarPorTipoVehiculo(String tipoVehiculo) {
        String sql = "SELECT * FROM tarifas WHERE tipo_vehiculo = ? AND activo = TRUE LIMIT 1";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, tipoVehiculo);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEntity(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error SQL al buscar tarifa por tipo de vehículo: " + e.getMessage());
        }
        return null;
    }

    /**
     * Obtiene todas las tarifas marcadas como activas, ordenadas por ID.
     *
     * @return Lista de {@link Tarifa} vigentes en el sistema.
     */
    @Override
    public List<Tarifa> listarActivas() {
        List<Tarifa> lista = new ArrayList<>();
        String sql = "SELECT * FROM tarifas WHERE activo = TRUE ORDER BY id ASC";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapResultSetToEntity(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error SQL al listar tarifas activas: " + e.getMessage());
        }
        return lista;
    }

    /**
     * Inserta una nueva tarifa en la base de datos y recupera el ID autogenerado.
     *
     * @param t Objeto {@link Tarifa} con los datos a persistir.
     * @return {@code true} si el registro fue exitoso.
     */
    @Override
    public boolean save(Tarifa t) {
        String sql = "INSERT INTO tarifas (tipo_vehiculo, costo_hora, costo_fraccion, minutos_gracia, costo_boleto_perdido, activo) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, t.getTipoVehiculo());
            stmt.setDouble(2, t.getCostoHora());
            stmt.setDouble(3, t.getCostoFraccion());
            stmt.setInt(4, t.getMinutosGracia());
            stmt.setDouble(5, t.getCostoBoletoPerdido());
            stmt.setBoolean(6, t.isActivo());

            if (stmt.executeUpdate() > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        t.setId(keys.getLong(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error SQL al guardar tarifa: " + e.getMessage());
        }
        return false;
    }

    /**
     * Actualiza los datos de una tarifa existente en la base de datos.
     *
     * @param t Objeto {@link Tarifa} con los valores modificados.
     * @return {@code true} si la actualización fue exitosa.
     */
    @Override
    public boolean update(Tarifa t) {
        String sql = "UPDATE tarifas SET tipo_vehiculo = ?, costo_hora = ?, costo_fraccion = ?, minutos_gracia = ?, costo_boleto_perdido = ?, activo = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, t.getTipoVehiculo());
            stmt.setDouble(2, t.getCostoHora());
            stmt.setDouble(3, t.getCostoFraccion());
            stmt.setInt(4, t.getMinutosGracia());
            stmt.setDouble(5, t.getCostoBoletoPerdido());
            stmt.setBoolean(6, t.isActivo());
            stmt.setLong(7, t.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error SQL al actualizar tarifa: " + e.getMessage());
            return false;
        }
    }

    /**
     * Elimina una tarifa de la base de datos por su identificador.
     *
     * @param id Identificador único de la tarifa a eliminar.
     * @return {@code true} si el registro fue eliminado.
     */
    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM tarifas WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error SQL al eliminar tarifa: " + e.getMessage());
            return false;
        }
    }

    /**
     * Obtiene el listado completo de tarifas registradas, activas e inactivas.
     *
     * @return Lista de todos los objetos {@link Tarifa}.
     */
    @Override
    public List<Tarifa> findAll() {
        List<Tarifa> lista = new ArrayList<>();
        String sql = "SELECT * FROM tarifas ORDER BY id ASC";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapResultSetToEntity(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error SQL al listar todas las tarifas: " + e.getMessage());
        }
        return lista;
    }

    /**
     * Convierte una fila del {@link ResultSet} en un objeto {@link Tarifa}.
     *
     * @param rs Resultado de una consulta SQL sobre la tabla 'tarifas'.
     * @return Objeto {@link Tarifa} con los datos mapeados.
     * @throws SQLException Si ocurre un error al leer las columnas.
     */
    @Override
    protected Tarifa mapResultSetToEntity(ResultSet rs) throws SQLException {
        Tarifa t = new Tarifa();
        t.setId(rs.getLong("id"));
        t.setTipoVehiculo(rs.getString("tipo_vehiculo"));
        t.setCostoHora(rs.getDouble("costo_hora"));
        t.setCostoFraccion(rs.getDouble("costo_fraccion"));
        t.setMinutosGracia(rs.getInt("minutos_gracia"));
        t.setCostoBoletoPerdido(rs.getDouble("costo_boleto_perdido"));
        t.setActivo(rs.getBoolean("activo"));
        return t;
    }
}