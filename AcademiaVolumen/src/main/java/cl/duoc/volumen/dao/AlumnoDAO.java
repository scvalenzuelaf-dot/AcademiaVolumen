package cl.duoc.volumen.dao;

import cl.duoc.volumen.model.Alumno;
import java.util.List;

/**
 * Operaciones de almacenamiento para los estudiantes de Academia Volumen.
 */
public interface AlumnoDAO {

    List<Alumno> obtenerTodos() throws PersistenciaException;

    void insertar(Alumno alumno) throws PersistenciaException;

    void actualizar(Alumno alumno) throws PersistenciaException;

    void eliminar(String rut) throws PersistenciaException;
}