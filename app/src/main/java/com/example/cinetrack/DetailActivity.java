package com.example.cinetrack;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.util.Calendar;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DetailActivity extends AppCompatActivity {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private Movie movie;
    private Spinner statusSpinner;
    private RatingBar ratingBar;
    private EditText reviewInput;
    private String watchDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        movie = (Movie) getIntent().getSerializableExtra("movie");
        if (movie == null) {
            Toast.makeText(this, "Film introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ImageView poster = findViewById(R.id.posterImage);
        TextView title = findViewById(R.id.titleText);
        TextView tmdbRating = findViewById(R.id.tmdbRatingText);
        TextView date = findViewById(R.id.dateText);
        TextView overview = findViewById(R.id.overviewText);
        Button trailerButton = findViewById(R.id.trailerButton);
        Button watchDateButton = findViewById(R.id.watchDateButton);
        Button saveButton = findViewById(R.id.saveButton);
        RadioButton recommendYes = findViewById(R.id.recommendYes);

        statusSpinner = findViewById(R.id.statusSpinner);
        ratingBar = findViewById(R.id.personalRating);
        reviewInput = findViewById(R.id.reviewInput);

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"A voir", "En cours", "Vu"});
        statusSpinner.setAdapter(statusAdapter);

        title.setText(movie.title);
        tmdbRating.setText(String.valueOf(movie.tmdbRating));
        date.setText("Sortie : " + movie.releaseDate);
        overview.setText(movie.overview);
        ratingBar.setRating(movie.personalRating);
        reviewInput.setText(movie.review);
        watchDate = movie.watchDate;
        if (!movie.posterUrl().isEmpty()) {
            Glide.with(this).load(movie.posterUrl()).into(poster);
        }

        trailerButton.setOnClickListener(v -> openTrailer());
        watchDateButton.setOnClickListener(v -> pickDate());
        saveButton.setOnClickListener(v -> {
            movie.personalStatus = statusSpinner.getSelectedItem().toString();
            movie.personalRating = ratingBar.getRating();
            movie.review = reviewInput.getText().toString();
            movie.watchDate = watchDate;
            if (recommendYes.isChecked()) {
                movie.review = movie.review + "\nRecommande : oui";
            }
            new MovieStore().upsert(this, movie);
            Toast.makeText(this, "Ajoute a la collection", Toast.LENGTH_SHORT).show();
            finish();
        });

        if (savedInstanceState != null) {
            watchDate = savedInstanceState.getString("watchDate", watchDate);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // The movie is passed by Intent, so there is no network reload on this screen.
    }

    @Override
    protected void onPause() {
        super.onPause();
        // The movie is saved only when the user presses the save button.
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("watchDate", watchDate);
        outState.putString("reviewDraft", reviewInput.getText().toString());
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        reviewInput.setText(savedInstanceState.getString("reviewDraft", ""));
        Toast.makeText(this, "Detail restaure", Toast.LENGTH_SHORT).show();
    }

    private void openTrailer() {
        SharedPreferences preferences = getSharedPreferences("settings", MODE_PRIVATE);
        String savedApiKey = preferences.getString("tmdb_api_key", AppConfig.DEFAULT_TMDB_API_KEY);
        final String apiKey = savedApiKey.trim().isEmpty() ? AppConfig.DEFAULT_TMDB_API_KEY : savedApiKey;
        if (apiKey.isEmpty()) {
            Toast.makeText(this, "Cle TMDB manquante", Toast.LENGTH_LONG).show();
            return;
        }

        Toast.makeText(this, "Chargement de la bande-annonce...", Toast.LENGTH_SHORT).show();
        executor.execute(() -> {
            try {
                String key = new TmdbClient().findTrailerKey(apiKey, movie.tmdbId);
                runOnUiThread(() -> {
                    if (key.isEmpty()) {
                        Toast.makeText(this, "Aucune bande-annonce trouvee", Toast.LENGTH_LONG).show();
                        return;
                    }
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=" + key));
                    startActivity(intent);
                });
            } catch (Exception exception) {
                runOnUiThread(() -> Toast.makeText(this, "Erreur video : " + exception.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }

    private void pickDate() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            watchDate = dayOfMonth + "/" + (month + 1) + "/" + year;
            Toast.makeText(this, "Date : " + watchDate, Toast.LENGTH_SHORT).show();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }
}