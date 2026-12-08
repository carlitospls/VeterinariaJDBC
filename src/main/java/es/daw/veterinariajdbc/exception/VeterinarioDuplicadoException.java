package es.daw.veterinariajdbc.exception;

public class VeterinarioDuplicadoException extends RuntimeException {
    public VeterinarioDuplicadoException(String nombre) {
        super("Ya existe un veterinario con el nombre: " + nombre);
    }
}
