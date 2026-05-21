package com.example.routing.controller;

import com.example.routing.model.RouteResponse;
import com.example.routing.service.RoutingService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/routing")
public class RoutingController {

    private final RoutingService routingService;

    public RoutingController(RoutingService routingService) {
        this.routingService = routingService;
    }

    @GetMapping("/{origin}/{destination}")
    public RouteResponse getRoute(@PathVariable("origin") String origin, @PathVariable("destination") String destination) {
        try {
            List<String> route = routingService.calculateRoute(origin, destination);
            if (route.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No land route available");
            }
            return new RouteResponse(route);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }
}
