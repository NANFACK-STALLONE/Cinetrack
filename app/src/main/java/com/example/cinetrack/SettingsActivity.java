package com.example.cinetrack;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {
    private EditText userNameInput;
    private EditText themeInput;
    private EditText apiKeyInput;
    private Switch offlineSwitch;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        preferences = getSharedPreferences("settings", MODE_PRIVATE);
        userNameInput = findViewById(R.id.userNameInput);
        themeInput = findViewById(R.id.themeInput);
        apiKeyInput = findViewById(R.id.apiKeyInput);
        offlineSwitch = findViewById(R.id.offlineSwitch);
        Button saveButton = findViewById(R.id.saveSettingsButton);

        userNameInput.setText(preferences.getString("user_name", AppConfig.DEFAULT_USER_NAME));
        themeInput.setText(preferences.getString("theme", "Action"));
        apiKeyInput.setText(preferences.getString("tmdb_api_key", AppConfig.DEFAULT_TMDB_API_KEY));
        offlineSwitch.setChecked(preferences.getBoolean("data_saver", false));

        saveButton.setOnClickListener(v -> {
            saveSettings(true);
            finish();
        });

        findViewById(R.id.navHome).setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
        findViewById(R.id.navSaved).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("show_collection", true);
            startActivity(intent);
            finish();
        });
        findViewById(R.id.navSettings).setOnClickListener(v -> Toast.makeText(this, "Prefs", Toast.LENGTH_SHORT).show());
    }

    private void saveSettings(boolean showMessage) {
        String userName = userNameInput.getText().toString().trim();
        if (userName.isEmpty()) {
            userName = AppConfig.DEFAULT_USER_NAME;
        }
        userNameInput.setText(userName);

        preferences.edit()
                .putString("user_name", userName)
                .putString("theme", themeInput.getText().toString())
                .putString("tmdb_api_key", apiKeyInput.getText().toString())
                .putBoolean("data_saver", offlineSwitch.isChecked())
                .apply();
        if (showMessage) {
            Toast.makeText(this, "Parametres enregistres", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // SharedPreferences values are loaded in onCreate for this simple form.
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Unsaved settings remain drafts until the user presses Enregistrer.
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("draftUser", userNameInput.getText().toString());
        outState.putString("draftTheme", themeInput.getText().toString());
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        userNameInput.setText(savedInstanceState.getString("draftUser", AppConfig.DEFAULT_USER_NAME));
        themeInput.setText(savedInstanceState.getString("draftTheme", "Action"));
    }
}

