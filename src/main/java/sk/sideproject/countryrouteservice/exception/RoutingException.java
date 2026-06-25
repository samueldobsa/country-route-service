package sk.sideproject.countryrouteservice.exception;

public abstract class RoutingException extends RuntimeException {

    protected RoutingException(String message) {
        super(message);
    }
}
