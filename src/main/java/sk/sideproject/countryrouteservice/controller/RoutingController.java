package sk.sideproject.countryrouteservice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sk.sideproject.countryrouteservice.model.RouteResponse;
import sk.sideproject.countryrouteservice.service.RoutingService;

@RestController
@RequestMapping("/routing")
public class RoutingController {

    private final RoutingService routingService;

    public RoutingController(RoutingService routingService) {
        this.routingService = routingService;
    }

    @GetMapping("/{origin}/{destination}")
    public RouteResponse getRoute(
            @PathVariable String origin,
            @PathVariable String destination
    ) {
        return new RouteResponse(routingService.findRoute(origin, destination));
    }
}
