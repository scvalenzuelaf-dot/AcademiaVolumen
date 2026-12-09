package cl.duoc.volumen.model;

import java.util.List;

/**
 * Curso de Guitarra Acústica.
 * Mensualidad: base $45.000, +$10.000 si dura 60 minutos, +$5.000 si es de 12 cuerdas.
 */
public class CursoAcustica extends CursoMusica {

    public static final String TIPO = "Guitarra Acústica";
    public static final List<String> ESTILOS_VALIDOS = List.of("Clásico", "Fingerstyle", "Folclore");
    public static final List<Integer> CUERDAS_VALIDAS = List.of(6, 12);

    private static final double MENSUALIDAD_BASE = 45000;
    private static final double ADICIONAL_60_MIN = 10000;
    private static final double ADICIONAL_12_CUERDAS = 5000;

    private String estiloMusical;
    private int tipoGuitarraCuerdas;

    public CursoAcustica(String codigo, Alumno alumno, String nivel, int duracionMinutos, String estado,
                         String estiloMusical, int tipoGuitarraCuerdas) {
        super(codigo, alumno, nivel, duracionMinutos, estado);
        setEstiloMusical(estiloMusical);
        setTipoGuitarraCuerdas(tipoGuitarraCuerdas);
    }

    public String getEstiloMusical() {
        return estiloMusical;
    }

    public void setEstiloMusical(String estiloMusical) {
        if (estiloMusical == null || !ESTILOS_VALIDOS.contains(estiloMusical)) {
            throw new IllegalArgumentException("El estilo musical debe ser Clásico, Fingerstyle o Folclore.");
        }
        this.estiloMusical = estiloMusical;
    }

    public int getTipoGuitarraCuerdas() {
        return tipoGuitarraCuerdas;
    }

    public void setTipoGuitarraCuerdas(int tipoGuitarraCuerdas) {
        if (!CUERDAS_VALIDAS.contains(tipoGuitarraCuerdas)) {
            throw new IllegalArgumentException("La guitarra acústica debe ser de 6 o 12 cuerdas.");
        }
        this.tipoGuitarraCuerdas = tipoGuitarraCuerdas;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularMensualidad() {
        double total = MENSUALIDAD_BASE;
        if (getDuracionMinutos() == 60) {
            total += ADICIONAL_60_MIN;
        }
        if (tipoGuitarraCuerdas == 12) {
            total += ADICIONAL_12_CUERDAS;
        }
        return total;
    }
}