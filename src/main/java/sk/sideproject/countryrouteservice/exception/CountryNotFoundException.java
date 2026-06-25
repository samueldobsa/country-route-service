package sk.sideproject.countryrouteservice.exception;

public class CountryNotFoundException extends RoutingException {

    public CountryNotFoundException(String countryCode) {
        super("Country not found: " + countryCode);
    }
}
