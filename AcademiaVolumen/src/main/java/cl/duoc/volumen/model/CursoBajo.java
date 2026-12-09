package cl.duoc.volumen.model;

import java.util.List;

/**
 * Curso de Bajo Eléctrico.
 * Mensualidad: base $48.000, +$10.000 si dura 60 minutos, +$6.000 si es de 5 o 6 cuerdas.
 */
public class CursoBajo extends CursoMusica {

    public static final String TIPO = "Bajo Eléctrico";
    public static final List<String> TECNICAS_VALIDAS = List.of("Dedos", "Púa", "Slap");
    public static final List<Integer> CUERDAS_VALIDAS = List.of(4, 5, 6);

    private static final double MENSUALIDAD_BASE = 48000;
    private static final double ADICIONAL_60_MIN = 10000;
    private static final double ADICIONAL_5_O_6_CUERDAS = 6000;

    private String tecnicaPrincipal;
    private int cantidadCuerdas;

    public CursoBajo(String codigo, Alumno alumno, String nivel, int duracionMinutos, String estado,
                     String tecnicaPrincipal, int cantidadCuerdas) {
        super(codigo, alumno, nivel, duracionMinutos, estado);
        setTecnicaPrincipal(tecnicaPrincipal);
        setCantidadCuerdas(cantidadCuerdas);
    }

    public String getTecnicaPrincipal() {
        return tecnicaPrincipal;
    }

    public void setTecnicaPrincipal(String tecnicaPrincipal) {
        if (tecnicaPrincipal == null || !TECNICAS_VALIDAS.contains(tecnicaPrincipal)) {
            throw new IllegalArgumentException("La técnica principal debe ser Dedos, Púa o Slap.");
        }
        this.tecnicaPrincipal = tecnicaPrincipal;
    }

    public int getCantidadCuerdas() {
        return cantidadCuerdas;
    }

    public void setCantidadCuerdas(int cantidadCuerdas) {
        if (!CUERDAS_VALIDAS.contains(cantidadCuerdas)) {
            throw new IllegalArgumentException("El bajo eléctrico debe ser de 4, 5 o 6 cuerdas.");
        }
        this.cantidadCuerdas = cantidadCuerdas;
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
        if (cantidadCuerdas == 5 || cantidadCuerdas == 6) {
            total += ADICIONAL_5_O_6_CUERDAS;
        }
        return total;
    }
}