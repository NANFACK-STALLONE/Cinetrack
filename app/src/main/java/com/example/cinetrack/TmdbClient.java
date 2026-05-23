package com.example.cinetrack;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class TmdbClient {
    public List<Movie> searchMovies(String apiKey, String query, boolean actionOnly) throws Exception {
        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8.name());
        String address = "https://api.themoviedb.org/3/search/movie?api_key=" + apiKey
                + "&query=" + encodedQuery
                + "&language=fr-FR";
        JSONObject response = getJson(address);
        List<Movie> movies = parseMovies(response);
        if (actionOnly) {
            return keepActionMovies(movies);
        }
        return movies;
    }

    public List<Movie> discoverMovies(String apiKey, int genreId) throws Exception {
        String address = "https://api.themoviedb.org/3/discover/movie?api_key=" + apiKey
                + "&language=fr-FR"
                + "&sort_by=popularity.desc"
                + "&include_adult=false";
        if (genreId > 0) {
            address += "&with_genres=" + genreId;
        }
        return parseMovies(getJson(address));
    }

    public String findTrailerKey(String apiKey, int movieId) throws Exception {
        String frenchUrl = "https://api.themoviedb.org/3/movie/" + movieId
                + "/videos?api_key=" + apiKey
                + "&language=fr-FR";
        String key = extractTrailerKey(getJson(frenchUrl));
        if (!key.isEmpty()) {
            return key;
        }

        String englishUrl = "https://api.themoviedb.org/3/movie/" + movieId
                + "/videos?api_key=" + apiKey
                + "&language=en-US";
        return extractTrailerKey(getJson(englishUrl));
    }

    private List<Movie> parseMovies(JSONObject response) throws Exception {
        JSONArray results = response.getJSONArray("results");
        List<Movie> movies = new ArrayList<>();
        for (int i = 0; i < results.length(); i++) {
            movies.add(Movie.fromTmdb(results.getJSONObject(i)));
        }
        return movies;
    }

    private List<Movie> keepActionMovies(List<Movie> movies) {
        // TMDB search/movie ne filtre pas directement par genre. On garde le parametre pour le TP,
        // mais le vrai filtrage par genre se fait avec discoverMovies sur l'accueil.
        return movies;
    }

    private String extractTrailerKey(JSONObject response) throws Exception {
        JSONArray results = response.getJSONArray("results");
        String fallback = "";
        for (int i = 0; i < results.length(); i++) {
            JSONObject video = results.getJSONObject(i);
            String site = video.optString("site", "");
            String type = video.optString("type", "");
            String key = video.optString("key", "");
            if (!"YouTube".equalsIgnoreCase(site) || key.isEmpty()) {
                continue;
            }
            if (fallback.isEmpty()) {
                fallback = key;
            }
            if ("Trailer".equalsIgnoreCase(type)) {
                return key;
            }
        }
        return fallback;
    }

    private JSONObject getJson(String address) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setConnectTimeout(8000);
        connection.setReadTimeout(8000);
        connection.setRequestMethod("GET");

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
            StringBuilder builder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
            return new JSONObject(builder.toString());
        } finally {
            connection.disconnect();
        }
    }
}