package es.daw.veterinariajdbc.exception;

public class VeterinarioCompletoException extends RuntimeException {

    public VeterinarioCompletoException(String nombre) {
        super(nombre + " ya atiende 5 mascotas");
    }
}
