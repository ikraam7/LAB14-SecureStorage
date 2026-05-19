package com.example.securestorage.io;

import android.content.Context;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

// Stockage temporaire dans cacheDir (supprimable par le système)
public final class TempBuffer {

    private TempBuffer() {}

    // Écrit un contenu temporaire dans le cache
    public static void put(Context ctx, String name, String content) throws Exception {
        File f = new File(ctx.getCacheDir(), name);
        try (FileOutputStream out = new FileOutputStream(f)) {
            out.write(content.getBytes(StandardCharsets.UTF_8));
        }
    }

    // Lit depuis le cache (null si absent)
    public static String get(Context ctx, String name) throws Exception {
        File f = new File(ctx.getCacheDir(), name);
        if (!f.exists()) return null;
        try (FileInputStream in = new FileInputStream(f);
             ByteArrayOutputStream result = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int length;
            while ((length = in.read(buffer)) != -1) {
                result.write(buffer, 0, length);
            }
            return new String(result.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    // Vide tous les fichiers du cache, retourne le nombre supprimé
    public static int clearAll(Context ctx) {
        File[] files = ctx.getCacheDir().listFiles();
        if (files == null) return 0;
        int count = 0;
        for (File f : files) if (f.delete()) count++;
        return count;
    }
}
