package com.pacman.engine.handlers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.pacman.engine.model.MazeMap;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class APIHandler {
    private final String baseuri = "https://maze-generator-g24a.onrender.com/api/";
    private final HttpClient client = HttpClient.newHttpClient();

    public APIHandler() {}


    public MazeMap createNewMaze(int width, int height, long seed) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseuri + "generateMaze?seed=" + seed + "&width=" + width + "&height=" + height))
                .GET()
                .build();

        return fetchAndParse(request);
    }


    public MazeMap getMaze(int width, int height, long seed) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseuri + "getMaze?seed=" + seed + "&width=" + width + "&height=" + height))
                .GET()
                .build();

        return fetchAndParse(request);
    }


    private MazeMap fetchAndParse(HttpRequest request) {
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                String body = response.body();
                if (body == null || body.equals("{}") || body.isEmpty()) {
                    return null;
                }
                return new MazeMap(body);
            } else {
                System.err.println("API Error: HTTP " + response.statusCode());
            }
        } catch (JsonProcessingException e) {
            System.err.println("JSON Parsing Error: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Request failed: " + e.getMessage());
        }
        return null;
    }
}