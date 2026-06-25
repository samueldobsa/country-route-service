package sk.sideproject.countryrouteservice.exception;

public class InvalidCountryCodeException extends RoutingException {

    public InvalidCountryCodeException(String message) {
        super(message);
    }
}
