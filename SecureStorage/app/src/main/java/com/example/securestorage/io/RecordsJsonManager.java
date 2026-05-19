package com.example.securestorage.io;

import android.content.Context;
import com.example.securestorage.model.Record;
import org.json.*;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

// Sérialise/désérialise une liste de Record en JSON (stockage interne)
public final class RecordsJsonManager {

    public static final String DATA_FILE = "records.json";

    private RecordsJsonManager() {}

    // Convertit la liste en JSON et l'écrit sur disque
    public static void flush(Context ctx, List<Record> items) throws Exception {
        JSONArray arr = new JSONArray();
        for (Record r : items) {
            arr.put(new JSONObject()
                    .put("id", r.id)
                    .put("alias", r.alias)
                    .put("age", r.age));
        }
        try (var out = ctx.openFileOutput(DATA_FILE, Context.MODE_PRIVATE)) {
            out.write(arr.toString().getBytes(StandardCharsets.UTF_8));
        }
    }

    // Lit le fichier JSON et retourne la liste (liste vide si erreur/absent)
    public static List<Record> pull(Context ctx) {
        try (FileInputStream in = ctx.openFileInput(DATA_FILE);
             ByteArrayOutputStream result = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int length;
            while ((length = in.read(buffer)) != -1) {
                result.write(buffer, 0, length);
            }
            JSONArray arr = new JSONArray(result.toString(StandardCharsets.UTF_8.name()));
            List<Record> list = new ArrayList<>();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                list.add(new Record(o.getInt("id"), o.getString("alias"), o.getInt("age")));
            }
            return list;
        } catch (Exception e) {
            return Collections.emptyList(); // fichier absent ou corrompu → liste vide
        }
    }

    // Supprime le fichier JSON
    public static boolean drop(Context ctx) {
        return ctx.deleteFile(DATA_FILE);
    }
}
