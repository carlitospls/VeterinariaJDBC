package es.daw.veterinariajdbc.exception;

public class VeterinarioConMascotaException extends RuntimeException {
    public VeterinarioConMascotaException(String veterinario){
        super("No se puede borrar a "+ veterinario);
    }
}
