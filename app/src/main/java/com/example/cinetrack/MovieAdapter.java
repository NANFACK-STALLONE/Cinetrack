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

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {
    public interface Listener {
        void onMovieClick(Movie movie);
        void onMovieLongClick(Movie movie, View anchor);
    }

    private final List<Movie> movies;
    private final Listener listener;

    public MovieAdapter(List<Movie> movies, Listener listener) {
        this.movies = movies;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movies.get(position);
        holder.title.setText(movie.title);
        holder.status.setText("Statut : " + movie.personalStatus);
        holder.rating.setText("Note perso : " + movie.personalRating + "/5");
        if (!movie.posterUrl().isEmpty()) {
            Glide.with(holder.poster).load(movie.posterUrl()).into(holder.poster);
        } else {
            holder.poster.setImageResource(android.R.color.darker_gray);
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

    static class MovieViewHolder extends RecyclerView.ViewHolder {
        ImageView poster;
        TextView title;
        TextView status;
        TextView rating;

        MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            poster = itemView.findViewById(R.id.itemPoster);
            title = itemView.findViewById(R.id.itemTitle);
            status = itemView.findViewById(R.id.itemStatus);
            rating = itemView.findViewById(R.id.itemRating);
        }
    }
}
