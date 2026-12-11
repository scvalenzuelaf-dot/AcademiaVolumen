package cl.duoc.volumen.dao;

import cl.duoc.volumen.model.CursoMusica;
import java.util.List;

/**
 * Operaciones de almacenamiento para los cursos inscritos en Academia Volumen.
 */
public interface CursoDAO {

    List<CursoMusica> obtenerTodos() throws PersistenciaException;

    void insertar(CursoMusica curso) throws PersistenciaException;

    void actualizar(CursoMusica curso) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}