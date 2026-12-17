package dao.implementaciones;

import conexion.ConexionBD;
import dao.DAOException;
import dao.LibroDAO;
import modelo.Libro;

import java.sql.*;

public class LibroDAOImplMySQL implements LibroDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO libros VALUES (?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE libros SET titulo = ?, anio = ? WHERE isbn = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM libros WHERE isbn = ?";
    private static final String SQL_BUSCAR =
            "SELECT * FROM libros WHERE isbn = ?";

    private final ConexionBD conexionBD;

    public LibroDAOImplMySQL(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    @Override
    public void insertar(Libro libro) throws DAOException {
        try (Connection conn = conexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, libro.getIsbn());
            ps.setString(2, libro.getTitulo());
            ps.setInt(3, libro.getAnio());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DAOException("Ya existe un libro con el ISBN " + libro.getIsbn(), e);
        } catch (SQLException sqle) {
            throw new DAOException("Error al insertar libro con ISBN " + libro.getIsbn(), sqle);
        }
    }

    @Override
    public boolean actualizar(Libro libro) throws DAOException {
        try (Connection conn = conexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, libro.getTitulo());
            ps.setInt(2, libro.getAnio());
            ps.setString(3, libro.getIsbn());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Error en actualizar Libro " + libro.getIsbn(), e);
        }
    }

    @Override
    public boolean eliminar(String isbn) throws DAOException {
        try (Connection conn = conexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, isbn);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Error en eliminar Libro " + isbn, e);
        }
    }

    @Override
    public Libro buscar(String isbn) throws DAOException {
        try (Connection conn = conexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Libro(
//                            rs.getString("isbn"),
//                            rs.getString("titulo"),
//                            rs.getInt("anio"));
                            rs.getString(1),
                            rs.getString(2),
                            rs.getInt(3));
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DAOException("Error en buscar Libro " + isbn, e);
        }
    }
}
