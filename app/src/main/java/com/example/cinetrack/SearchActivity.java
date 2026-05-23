package com.example.cinetrack;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SearchActivity extends AppCompatActivity {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final List<Movie> results = new ArrayList<>();
    private MovieAdapter adapter;
    private EditText searchInput;
    private CheckBox actionOnlyCheck;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        searchInput = findViewById(R.id.searchInput);
        actionOnlyCheck = findViewById(R.id.actionOnlyCheck);
        Button searchButton = findViewById(R.id.searchButton);
        RecyclerView recycler = findViewById(R.id.resultsRecycler);

        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MovieAdapter(results, new MovieAdapter.Listener() {
            @Override
            public void onMovieClick(Movie movie) {
                Intent intent = new Intent(SearchActivity.this, DetailActivity.class);
                intent.putExtra("movie", movie);
                startActivity(intent);
            }

            @Override
            public void onMovieLongClick(Movie movie, android.view.View anchor) {
                Toast.makeText(SearchActivity.this, movie.title, Toast.LENGTH_SHORT).show();
            }
        });
        recycler.setAdapter(adapter);

        searchButton.setOnClickListener(v -> search());

        if (savedInstanceState != null) {
            searchInput.setText(savedInstanceState.getString("lastQuery", ""));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Nothing to reload here because search results come from the network.
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Search results are temporary, so only personal movies are saved in MovieStore.
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("lastQuery", searchInput.getText().toString());
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        Toast.makeText(this, "Recherche restauree", Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_search, menu);
        MenuItem searchItem = menu.findItem(R.id.action_search_view);
        SearchView searchView = (SearchView) searchItem.getActionView();
        searchView.setQueryHint("Titre du film");
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchInput.setText(query);
                search();
                searchItem.collapseActionView();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void search() {
        String query = searchInput.getText().toString().trim();
        if (query.isEmpty()) {
            searchInput.setError("Titre obligatoire");
            return;
        }

        SharedPreferences preferences = getSharedPreferences("settings", MODE_PRIVATE);
        String savedApiKey = preferences.getString("tmdb_api_key", AppConfig.DEFAULT_TMDB_API_KEY);
        final String apiKey = savedApiKey.trim().isEmpty() ? AppConfig.DEFAULT_TMDB_API_KEY : savedApiKey;
        if (apiKey.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Cle TMDB manquante")
                    .setMessage("Ajoute ta cle API dans Parametres avant de chercher des films.")
                    .setPositiveButton("Parametres", (dialog, which) -> startActivity(new Intent(this, SettingsActivity.class)))
                    .setNegativeButton("Annuler", null)
                    .show();
            return;
        }

        if (!hasConnection()) {
            Toast.makeText(this, "Pas de connexion internet", Toast.LENGTH_LONG).show();
            return;
        }

        Toast.makeText(this, "Recherche en cours...", Toast.LENGTH_SHORT).show();
        executor.execute(() -> {
            try {
                List<Movie> movies = new TmdbClient().searchMovies(apiKey, query, actionOnlyCheck.isChecked());
                runOnUiThread(() -> {
                    results.clear();
                    results.addAll(movies);
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, movies.size() + " resultat(s)", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception exception) {
                runOnUiThread(() -> Toast.makeText(this, "Erreur TMDB : " + exception.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }

    private boolean hasConnection() {
        ConnectivityManager manager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo info = manager == null ? null : manager.getActiveNetworkInfo();
        return info != null && info.isConnected();
    }
}
