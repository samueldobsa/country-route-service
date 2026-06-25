package sk.sideproject.countryrouteservice.service;

import org.junit.jupiter.api.Test;
import sk.sideproject.countryrouteservice.data.CountryGraphProvider;
import sk.sideproject.countryrouteservice.exception.CountryNotFoundException;
import sk.sideproject.countryrouteservice.exception.InvalidCountryCodeException;
import sk.sideproject.countryrouteservice.exception.RouteNotFoundException;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RoutingServiceTest {

    @Test
    void findsRouteBetweenDirectNeighbors() {
        RoutingService service = routingService(Map.of(
                "AAA", List.of("BBB"),
                "BBB", List.of("AAA")
        ));

        assertThat(service.findRoute("AAA", "BBB")).containsExactly("AAA", "BBB");
    }

    @Test
    void findsRouteAcrossMultipleCountries() {
        RoutingService service = routingService(Map.of(
                "AAA", List.of("BBB"),
                "BBB", List.of("AAA", "CCC"),
                "CCC", List.of("BBB", "DDD"),
                "DDD", List.of("CCC")
        ));

        assertThat(service.findRoute("AAA", "DDD")).containsExactly("AAA", "BBB", "CCC", "DDD");
    }

    @Test
    void selectsShortestRoute() {
        RoutingService service = routingService(Map.of(
                "AAA", List.of("BBB", "CCC"),
                "BBB", List.of("AAA", "DDD"),
                "CCC", List.of("AAA", "EEE"),
                "DDD", List.of("BBB", "EEE"),
                "EEE", List.of("CCC", "DDD")
        ));

        assertThat(service.findRoute("AAA", "EEE")).containsExactly("AAA", "CCC", "EEE");
    }

    @Test
    void deterministicallySelectsAlphabeticallyFirstEqualRoute() {
        RoutingService service = routingService(Map.of(
                "AAA", List.of("BBB", "CCC"),
                "BBB", List.of("AAA", "DDD"),
                "CCC", List.of("AAA", "DDD"),
                "DDD", List.of("BBB", "CCC")
        ));

        assertThat(service.findRoute("AAA", "DDD")).containsExactly("AAA", "BBB", "DDD");
    }

    @Test
    void returnsOnlyCountryWhenOriginEqualsDestination() {
        RoutingService service = routingService(Map.of("AAA", List.of()));

        assertThat(service.findRoute("aaa", "AAA")).containsExactly("AAA");
    }

    @Test
    void rejectsUnknownOrigin() {
        RoutingService service = routingService(Map.of("AAA", List.of()));

        assertThatThrownBy(() -> service.findRoute("ZZZ", "AAA"))
                .isInstanceOf(CountryNotFoundException.class)
                .hasMessage("Country not found: ZZZ");
    }

    @Test
    void rejectsUnknownDestination() {
        RoutingService service = routingService(Map.of("AAA", List.of()));

        assertThatThrownBy(() -> service.findRoute("AAA", "ZZZ"))
                .isInstanceOf(CountryNotFoundException.class)
                .hasMessage("Country not found: ZZZ");
    }

    @Test
    void rejectsDisconnectedCountries() {
        RoutingService service = routingService(Map.of(
                "AAA", List.of(),
                "BBB", List.of()
        ));

        assertThatThrownBy(() -> service.findRoute("AAA", "BBB"))
                .isInstanceOf(RouteNotFoundException.class)
                .hasMessage("No land route found from AAA to BBB");
    }

    @Test
    void rejectsBlankAndMalformedCodes() {
        RoutingService service = routingService(Map.of("AAA", List.of()));

        assertThatThrownBy(() -> service.findRoute(null, "AAA"))
                .isInstanceOf(InvalidCountryCodeException.class);
        assertThatThrownBy(() -> service.findRoute("  ", "AAA"))
                .isInstanceOf(InvalidCountryCodeException.class);
        assertThatThrownBy(() -> service.findRoute("AA1", "AAA"))
                .isInstanceOf(InvalidCountryCodeException.class);
    }

    private RoutingService routingService(Map<String, List<String>> graph) {
        CountryGraphProvider countryGraphProvider = mock(CountryGraphProvider.class);
        when(countryGraphProvider.graph()).thenReturn(graph);
        return new RoutingService(countryGraphProvider);
    }
}
