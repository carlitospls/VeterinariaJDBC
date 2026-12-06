package es.daw.veterinariajdbc.exception;

public class SinVacunasException extends RuntimeException {
    public SinVacunasException(String nombre) {
        super(nombre + " no tiene vacunas que anular");
    }
}
