package sk.sideproject.countryrouteservice.model;

public record ErrorResponse(int status, String error, String message, String path) {
}
