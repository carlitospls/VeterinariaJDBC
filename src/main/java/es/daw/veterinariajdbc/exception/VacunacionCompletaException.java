package es.daw.veterinariajdbc.exception;

public class VacunacionCompletaException extends RuntimeException {
  public VacunacionCompletaException(String nombre) {
    super(nombre + " ya tiene las 5 vacunas");
  }
}
