package cl.duoc.volumen.model;

/**
 * Comportamiento común para verificar si el estudiante cumple los requisitos
 * mínimos para participar en la muestra musical semestral de la academia.
 */
public interface Certificable {

    /**
     * @return true si el alumno tiene nivel Intermedio o Avanzado y clases de al menos 45 minutos.
     */
    boolean esAptoMuestra();
}