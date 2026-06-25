package sk.sideproject.countryrouteservice.exception;

public class RouteNotFoundException extends RoutingException {

    public RouteNotFoundException(String origin, String destination) {
        super("No land route found from " + origin + " to " + destination);
    }
}
