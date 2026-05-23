package com.example.cinetrack;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.Serializable;

public class Movie implements Serializable {
    public int tmdbId;
    public String title;
    public String overview;
    public String posterPath;
    public String releaseDate;
    public double tmdbRating;
    public String personalStatus = "A voir";
    public float personalRating = 0f;
    public String review = "";
    public String watchDate = "";

    public static Movie fromTmdb(JSONObject object) throws JSONException {
        Movie movie = new Movie();
        movie.tmdbId = object.optInt("id");
        movie.title = object.optString("title", "Sans titre");
        movie.overview = object.optString("overview", "");
        movie.posterPath = object.optString("poster_path", "");
        movie.releaseDate = object.optString("release_date", "");
        movie.tmdbRating = object.optDouble("vote_average", 0);
        return movie;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject object = new JSONObject();
        object.put("tmdbId", tmdbId);
        object.put("title", title);
        object.put("overview", overview);
        object.put("posterPath", posterPath);
        object.put("releaseDate", releaseDate);
        object.put("tmdbRating", tmdbRating);
        object.put("personalStatus", personalStatus);
        object.put("personalRating", personalRating);
        object.put("review", review);
        object.put("watchDate", watchDate);
        return object;
    }

    public static Movie fromJson(JSONObject object) {
        Movie movie = new Movie();
        movie.tmdbId = object.optInt("tmdbId");
        movie.title = object.optString("title", "Sans titre");
        movie.overview = object.optString("overview", "");
        movie.posterPath = object.optString("posterPath", "");
        movie.releaseDate = object.optString("releaseDate", "");
        movie.tmdbRating = object.optDouble("tmdbRating", 0);
        movie.personalStatus = object.optString("personalStatus", "A voir");
        movie.personalRating = (float) object.optDouble("personalRating", 0);
        movie.review = object.optString("review", "");
        movie.watchDate = object.optString("watchDate", "");
        return movie;
    }

    public String posterUrl() {
        if (posterPath == null || posterPath.isEmpty() || "null".equals(posterPath)) {
            return "";
        }
        return "https://image.tmdb.org/t/p/w500" + posterPath;
    }
}
