package cr.ac.clinica.service;

public class CitaNoEncontradaException extends IllegalArgumentException {
    public CitaNoEncontradaException(String mensaje) { super(mensaje); }
}
