package dao;

// T: tipo de la entidad
// ID: tipo de la primary key de la entidad
public interface DAO<T, ID> {
    void insertar(T entidad) throws DAOException;

    boolean actualizar(T entidad) throws DAOException;

    boolean eliminar(ID id) throws DAOException;

    T buscar(ID id) throws DAOException;
}
