package com.country.routing.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CountryGraph {

    private final Map<String, Set<String>> adjacencyList;

    public CountryGraph() {
        this.adjacencyList = new HashMap<>();
    }

    public CountryGraph(Map<String, Set<String>> adjacencyList) {
        this.adjacencyList = new HashMap<>(adjacencyList);
    }

    public void addCountry(String cca3, List<String> borders) {
        adjacencyList.putIfAbsent(cca3, new HashSet<>());
        if (borders != null) {
            for (String border : borders) {
                addBorder(cca3, border);
            }
        }
    }

    public void addBorder(String from, String to) {
        adjacencyList.putIfAbsent(from, new HashSet<>());
        adjacencyList.putIfAbsent(to, new HashSet<>());
        adjacencyList.get(from).add(to);
        adjacencyList.get(to).add(from);
    }

    public Set<String> getNeighbors(String cca3) {
        return adjacencyList.getOrDefault(cca3, Collections.emptySet());
    }

    public boolean hasCountry(String cca3) {
        return adjacencyList.containsKey(cca3);
    }

    public Set<String> getAllCountries() {
        return Collections.unmodifiableSet(adjacencyList.keySet());
    }

    public int size() {
        return adjacencyList.size();
    }
}
