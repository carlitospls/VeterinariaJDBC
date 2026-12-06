package es.daw.veterinariajdbc.exception;

/** Regla de negocio: no puede haber dos mascotas con el mismo chip. */
public class ChipDuplicadoException extends RuntimeException {

    public ChipDuplicadoException(String chip) {
        super("Ya existe una mascota con el chip " + chip);
    }
}