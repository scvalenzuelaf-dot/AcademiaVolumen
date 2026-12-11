package cl.duoc.volumen.dao;

import cl.duoc.volumen.conexion.ConexionBD;
import cl.duoc.volumen.model.Alumno;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC de AlumnoDAO sobre MySQL.
 */
public class AlumnoDAOImpl implements AlumnoDAO {

    @Override
    public List<Alumno> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT rut, nombre_completo, telefono
                FROM alumno
                ORDER BY nombre_completo
                """;
        List<Alumno> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Alumno(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                ));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de alumnos.", e);
        }
    }

    @Override
    public void insertar(Alumno alumno) throws PersistenciaException {
        String sql = "INSERT INTO alumno (rut, nombre_completo, telefono) VALUES (?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, alumno.getRut());
            ps.setString(2, alumno.getNombreCompleto());
            ps.setString(3, alumno.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe un alumno registrado con el RUT " + alumno.getRut() + ".", e);
            }
            throw new PersistenciaException("No fue posible registrar el alumno.", e);
        }
    }

    @Override
    public void actualizar(Alumno alumno) throws PersistenciaException {
        String sql = "UPDATE alumno SET nombre_completo = ?, telefono = ? WHERE rut = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, alumno.getNombreCompleto());
            ps.setString(2, alumno.getTelefono());
            ps.setString(3, alumno.getRut());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar los datos del alumno.", e);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        String sql = "DELETE FROM alumno WHERE rut = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new PersistenciaException("No se puede eliminar el alumno porque tiene cursos inscritos.", e);
            }
            throw new PersistenciaException("No fue posible eliminar el alumno.", e);
        }
    }
}