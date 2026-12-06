package es.daw.veterinariajdbc.exception;

public class MascotaDemasiadoJovenException extends RuntimeException {
    public MascotaDemasiadoJovenException(String nombre) {
        super(nombre + " tiene menos de 2 meses y aun no se puede vacunar");
    }
}
