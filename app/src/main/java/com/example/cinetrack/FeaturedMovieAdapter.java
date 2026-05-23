package com.example.cinetrack;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class FeaturedMovieAdapter extends RecyclerView.Adapter<FeaturedMovieAdapter.FeaturedViewHolder> {
    public interface Listener {
        void onMovieClick(Movie movie);
    }

    private final List<Movie> movies;
    private final Listener listener;

    public FeaturedMovieAdapter(List<Movie> movies, Listener listener) {
        this.movies = movies;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FeaturedViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_featured_movie, parent, false);
        return new FeaturedViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FeaturedViewHolder holder, int position) {
        Movie movie = movies.get(position);
        holder.title.setText(movie.title);
        holder.rating.setText("TMDB " + movie.tmdbRating);
        if (!movie.posterUrl().isEmpty()) {
            Glide.with(holder.poster).load(movie.posterUrl()).into(holder.poster);
        }
        holder.itemView.setOnClickListener(v -> listener.onMovieClick(movie));
    }

    @Override
    public int getItemCount() {
        return movies.size();
    }

    static class FeaturedViewHolder extends RecyclerView.ViewHolder {
        ImageView poster;
        TextView title;
        TextView rating;

        FeaturedViewHolder(@NonNull View itemView) {
            super(itemView);
            poster = itemView.findViewById(R.id.featuredPoster);
            title = itemView.findViewById(R.id.featuredTitle);
            rating = itemView.findViewById(R.id.featuredRating);
        }
    }
}