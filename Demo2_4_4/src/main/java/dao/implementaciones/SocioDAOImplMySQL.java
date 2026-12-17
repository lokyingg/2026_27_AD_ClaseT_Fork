package dao.implementaciones;

import conexion.ConexionBD;
import dao.DAOException;
import dao.SocioDAO;
import modelo.Socio;

import java.sql.*;

public class SocioDAOImplMySQL implements SocioDAO {
    private static final String SQL_INSERTAR =
            "INSERT INTO socios VALUES (?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE socios SET nombre = ?, email = ? WHERE id_socio = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM socios WHERE id_socio = ?";
    private static final String SQL_BUSCAR =
            "SELECT * FROM socios WHERE id_socio = ?";

    private final ConexionBD conexionBD;

    public SocioDAOImplMySQL(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    @Override
    public void insertar(Socio socio) throws DAOException {
        try (Connection conn = conexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR)) {
            ps.setInt(1, socio.getId());
            ps.setString(2, socio.getNombre());
            ps.setString(3, socio.getEmail());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DAOException("Ya existe un socio con el ISBN " + socio.getId(), e);
        } catch (SQLException sqle) {
            throw new DAOException("Error al insertar socio con ISBN " + socio.getId(), sqle);
        }
    }

    @Override
    public boolean actualizar(Socio socio) throws DAOException {
        try (Connection conn = conexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, socio.getNombre());
            ps.setString(2, socio.getEmail());
            ps.setInt(3, socio.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Error en actualizar Socio " + socio.getId(), e);
        }
    }

    @Override
    public boolean eliminar(Integer id) throws DAOException {
        try (Connection conn = conexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Error en eliminar Socio " + id, e);
        }
    }

    @Override
    public Socio buscar(Integer id) throws DAOException {
        try (Connection conn = conexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_BUSCAR)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Socio(
//                            rs.getInt("id_socio"),
//                            rs.getString("nombre"),
//                            rs.getString("email"));
                            rs.getInt(1),
                            rs.getString(2),
                            rs.getString(3));
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DAOException("Error en buscar Socio " + id, e);
        }
    }
}
