package es.daw.veterinariajdbc.exception;

/** Se pide una mascota o un veterinario que no existe. */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
