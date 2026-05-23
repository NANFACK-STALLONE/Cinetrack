package com.example.cinetrack;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class MovieStore {
    private static final String FILE_NAME = "collection.json";

    public List<Movie> load(Context context) {
        List<Movie> movies = new ArrayList<>();
        try (FileInputStream stream = context.openFileInput(FILE_NAME)) {
            byte[] data = new byte[stream.available()];
            int ignored = stream.read(data);
            JSONArray array = new JSONArray(new String(data, StandardCharsets.UTF_8));
            for (int i = 0; i < array.length(); i++) {
                movies.add(Movie.fromJson(array.getJSONObject(i)));
            }
        } catch (Exception ignored) {
            return movies;
        }
        return movies;
    }

    public void save(Context context, List<Movie> movies) {
        JSONArray array = new JSONArray();
        for (Movie movie : movies) {
            try {
                array.put(movie.toJson());
            } catch (JSONException ignored) {
                // One invalid item should not prevent saving the rest of the collection.
            }
        }
        try (FileOutputStream stream = context.openFileOutput(FILE_NAME, Context.MODE_PRIVATE)) {
            stream.write(array.toString(2).getBytes(StandardCharsets.UTF_8));
        } catch (Exception ignored) {
        }
    }

    public void upsert(Context context, Movie movie) {
        List<Movie> movies = load(context);
        boolean updated = false;
        for (int i = 0; i < movies.size(); i++) {
            if (movies.get(i).tmdbId == movie.tmdbId) {
                movies.set(i, movie);
                updated = true;
                break;
            }
        }
        if (!updated) {
            movies.add(movie);
        }
        save(context, movies);
    }
}
