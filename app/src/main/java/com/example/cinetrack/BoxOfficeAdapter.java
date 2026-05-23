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

public class BoxOfficeAdapter extends RecyclerView.Adapter<BoxOfficeAdapter.BoxOfficeViewHolder> {
    public interface Listener {
        void onMovieClick(Movie movie);
        void onMovieLongClick(Movie movie, View anchor);
    }

    private final List<Movie> movies;
    private final Listener listener;

    public BoxOfficeAdapter(List<Movie> movies, Listener listener) {
        this.movies = movies;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BoxOfficeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_box_office_movie, parent, false);
        return new BoxOfficeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BoxOfficeViewHolder holder, int position) {
        Movie movie = movies.get(position);
        holder.title.setText(movie.title);
        holder.date.setText(movie.releaseDate.isEmpty() ? "Date inconnue" : movie.releaseDate);
        holder.rating.setText("TMDB " + movie.tmdbRating);
        if (!movie.posterUrl().isEmpty()) {
            Glide.with(holder.poster).load(movie.posterUrl()).into(holder.poster);
        }
        holder.itemView.setOnClickListener(v -> listener.onMovieClick(movie));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onMovieLongClick(movie, v);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return movies.size();
    }

    static class BoxOfficeViewHolder extends RecyclerView.ViewHolder {
        ImageView poster;
        TextView title;
        TextView date;
        TextView rating;

        BoxOfficeViewHolder(@NonNull View itemView) {
            super(itemView);
            poster = itemView.findViewById(R.id.boxPoster);
            title = itemView.findViewById(R.id.boxTitle);
            date = itemView.findViewById(R.id.boxDate);
            rating = itemView.findViewById(R.id.boxRating);
        }
    }
}