package cl.duoc.volumen.model;

import java.util.List;

/**
 * Clase base abstracta para los cursos inscritos en Academia Volumen.
 * El identificador (id) vale 0 mientras el curso no ha sido almacenado en la base de datos.
 */
public abstract class CursoMusica implements Certificable {

    public static final List<String> NIVELES_VALIDOS = List.of("Inicial", "Intermedio", "Avanzado");
    public static final List<Integer> DURACIONES_VALIDAS = List.of(30, 45, 60);
    public static final List<String> ESTADOS_VALIDOS = List.of("Inscrito", "En curso", "Evaluado", "Finalizado");

    private int id;
    private String codigo;
    private Alumno alumno;
    private String nivel;
    private int duracionMinutos;
    private String estado;

    protected CursoMusica(String codigo, Alumno alumno, String nivel, int duracionMinutos, String estado) {
        setCodigo(codigo);
        setAlumno(alumno);
        setNivel(nivel);
        setDuracionMinutos(duracionMinutos);
        setEstado(estado);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código de inscripción no puede estar vacío.");
        }
        String codLimpio = codigo.trim().toUpperCase();
        if (!codLimpio.matches("^[A-Z]{2}\\d{4}$")) {
            throw new IllegalArgumentException("El código debe tener 2 letras mayúsculas y 4 dígitos (ej: AC1024).");
        }
        this.codigo = codLimpio;
    }

    public Alumno getAlumno() {
        return alumno;
    }

    public void setAlumno(Alumno alumno) {
        if (alumno == null) {
            throw new IllegalArgumentException("Debe seleccionar un alumno asociado al curso.");
        }
        this.alumno = alumno;
    }

    public String getNivel() {
        return nivel;
    }

    public void setNivel(String nivel) {
        if (nivel == null || !NIVELES_VALIDOS.contains(nivel)) {
            throw new IllegalArgumentException("El nivel debe ser Inicial, Intermedio o Avanzado.");
        }
        this.nivel = nivel;
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    public void setDuracionMinutos(int duracionMinutos) {
        if (!DURACIONES_VALIDAS.contains(duracionMinutos)) {
            throw new IllegalArgumentException("La duración de la clase debe ser 30, 45 o 60 minutos.");
        }
        this.duracionMinutos = duracionMinutos;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !ESTADOS_VALIDOS.contains(estado)) {
            throw new IllegalArgumentException("El estado debe ser Inscrito, En curso, Evaluado o Finalizado.");
        }
        this.estado = estado;
    }

    @Override
    public boolean esAptoMuestra() {
        boolean nivelApto = "Intermedio".equals(nivel) || "Avanzado".equals(nivel);
        return nivelApto && duracionMinutos >= 45;
    }

    /** @return modalidad del curso: "Guitarra Acústica", "Guitarra Eléctrica" o "Bajo Eléctrico". */
    public abstract String getTipo();

    /** @return valor mensual del programa en pesos chilenos. */
    public abstract double calcularMensualidad();
}