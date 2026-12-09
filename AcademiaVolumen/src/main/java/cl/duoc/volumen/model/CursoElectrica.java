package cl.duoc.volumen.model;

import java.util.List;

/**
 * Curso de Guitarra Eléctrica.
 * Mensualidad: $55.000 Individual o $40.000 Grupal, +$10.000 si dura 60 minutos.
 */
public class CursoElectrica extends CursoMusica {

    public static final String TIPO = "Guitarra Eléctrica";
    public static final List<String> GENEROS_VALIDOS = List.of("Rock", "Blues", "Jazz", "Metal");
    public static final List<String> MODALIDADES_VALIDAS = List.of("Individual", "Grupal");

    private static final double BASE_INDIVIDUAL = 55000;
    private static final double BASE_GRUPAL = 40000;
    private static final double ADICIONAL_60_MIN = 10000;

    private String generoEnfoque;
    private String modalidadClase;

    public CursoElectrica(String codigo, Alumno alumno, String nivel, int duracionMinutos, String estado,
                          String generoEnfoque, String modalidadClase) {
        super(codigo, alumno, nivel, duracionMinutos, estado);
        setGeneroEnfoque(generoEnfoque);
        setModalidadClase(modalidadClase);
    }

    public String getGeneroEnfoque() {
        return generoEnfoque;
    }

    public void setGeneroEnfoque(String generoEnfoque) {
        if (generoEnfoque == null || !GENEROS_VALIDOS.contains(generoEnfoque)) {
            throw new IllegalArgumentException("El género de enfoque debe ser Rock, Blues, Jazz o Metal.");
        }
        this.generoEnfoque = generoEnfoque;
    }

    public String getModalidadClase() {
        return modalidadClase;
    }

    public void setModalidadClase(String modalidadClase) {
        if (modalidadClase == null || !MODALIDADES_VALIDAS.contains(modalidadClase)) {
            throw new IllegalArgumentException("La modalidad de clase debe ser Individual o Grupal.");
        }
        this.modalidadClase = modalidadClase;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularMensualidad() {
        double total = "Individual".equals(modalidadClase) ? BASE_INDIVIDUAL : BASE_GRUPAL;
        if (getDuracionMinutos() == 60) {
            total += ADICIONAL_60_MIN;
        }
        return total;
    }
}