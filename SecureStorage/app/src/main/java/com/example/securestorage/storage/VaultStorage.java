package com.example.securestorage.storage;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

// Stockage chiffré pour les secrets (tokens, mots de passe)
public final class VaultStorage {

    private static final String VAULT_FILE = "vault_store";
    private static final String K_TOKEN    = "enc_token";

    private VaultStorage() {}

    // Crée ou ouvre le fichier de prefs chiffré
    private static SharedPreferences openVault(Context ctx) throws Exception {
        MasterKey key = new MasterKey.Builder(ctx)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build();
        return EncryptedSharedPreferences.create(
                ctx, VAULT_FILE, key,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        );
    }

    // Stocke le token chiffré — ne jamais loguer la valeur
    public static void storeToken(Context ctx, String token) throws Exception {
        openVault(ctx).edit().putString(K_TOKEN, token).apply();
    }

    // Récupère le token chiffré
    public static String retrieveToken(Context ctx) throws Exception {
        return openVault(ctx).getString(K_TOKEN, "");
    }

    // Efface le vault
    public static void purge(Context ctx) throws Exception {
        openVault(ctx).edit().clear().apply();
    }
}
