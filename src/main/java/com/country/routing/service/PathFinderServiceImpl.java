package com.country.routing.service;

import com.country.routing.exception.CountryNotFoundException;
import com.country.routing.exception.NoRouteFoundException;
import com.country.routing.model.CountryGraph;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

@Component
public class PathFinderServiceImpl implements PathFinder {

    private final CountryGraph graph;

    public PathFinderServiceImpl(CountryGraph graph) {
        this.graph = graph;
    }

    @Override
    public List<String> findPath(String origin, String destination) {
        if (!graph.hasCountry(origin)) {
            throw new CountryNotFoundException("Country not found: " + origin);
        }
        if (!graph.hasCountry(destination)) {
            throw new CountryNotFoundException("Country not found: " + destination);
        }

        Queue<String> queue = new LinkedList<>();
        Set<String> visited = new HashSet<>();
        Map<String, String> parent = new HashMap<>();

        queue.add(origin);
        visited.add(origin);

        while (!queue.isEmpty()) {
            String current = queue.poll();

            if (current.equals(destination)) {
                return reconstructPath(parent, origin, destination);
            }

            for (String neighbor : graph.getNeighbors(current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    parent.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }

        throw new NoRouteFoundException(origin, destination);
    }

    private List<String> reconstructPath(Map<String, String> parent, String origin, String destination) {
        List<String> path = new ArrayList<>();
        String current = destination;

        while (current != null) {
            path.add(current);
            current = parent.get(current);
        }

        Collections.reverse(path);
        return path;
    }
}
