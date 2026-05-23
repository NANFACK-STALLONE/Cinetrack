package com.example.cinetrack;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    private final MovieStore store = new MovieStore();
    private final List<Movie> featuredMovies = new ArrayList<>();
    private final List<Movie> boxOfficeMovies = new ArrayList<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private FeaturedMovieAdapter featuredAdapter;
    private BoxOfficeAdapter boxOfficeAdapter;
    private EditText searchInput;
    private TextView statusText;
    private TextView greetingText;
    private boolean showingCollection = false;

    private TextView activeChip;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        greetingText = findViewById(R.id.homeGreetingText);
        searchInput = findViewById(R.id.homeSearchInput);
        statusText = findViewById(R.id.homeStatusText);
        Button searchButton = findViewById(R.id.homeSearchButton);
        Button collectionButton = findViewById(R.id.collectionButton);

        setupGreeting();
        setupLists();
        setupFilters();
        setupBottomNav();

        searchButton.setOnClickListener(v -> searchFromHome());
        searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                searchFromHome();
                return true;
            }
            return false;
        });
        collectionButton.setOnClickListener(v -> showCollection());

        if (savedInstanceState == null) {
            if (getIntent().getBooleanExtra("show_collection", false)) {
                showCollection();
            } else {
                loadDiscover(0, "All Movies", findViewById(R.id.chipAll));
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        setupGreeting();
        if (showingCollection) {
            showCollection();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (showingCollection) {
            store.save(this, boxOfficeMovies);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("showingCollection", showingCollection);
        outState.putString("query", searchInput.getText().toString());
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        showingCollection = savedInstanceState.getBoolean("showingCollection", false);
        searchInput.setText(savedInstanceState.getString("query", ""));
    }

    private void setupGreeting() {
        SharedPreferences preferences = getSharedPreferences("settings", MODE_PRIVATE);
        String name = preferences.getString("user_name", AppConfig.DEFAULT_USER_NAME);
        name = name == null ? AppConfig.DEFAULT_USER_NAME : name.trim();
        if (name.isEmpty()) {
            name = AppConfig.DEFAULT_USER_NAME;
        }
        greetingText.setText("Good Evening, " + name);
    }

    private void setupLists() {
        RecyclerView featuredRecycler = findViewById(R.id.featuredRecycler);
        featuredRecycler.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        featuredAdapter = new FeaturedMovieAdapter(featuredMovies, this::openDetail);
        featuredRecycler.setAdapter(featuredAdapter);

        RecyclerView boxOfficeRecycler = findViewById(R.id.boxOfficeRecycler);
        boxOfficeRecycler.setLayoutManager(new LinearLayoutManager(this));
        boxOfficeAdapter = new BoxOfficeAdapter(boxOfficeMovies, new BoxOfficeAdapter.Listener() {
            @Override
            public void onMovieClick(Movie movie) {
                openDetail(movie);
            }

            @Override
            public void onMovieLongClick(Movie movie, View anchor) {
                if (showingCollection) {
                    showContextMenu(movie, anchor);
                } else {
                    Toast.makeText(MainActivity.this, "Ouvre le detail pour ajouter a ta collection", Toast.LENGTH_SHORT).show();
                }
            }
        });
        boxOfficeRecycler.setAdapter(boxOfficeAdapter);
    }

    private void setupFilters() {
        TextView all = findViewById(R.id.chipAll);
        TextView action = findViewById(R.id.chipAction);
        TextView comedy = findViewById(R.id.chipComedy);
        TextView horror = findViewById(R.id.chipHorror);
        TextView romance = findViewById(R.id.chipRomance);

        all.setOnClickListener(v -> loadDiscover(0, "All Movies", all));
        action.setOnClickListener(v -> loadDiscover(28, "Action", action));
        comedy.setOnClickListener(v -> loadDiscover(35, "Comedy", comedy));
        horror.setOnClickListener(v -> loadDiscover(27, "Horror", horror));
        romance.setOnClickListener(v -> loadDiscover(10749, "Romance", romance));
        activeChip = all;
    }

    private void setupBottomNav() {
        findViewById(R.id.navHome).setOnClickListener(v -> loadDiscover(0, "All Movies", findViewById(R.id.chipAll)));
        findViewById(R.id.navSaved).setOnClickListener(v -> showCollection());
        findViewById(R.id.navSettings).setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
    }

    private void loadDiscover(int genreId, String label, TextView selectedChip) {
        String apiKey = apiKey();
        if (apiKey.isEmpty()) {
            statusText.setText("Ajoute ta cle TMDB dans Parametres");
            Toast.makeText(this, "Cle TMDB manquante", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, SettingsActivity.class));
            return;
        }

        showingCollection = false;
        setActiveChip(selectedChip);
        statusText.setText("Box Office");
        executor.execute(() -> {
            try {
                List<Movie> result = new TmdbClient().discoverMovies(apiKey, genreId);
                runOnUiThread(() -> replaceMovies(result, label));
            } catch (Exception exception) {
                runOnUiThread(() -> Toast.makeText(this, "Erreur TMDB : " + exception.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }

    private void searchFromHome() {
        String apiKey = apiKey();
        if (apiKey.isEmpty()) {
            Toast.makeText(this, "Ajoute ta cle TMDB dans Parametres", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, SettingsActivity.class));
            return;
        }

        String query = searchInput.getText().toString().trim();
        if (query.isEmpty()) {
            Toast.makeText(this, "Entre un titre a rechercher", Toast.LENGTH_SHORT).show();
            return;
        }

        showingCollection = false;
        statusText.setText("Search Results");
        executor.execute(() -> {
            try {
                List<Movie> result = new TmdbClient().searchMovies(apiKey, query, false);
                runOnUiThread(() -> replaceMovies(result, "Search"));
            } catch (Exception exception) {
                runOnUiThread(() -> Toast.makeText(this, "Erreur recherche : " + exception.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }

    private void showCollection() {
        showingCollection = true;
        featuredMovies.clear();
        boxOfficeMovies.clear();
        boxOfficeMovies.addAll(store.load(this));
        featuredAdapter.notifyDataSetChanged();
        boxOfficeAdapter.notifyDataSetChanged();
        statusText.setText("Saved Movies");
    }

    private void replaceMovies(List<Movie> result, String label) {
        featuredMovies.clear();
        boxOfficeMovies.clear();
        int limit = Math.min(result.size(), 8);
        featuredMovies.addAll(result.subList(0, limit));
        boxOfficeMovies.addAll(result);
        featuredAdapter.notifyDataSetChanged();
        boxOfficeAdapter.notifyDataSetChanged();
        statusText.setText("Box Office");
    }

    private void setActiveChip(TextView selectedChip) {
        if (activeChip != null) {
            activeChip.setBackgroundResource(R.drawable.bg_chip);
            activeChip.setTextColor(getColor(R.color.text_dark));
        }
        activeChip = selectedChip;
        activeChip.setBackgroundResource(R.drawable.bg_chip_active);
        activeChip.setTextColor(getColor(android.R.color.white));
    }

    private void openDetail(Movie movie) {
        Intent intent = new Intent(MainActivity.this, DetailActivity.class);
        intent.putExtra("movie", movie);
        startActivity(intent);
    }

    private String apiKey() {
        SharedPreferences preferences = getSharedPreferences("settings", MODE_PRIVATE);
        String savedKey = preferences.getString("tmdb_api_key", AppConfig.DEFAULT_TMDB_API_KEY);
        return savedKey.trim().isEmpty() ? AppConfig.DEFAULT_TMDB_API_KEY : savedKey;
    }

    private void showContextMenu(Movie movie, View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.inflate(R.menu.menu_collection_context);
        menu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.context_delete) {
                boxOfficeMovies.remove(movie);
                store.save(this, boxOfficeMovies);
                boxOfficeAdapter.notifyDataSetChanged();
                Toast.makeText(this, "Film supprime", Toast.LENGTH_SHORT).show();
                return true;
            }
            if (item.getItemId() == R.id.context_status) {
                showStatusDialog(movie);
                return true;
            }
            if (item.getItemId() == R.id.context_rating) {
                showRatingDialog(movie);
                return true;
            }
            return false;
        });
        menu.show();
    }

    private void showStatusDialog(Movie movie) {
        String[] statuses = {"A voir", "En cours", "Vu"};
        new AlertDialog.Builder(this)
                .setTitle("Statut")
                .setItems(statuses, (dialog, which) -> {
                    movie.personalStatus = statuses[which];
                    store.save(this, boxOfficeMovies);
                    boxOfficeAdapter.notifyDataSetChanged();
                })
                .show();
    }

    private void showRatingDialog(Movie movie) {
        String[] ratings = {"1", "2", "3", "4", "5"};
        new AlertDialog.Builder(this)
                .setTitle("Note")
                .setItems(ratings, (dialog, which) -> {
                    movie.personalRating = which + 1;
                    store.save(this, boxOfficeMovies);
                    boxOfficeAdapter.notifyDataSetChanged();
                })
                .show();
    }
}