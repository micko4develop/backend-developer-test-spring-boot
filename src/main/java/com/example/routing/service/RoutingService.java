package com.example.routing.service;

import com.example.routing.model.Country;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.*;

@Service
public class RoutingService {
    private final Map<String, Country> countries = new HashMap<>();

    @PostConstruct
    public void init() throws IOException {
        String url = "https://raw.githubusercontent.com/mledoze/countries/master/countries.json";
        ObjectMapper mapper = new ObjectMapper();

        try (InputStream inputStream = new URL(url).openStream()) {
            List<Country> countryList = mapper.readValue(inputStream, new TypeReference<>() {
            });
            for (Country country : countryList) {
                if (country.getCca3() != null) {
                    countries.put(country.getCca3(), country);
                }
            }
        }
    }

    public List<String> calculateRoute(String origin, String destination) {
        origin = origin.toUpperCase(Locale.ROOT);
        destination = destination.toUpperCase(Locale.ROOT);

        if (!countries.containsKey(origin) || !countries.containsKey(destination)) {
            throw new IllegalArgumentException("Unknown country code");
        }
        if (origin.equals(destination)) {
            return List.of(origin);
        }

        Queue<String> queue = new ArrayDeque<>();
        Map<String, String> previous = new HashMap<>();
        Set<String> visited = new HashSet<>();

        queue.add(origin);
        visited.add(origin);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            Country country = countries.get(current);
            if (country == null || country.getBorders() == null) {
                continue;
            }

            for (String neighbor : country.getBorders()) {
                if (!countries.containsKey(neighbor)) {
                    continue;
                }
                if (visited.contains(neighbor)) {
                    continue;
                }
                visited.add(neighbor);
                previous.put(neighbor, current);
                if (neighbor.equals(destination)) {
                    return buildPath(previous, origin, destination);
                }
                queue.add(neighbor);
            }
        }

        return Collections.emptyList();
    }

    private List<String> buildPath(Map<String, String> previous, String origin, String destination) {
        LinkedList<String> path = new LinkedList<>();
        String current = destination;
        while (current != null) {
            path.addFirst(current);
            current = previous.get(current);
        }
        if (!path.isEmpty() && path.getFirst().equals(origin)) {
            return path;
        }
        return Collections.emptyList();
    }
}
