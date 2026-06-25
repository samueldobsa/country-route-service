package sk.sideproject.countryrouteservice.service;

import org.springframework.stereotype.Service;
import sk.sideproject.countryrouteservice.data.CountryGraphProvider;
import sk.sideproject.countryrouteservice.exception.CountryNotFoundException;
import sk.sideproject.countryrouteservice.exception.InvalidCountryCodeException;
import sk.sideproject.countryrouteservice.exception.RouteNotFoundException;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class RoutingService {

    private static final Pattern COUNTRY_CODE_PATTERN = Pattern.compile("[A-Z]{3}");

    private final Map<String, List<String>> graph;

    public RoutingService(CountryGraphProvider countryGraphProvider) {
        this.graph = countryGraphProvider.graph();
    }

    public List<String> findRoute(String origin, String destination) {
        String normalizedOrigin = validateAndNormalize(origin, "Origin");
        String normalizedDestination = validateAndNormalize(destination, "Destination");

        requireKnownCountry(normalizedOrigin);
        requireKnownCountry(normalizedDestination);

        if (normalizedOrigin.equals(normalizedDestination)) {
            return List.of(normalizedOrigin);
        }

        Deque<String> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        Map<String, String> predecessors = new HashMap<>();

        queue.add(normalizedOrigin);
        visited.add(normalizedOrigin);

        while (!queue.isEmpty()) {
            String currentCountry = queue.remove();
            for (String neighboringCountry : graph.get(currentCountry)) {
                if (!visited.add(neighboringCountry)) {
                    continue;
                }

                predecessors.put(neighboringCountry, currentCountry);
                if (neighboringCountry.equals(normalizedDestination)) {
                    return reconstructRoute(normalizedOrigin, normalizedDestination, predecessors);
                }
                queue.add(neighboringCountry);
            }
        }

        throw new RouteNotFoundException(normalizedOrigin, normalizedDestination);
    }

    private String validateAndNormalize(String countryCode, String parameterName) {
        if (countryCode == null || countryCode.isBlank()) {
            throw new InvalidCountryCodeException(parameterName + " country code must not be blank");
        }

        String normalizedCode = countryCode.trim().toUpperCase(Locale.ROOT);
        if (!COUNTRY_CODE_PATTERN.matcher(normalizedCode).matches()) {
            throw new InvalidCountryCodeException(parameterName + " country code must contain exactly three letters");
        }
        return normalizedCode;
    }

    private void requireKnownCountry(String countryCode) {
        if (!graph.containsKey(countryCode)) {
            throw new CountryNotFoundException(countryCode);
        }
    }

    private List<String> reconstructRoute(
            String origin,
            String destination,
            Map<String, String> predecessors
    ) {
        List<String> route = new ArrayList<>();
        String currentCountry = destination;

        while (currentCountry != null) {
            route.add(currentCountry);
            if (currentCountry.equals(origin)) {
                break;
            }
            currentCountry = predecessors.get(currentCountry);
        }

        Collections.reverse(route);
        return List.copyOf(route);
    }
}
