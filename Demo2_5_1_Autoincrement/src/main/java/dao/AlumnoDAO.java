package dao;

import modelo.Alumno;

public interface AlumnoDAO {
    Alumno insertar(Alumno alumno) throws DAOException;
    Alumno buscar(int id) throws DAOException;
}
