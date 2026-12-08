package es.daw.veterinariajdbc.exception;

public class MascotaCachorroException extends RuntimeException {
    public MascotaCachorroException(String nombreMascota) {
        super("No se puede borrar a " + nombreMascota + ": es un cachorro en seguimiento");
    }
}
