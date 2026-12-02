package com.Monsoon.lists.backup;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Reads and writes JSON backups in shared storage. Backups are only made when the user picks
 * Export backup (they choose where, through the system file picker) or right before a restore,
 * which saves the data it's about to replace to Documents/ListsApp/lists_before_restore_*.json.
 * No storage permission is needed for either.
 */
public final class BackupStorage {

    public static final String FOLDER = Environment.DIRECTORY_DOCUMENTS + "/ListsApp/";
    private static final String MIME = "application/json";

    private BackupStorage() {}

    /** Saves a copy of the current data before a restore replaces it. Runs on the calling thread. */
    public static String writeBeforeRestoreCopy(Context context, String json) throws IOException {
        String name = "lists_before_restore_"
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")) + ".json";
        writeToFolder(context, name, json);
        return FOLDER + name;
    }

    public static String suggestedExportName() {
        return "lists_backup_" + LocalDate.now() + ".json";
    }

    public static void writeToUri(Context context, Uri uri, String json) throws IOException {
        try (OutputStream out = context.getContentResolver().openOutputStream(uri, "wt")) {
            if (out == null) throw new IOException("Couldn't open " + uri);
            out.write(json.getBytes(StandardCharsets.UTF_8));
        }
    }

    public static String readFromUri(Context context, Uri uri) throws IOException {
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) throw new IOException("Couldn't open " + uri);
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            int n;
            while ((n = in.read(chunk)) != -1) buffer.write(chunk, 0, n);
            return buffer.toString(StandardCharsets.UTF_8.name());
        }
    }

    private static Uri collection() {
        return MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
    }

    /** Overwrites the named file in FOLDER if this app already owns it, otherwise creates it. */
    private static void writeToFolder(Context context, String displayName, String json) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        Uri uri = findOwnFile(resolver, displayName);
        if (uri == null) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, displayName);
            values.put(MediaStore.MediaColumns.MIME_TYPE, MIME);
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, FOLDER);
            uri = resolver.insert(collection(), values);
            if (uri == null) throw new IOException("Couldn't create " + FOLDER + displayName);
        }
        writeToUri(context, uri, json);
    }

    private static Uri findOwnFile(ContentResolver resolver, String displayName) {
        String selection = MediaStore.MediaColumns.RELATIVE_PATH + "=? AND "
                + MediaStore.MediaColumns.DISPLAY_NAME + "=?";
        try (Cursor c = resolver.query(collection(), new String[]{MediaStore.MediaColumns._ID},
                selection, new String[]{FOLDER, displayName}, null)) {
            if (c != null && c.moveToFirst()) {
                return ContentUris.withAppendedId(collection(), c.getLong(0));
            }
        }
        return null;
    }
}
