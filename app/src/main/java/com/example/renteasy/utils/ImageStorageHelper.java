package com.example.renteasy.utils;

import android.content.Context;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class ImageStorageHelper {

    /**
     * Copie une image (caméra ou galerie) dans le stockage interne privé de l'application
     * afin qu'elle reste accessible de façon permanente hors ligne.
     */
    public static String saveImagePermanently(Context context, Uri sourceUri, String prefix) {
        if (context == null || sourceUri == null) return "";

        // Si l'URI pointe déjà vers notre stockage interne, la retourner telle quelle
        String uriStr = sourceUri.toString();
        if (uriStr.startsWith("file://") && uriStr.contains("/renteasy_images/")) {
            return uriStr;
        }

        try {
            File dir = new File(context.getFilesDir(), "renteasy_images");
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String fileName = prefix + "_" + System.currentTimeMillis() + ".jpg";
            File destFile = new File(dir, fileName);

            try (InputStream in = context.getContentResolver().openInputStream(sourceUri);
                 OutputStream out = new FileOutputStream(destFile)) {
                if (in == null) return uriStr;
                byte[] buffer = new byte[4096];
                int len;
                while ((len = in.read(buffer)) != -1) {
                    out.write(buffer, 0, len);
                }
            }
            return Uri.fromFile(destFile).toString();
        } catch (Exception e) {
            e.printStackTrace();
            return uriStr;
        }
    }
}