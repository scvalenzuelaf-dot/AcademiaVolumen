package cl.duoc.volumen.dao;

import cl.duoc.volumen.conexion.ConexionBD;
import cl.duoc.volumen.model.Alumno;
import cl.duoc.volumen.model.CursoAcustica;
import cl.duoc.volumen.model.CursoBajo;
import cl.duoc.volumen.model.CursoElectrica;
import cl.duoc.volumen.model.CursoMusica;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación concreta del patrón DAO para CursoMusica sobre MySQL (Tabla Única).
 */
public class CursoDAOImpl implements CursoDAO {

    private static final int TIPO_ACUSTICA = 1;
    private static final int TIPO_ELECTRICA = 2;
    private static final int TIPO_BAJO = 3;

    @Override
    public List<CursoMusica> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT c.id, c.id_tipo, c.codigo, c.nivel, c.duracion_minutos, c.estado,
                       c.estilo_musical, c.cuerdas_acustica,
                       c.genero_enfoque, c.modalidad_clase,
                       c.tecnica_principal, c.cuerdas_bajo,
                       a.rut, a.nombre_completo, a.telefono
                FROM curso_musica c
                INNER JOIN alumno a ON c.rut_alumno = a.rut
                ORDER BY c.id
                """;
        List<CursoMusica> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int idTipo = rs.getInt("id_tipo");
                String codigo = rs.getString("codigo");
                String nivel = rs.getString("nivel");
                int duracion = rs.getInt("duracion_minutos");
                String estado = rs.getString("estado");

                Alumno alumno = new Alumno(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                );

                CursoMusica curso;
                if (idTipo == TIPO_ACUSTICA) {
                    curso = new CursoAcustica(
                            codigo,
                            alumno,
                            nivel,
                            duracion,
                            estado,
                            rs.getString("estilo_musical"),
                            rs.getInt("cuerdas_acustica")
                    );
                } else if (idTipo == TIPO_ELECTRICA) {
                    curso = new CursoElectrica(
                            codigo,
                            alumno,
                            nivel,
                            duracion,
                            estado,
                            rs.getString("genero_enfoque"),
                            rs.getString("modalidad_clase")
                    );
                } else {
                    curso = new CursoBajo(
                            codigo,
                            alumno,
                            nivel,
                            duracion,
                            estado,
                            rs.getString("tecnica_principal"),
                            rs.getInt("cuerdas_bajo")
                    );
                }
                curso.setId(id);
                lista.add(curso);
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de cursos.", e);
        }
    }

    @Override
    public void insertar(CursoMusica curso) throws PersistenciaException {
        String sql = """
                INSERT INTO curso_musica (
                    id_tipo, codigo, rut_alumno, nivel, duracion_minutos, estado,
                    estilo_musical, cuerdas_acustica,
                    genero_enfoque, modalidad_clase,
                    tecnica_principal, cuerdas_bajo
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            cargarParametrosComunesYEspecificos(ps, curso);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    curso.setId(keys.getInt(1));
                } else {
                    throw new SQLException("No se obtuvo el ID generado del curso.");
                }
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe un curso registrado con el código " + curso.getCodigo() + ".", e);
            }
            throw new PersistenciaException("No fue posible registrar el curso.", e);
        }
    }

    @Override
    public void actualizar(CursoMusica curso) throws PersistenciaException {
        String sql = """
                UPDATE curso_musica
                SET id_tipo = ?, codigo = ?, rut_alumno = ?, nivel = ?, duracion_minutos = ?, estado = ?,
                    estilo_musical = ?, cuerdas_acustica = ?,
                    genero_enfoque = ?, modalidad_clase = ?,
                    tecnica_principal = ?, cuerdas_bajo = ?
                WHERE id = ?
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            cargarParametrosComunesYEspecificos(ps, curso);
            ps.setInt(13, curso.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe otro curso con el código " + curso.getCodigo() + ".", e);
            }
            throw new PersistenciaException("No fue posible actualizar los datos del curso.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM curso_musica WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el curso.", e);
        }
    }

    private void cargarParametrosComunesYEspecificos(PreparedStatement ps, CursoMusica curso) throws SQLException {
        ps.setString(2, curso.getCodigo());
        ps.setString(3, curso.getAlumno().getRut());
        ps.setString(4, curso.getNivel());
        ps.setInt(5, curso.getDuracionMinutos());
        ps.setString(6, curso.getEstado());

        if (curso instanceof CursoAcustica acustica) {
            ps.setInt(1, TIPO_ACUSTICA);
            ps.setString(7, acustica.getEstiloMusical());
            ps.setInt(8, acustica.getTipoGuitarraCuerdas());
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.VARCHAR);
            ps.setNull(11, Types.VARCHAR);
            ps.setNull(12, Types.INTEGER);
        } else if (curso instanceof CursoElectrica electrica) {
            ps.setInt(1, TIPO_ELECTRICA);
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.INTEGER);
            ps.setString(9, electrica.getGeneroEnfoque());
            ps.setString(10, electrica.getModalidadClase());
            ps.setNull(11, Types.VARCHAR);
            ps.setNull(12, Types.INTEGER);
        } else if (curso instanceof CursoBajo bajo) {
            ps.setInt(1, TIPO_BAJO);
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.INTEGER);
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.VARCHAR);
            ps.setString(11, bajo.getTecnicaPrincipal());
            ps.setInt(12, bajo.getCantidadCuerdas());
        }
    }
}