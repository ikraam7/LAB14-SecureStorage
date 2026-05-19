package com.example.securestorage.io;

import android.content.Context;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

// Exporte des fichiers vers le stockage externe app-specific (sans permission)
public final class ExportManager {

    private ExportManager() {}

    // Écrit le contenu dans le dossier externe privé, retourne le chemin absolu
    public static String export(Context ctx, String name, String content) throws Exception {
        File dir = ctx.getExternalFilesDir(null);
        if (dir == null) throw new Exception("Stockage externe indisponible");
        File dest = new File(dir, name);
        try (FileOutputStream out = new FileOutputStream(dest)) {
            out.write(content.getBytes(StandardCharsets.UTF_8));
        }
        return dest.getAbsolutePath();
    }

    // Lit un fichier depuis le stockage externe
    public static String importFile(Context ctx, String name) throws Exception {
        File dir = ctx.getExternalFilesDir(null);
        if (dir == null) return null;
        File src = new File(dir, name);
        if (!src.exists()) return null;

        try (FileInputStream in = new FileInputStream(src);
             ByteArrayOutputStream result = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int length;
            while ((length = in.read(buffer)) != -1) {
                result.write(buffer, 0, length);
            }
            return new String(result.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    // Supprime un fichier exporté
    public static boolean remove(Context ctx, String name) {
        File dir = ctx.getExternalFilesDir(null);
        if (dir == null) return false;
        return new File(dir, name).delete();
    }
}
