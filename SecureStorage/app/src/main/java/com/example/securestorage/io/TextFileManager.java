package com.example.securestorage.io;

import android.content.Context;
import java.io.*;
import java.nio.charset.StandardCharsets;

// Lecture/écriture de fichiers texte en stockage interne (UTF-8)
public final class TextFileManager {

    private TextFileManager() {}

    // Écrit le contenu dans un fichier privé
    public static void write(Context ctx, String name, String content) throws Exception {
        try (FileOutputStream out = ctx.openFileOutput(name, Context.MODE_PRIVATE)) {
            out.write(content.getBytes(StandardCharsets.UTF_8));
        }
    }

    // Lit le contenu d'un fichier interne
    public static String read(Context ctx, String name) throws Exception {
        try (FileInputStream in = ctx.openFileInput(name);
             ByteArrayOutputStream result = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int length;
            while ((length = in.read(buffer)) != -1) {
                result.write(buffer, 0, length);
            }
            return result.toString("UTF-8");
        }
    }

    // Supprime un fichier interne
    public static boolean remove(Context ctx, String name) {
        return ctx.deleteFile(name);
    }
}
