package cl.duoc.volumen.model;

/**
 * Entidad relacionada: Estudiante matriculado en Academia Volumen.
 */
public class Alumno {

    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Alumno(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT del alumno no puede estar vacío.");
        }
        String rutLimpio = rut.trim().toUpperCase();
        if (!rutLimpio.matches("^\\d{7,8}-[0-9K]$")) {
            throw new IllegalArgumentException("El RUT debe tener el formato 12345678-9 o 12345678-K.");
        }
        this.rut = rutLimpio;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo del alumno no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            throw new IllegalArgumentException("El teléfono del alumno no puede estar vacío.");
        }
        String telLimpio = telefono.trim();
        if (!telLimpio.matches("^\\d{9}$")) {
            throw new IllegalArgumentException("El teléfono debe contener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telLimpio;
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}