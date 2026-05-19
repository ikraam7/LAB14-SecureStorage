package com.example.securestorage.storage;

import android.content.Context;
import android.content.SharedPreferences;

// Gère les préférences non sensibles de l'utilisateur
public final class UserSettings {

    private static final String FILE = "user_settings";
    private static final String K_ALIAS = "alias";
    private static final String K_LANG  = "lang";
    private static final String K_NIGHT = "night_mode";

    private UserSettings() {}

    // Persiste alias, langue et thème (asynchrone par défaut)
    public static boolean persist(Context ctx, String alias, String lang, boolean night, boolean blocking) {
        SharedPreferences.Editor ed = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)
                .edit()
                .putString(K_ALIAS, alias)
                .putString(K_LANG, lang)
                .putBoolean(K_NIGHT, night);
        if (blocking) return ed.commit(); // bloquant, retourne succès
        ed.apply();                       // non bloquant
        return true;
    }

    // Charge les préférences sauvegardées
    public static Snapshot fetch(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE);
        return new Snapshot(
                sp.getString(K_ALIAS, ""),
                sp.getString(K_LANG, "fr"),
                sp.getBoolean(K_NIGHT, false)
        );
    }

    // Supprime toutes les préférences
    public static void wipe(Context ctx) {
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().clear().apply();
    }

    // Conteneur immuable pour les données chargées
    public static final class Snapshot {
        public final String alias;
        public final String lang;
        public final boolean night;

        public Snapshot(String alias, String lang, boolean night) {
            this.alias = alias;
            this.lang  = lang;
            this.night = night;
        }
    }
}
