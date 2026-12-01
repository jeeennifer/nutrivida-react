package cl.nutrivida.reservas.exception;

public class PlanesNoDisponibleException extends RuntimeException {

    public PlanesNoDisponibleException(String message) {
        super(message);
    }
}