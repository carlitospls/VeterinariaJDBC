package es.daw.veterinariajdbc.exception;

public class VeterinarioConMascotaException extends RuntimeException {
    public VeterinarioConMascotaException(String nombre, int numMascotas){
        super("No se puede borrar a "+ nombre +", atiende a " + (numMascotas == 1 ? "1 mascota" : numMascotas + " mascotas"));
    }
}
