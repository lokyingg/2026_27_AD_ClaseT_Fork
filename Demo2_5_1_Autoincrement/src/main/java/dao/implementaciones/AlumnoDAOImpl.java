package dao.implementaciones;

import conexion.ConexionBD;
import dao.AlumnoDAO;
import dao.DAOException;
import modelo.Alumno;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlumnoDAOImpl implements AlumnoDAO {
    // Definir strings para insertar y buscar por id
    private static final String SQL_INSERTAR = """
                INSERT INTO alumnos (nombre, email, ciclo) VALUES (?, ?, ?);
            """;
    private static final String SQL_BUSCAR = """
                SELECT * FROM alumnos WHERE id_alumno = ?;
            """;
    private static final String SQL_LISTAR = """
                SELECT * FROM  alumnos ORDER BY id_alumno;
            """;
    private static final String SQL_BUSCAR_POR_CICLO = """
                SELECT * FROM alumnos WHERE ciclo = ? ORDER BY nombre ASC;
            """;

    private static final String SQL_COLUMNAS = "SELECT * FROM alumnos LIMIT 0";

    // Atributo ConexionBD
    private ConexionBD conexionBD;

    // Constructor de la clase
    public AlumnoDAOImpl(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    // Métodos a implementar
    @Override
    public Alumno insertar(Alumno alumno) throws DAOException {
        try (Connection conn = conexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR,
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, alumno.getNombre());
            ps.setString(2, alumno.getEmail());
            ps.setString(3, alumno.getCiclo());
            ps.executeUpdate();

            try (ResultSet rsClaves = ps.getGeneratedKeys()) {
                if (rsClaves.next()) {
                    int idGenerado = rsClaves.getInt(1);
                    return new Alumno(idGenerado, alumno.getNombre(),
                            alumno.getEmail(), alumno.getCiclo());
                }
                throw new SQLException("La BBDD no ha generado clave");
                //return null;
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DAOException("Ya existe un alumno con el email " + alumno.getEmail(), e);
        } catch (SQLException e) {
            throw new DAOException("Error en insertar Alumno " + alumno.getEmail(), e);
        }
    }

    @Override
    public Alumno buscar(int id) throws DAOException {
        try (Connection conn = conexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_BUSCAR)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Error en buscar Alumno " + id, e);
        }
    }

    // Convierte la fila actual del ResultSet en un objeto Alumno
    private static Alumno mapear(ResultSet rs) throws SQLException {
        return new Alumno(
//                rs.getInt("id_alumno"),
//                rs.getString("nombre"),
//                rs.getString("email"),
//                rs.getString("ciclo"));
                rs.getInt(1),
                rs.getString(2),
                rs.getString(3),
                rs.getString(4));
    }

//    // OPCIÓN SIN MÉTODO MAPEAR
//    @Override
//    public Alumno buscar(int id) throws DAOException {
//        try (Connection conn = conexionBD.obtenerConexion();
//             PreparedStatement ps = conn.prepareStatement(SQL_BUSCAR)) {
//
//            ps.setInt(1, id);
//
//            try (ResultSet rs = ps.executeQuery()) {
//                if (rs.next()) {
//                    return new Alumno(
//                            rs.getInt(1),
//                            rs.getString(2),
//                            rs.getString(3),
//                            rs.getString(4)
//                    );
//                }
//                return null;
//            }
//
//        } catch (SQLException e) {
//            throw new DAOException("Error en buscar Alumno " + id, e);
//        }
//    }

    @Override
    public List<Alumno> listar() throws DAOException {
        try (Connection conn = conexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            List<Alumno> alumnos = new ArrayList<>();
            while (rs.next()) {
                alumnos.add(mapear(rs));
            }
            return alumnos;
        } catch (SQLException e) {
            throw new DAOException("Error en listar Alumnos", e);
        }
    }

    @Override
    public List<Alumno> buscarPorCiclo(String ciclo) throws DAOException {
        try (Connection conn = conexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_BUSCAR_POR_CICLO)) {
            ps.setString(1, ciclo);
            try (ResultSet rs = ps.executeQuery()) {
                List<Alumno> alumnos = new ArrayList<>();
                while (rs.next()) {
                    alumnos.add(mapear(rs));
                }
                return alumnos;
            }
        } catch (SQLException e) {
            throw new DAOException("Error en buscar Alumnos del ciclo " + ciclo, e);
        }
    }
}
