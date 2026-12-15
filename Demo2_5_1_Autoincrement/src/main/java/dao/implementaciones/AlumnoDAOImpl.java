package dao.implementaciones;

import conexion.ConexionBD;
import dao.AlumnoDAO;
import dao.DAOException;
import modelo.Alumno;

import java.sql.*;

public class AlumnoDAOImpl implements AlumnoDAO {
    // Definir strings para insertar y buscar por id
    private static final String SQL_INSERTAR = """
                INSERT INTO alumnos (nombre, email, ciclo) VALUES (?, ?, ?);
            """;
    private static final String SQL_BUSCAR = """
                SELECT * FROM alumnos WHERE id_alumno = ?;
            """;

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
        return null;
    }
}
