package com.example.securestorage.ui;

import android.os.Bundle;
import android.util.Log;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;

import com.example.securestorage.R;
import com.example.securestorage.io.*;
import com.example.securestorage.model.Record;
import com.example.securestorage.storage.*;

import java.util.Arrays;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private static final String LOG_TAG = "VaultLab";
    private final List<String> LANGS = Arrays.asList("fr", "en", "ar");

    private EditText inputAlias, inputSecret;
    private Spinner pickerLang;
    private SwitchCompat toggleNight;
    private TextView outputLog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 1. Appliquer le thème avant super.onCreate
        UserSettings.Snapshot snap = UserSettings.fetch(this);
        int targetMode = snap.night ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
        if (AppCompatDelegate.getDefaultNightMode() != targetMode) {
            AppCompatDelegate.setDefaultNightMode(targetMode);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Liaison des vues
        inputAlias  = findViewById(R.id.inputAlias);
        inputSecret = findViewById(R.id.inputSecret);
        pickerLang  = findViewById(R.id.pickerLang);
        toggleNight = findViewById(R.id.toggleNight);
        outputLog   = findViewById(R.id.outputLog);

        initLangPicker();

        // 2. Initialiser l'UI sans déclencher de listeners
        inputAlias.setText(snap.alias);
        
        // On désactive temporairement le listener pour éviter une boucle lors de l'init
        toggleNight.setOnCheckedChangeListener(null);
        toggleNight.setChecked(snap.night);

        int idx = LANGS.indexOf(snap.lang);
        pickerLang.setSelection(idx >= 0 ? idx : 0);

        // 3. Attacher les listeners après l'init
        toggleNight.setOnCheckedChangeListener((btn, isChecked) -> {
            // Sauvegarder immédiatement pour que la recréation de l'activité récupère la bonne valeur
            UserSettings.persist(this, inputAlias.getText().toString(), 
                               LANGS.get(pickerLang.getSelectedItemPosition()), 
                               isChecked, true);
            
            // Appliquer le thème (déclenche la recréation de l'activité)
            AppCompatDelegate.setDefaultNightMode(isChecked ? 
                    AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });

        findViewById(R.id.btnWritePrefs).setOnClickListener(v -> onSaveSettings());
        findViewById(R.id.btnReadPrefs).setOnClickListener(v -> onLoadSettings());
        findViewById(R.id.btnExportJson).setOnClickListener(v -> onExportRecords());
        findViewById(R.id.btnImportJson).setOnClickListener(v -> onImportRecords());
        findViewById(R.id.btnWipeAll).setOnClickListener(v -> onWipeEverything());

        updateStatusLog(snap);
    }

    private void initLangPicker() {
        pickerLang.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, LANGS));
    }

    private void onSaveSettings() {
        String alias  = inputAlias.getText().toString().trim();
        String lang   = LANGS.get(Math.max(0, pickerLang.getSelectedItemPosition()));
        boolean night = toggleNight.isChecked();

        UserSettings.persist(this, alias, lang, night, false);

        String token = inputSecret.getText().toString();
        if (!token.isBlank()) {
            try {
                VaultStorage.storeToken(this, token);
            } catch (Exception e) {
                show("⚠️ Erreur chiffrement : " + e.getMessage());
                return;
            }
        }
        show(" Sauvegarde OK");
    }

    private void onLoadSettings() {
        UserSettings.Snapshot snap = UserSettings.fetch(this);
        inputAlias.setText(snap.alias);
        
        toggleNight.setOnCheckedChangeListener(null);
        toggleNight.setChecked(snap.night);
        toggleNight.setOnCheckedChangeListener((btn, isChecked) -> {
             UserSettings.persist(this, inputAlias.getText().toString(), 
                               LANGS.get(pickerLang.getSelectedItemPosition()), 
                               isChecked, true);
            AppCompatDelegate.setDefaultNightMode(isChecked ? 
                    AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });

        int idx = LANGS.indexOf(snap.lang);
        pickerLang.setSelection(idx >= 0 ? idx : 0);
        updateStatusLog(snap);
    }

    private void updateStatusLog(UserSettings.Snapshot snap) {
        int tokenLen = 0;
        try {
            String t = VaultStorage.retrieveToken(this);
            tokenLen = t == null ? 0 : t.length();
        } catch (Exception ignored) {}

        show("📂 État chargé\n"
                + "› alias  : " + snap.alias + "\n"
                + "› nuit   : " + (snap.night ? "OUI" : "NON") + "\n"
                + "› token  : " + (tokenLen > 0 ? "présent" : "absent"));
    }

    private void onExportRecords() {
        try {
            List<Record> records = Arrays.asList(new Record(1, "User", 25));
            RecordsJsonManager.flush(this, records);
            show(" Export JSON OK");
        } catch (Exception e) {
            show("⚠️ Erreur export : " + e.getMessage());
        }
    }

    private void onImportRecords() {
        List<Record> records = RecordsJsonManager.pull(this);
        show(" Import JSON OK (" + records.size() + " items)");
    }

    private void onWipeEverything() {
        UserSettings.wipe(this);
        try { VaultStorage.purge(this); } catch (Exception ignored) {}
        RecordsJsonManager.drop(this);
        inputAlias.setText("");
        inputSecret.setText("");
        toggleNight.setChecked(false);
        show("🗑️ Nettoyage complet");
    }

    private void show(String msg) {
        outputLog.setText(msg);
    }
}