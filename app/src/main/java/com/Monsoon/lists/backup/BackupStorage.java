package com.Monsoon.lists.backup;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Reads and writes JSON backups in shared storage, in Documents/ListsApp/ on the phone.
 *
 * Files written there (no storage permission is needed for files the app creates itself):
 *  - lists_backup.json: rewritten after every save.
 *  - lists_backup_YYYY-MM-DD.json: one per day, the last {@link #DAILY_COPIES_TO_KEEP} kept, so a
 *    bad save can't overwrite every good copy.
 *  - lists_before_restore_*.json: what the app held just before a restore replaced it.
 *
 * After a reinstall Android no longer lets the app see files it wrote before, so restoring always
 * goes through the system file picker, which can open any of them.
 */
public final class BackupStorage {
    private static final String TAG = "BackupStorage";

    public static final String FOLDER = Environment.DIRECTORY_DOCUMENTS + "/ListsApp/";
    public static final String LATEST_FILE = "lists_backup.json";
    private static final String DAILY_PREFIX = "lists_backup_";
    private static final int DAILY_COPIES_TO_KEEP = 7;
    private static final String MIME = "application/json";

    private static final ExecutorService writer = Executors.newSingleThreadExecutor();
    private static final AtomicReference<String> pending = new AtomicReference<>();

    private BackupStorage() {}

    /**
     * Writes the automatic backup on a background thread. Calls that arrive while a write is
     * running are merged, so only the newest data gets written.
     */
    public static void writeAutoBackupAsync(Context context, String json) {
        final Context app = context.getApplicationContext();
        if (pending.getAndSet(json) != null) return; // A write is already queued; it will pick this up.
        writer.execute(() -> {
            String latest = pending.getAndSet(null);
            if (latest == null) return;
            try {
                writeAutoBackup(app, latest);
            } catch (IOException | RuntimeException e) {
                Log.e(TAG, "Automatic backup failed", e);
            }
        });
    }

    static void writeAutoBackup(Context context, String json) throws IOException {
        writeToFolder(context, LATEST_FILE, json);
        writeToFolder(context, DAILY_PREFIX + LocalDate.now() + ".json", json);
        pruneDailyCopies(context);
    }

    /** Saves a copy of the current data before a restore replaces it. Runs on the calling thread. */
    public static String writeBeforeRestoreCopy(Context context, String json) throws IOException {
        String name = "lists_before_restore_"
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")) + ".json";
        writeToFolder(context, name, json);
        return FOLDER + name;
    }

    public static String suggestedExportName() {
        return DAILY_PREFIX + LocalDate.now() + ".json";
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

    private static void pruneDailyCopies(Context context) {
        ContentResolver resolver = context.getContentResolver();
        String selection = MediaStore.MediaColumns.RELATIVE_PATH + "=? AND "
                + MediaStore.MediaColumns.DISPLAY_NAME + " LIKE ?";
        List<Uri> daily = new ArrayList<>();
        try (Cursor c = resolver.query(collection(),
                new String[]{MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DISPLAY_NAME},
                selection, new String[]{FOLDER, DAILY_PREFIX + "____-__-__.json"},
                MediaStore.MediaColumns.DISPLAY_NAME + " DESC")) {
            while (c != null && c.moveToNext()) {
                daily.add(ContentUris.withAppendedId(collection(), c.getLong(0)));
            }
        }
        for (int i = DAILY_COPIES_TO_KEEP; i < daily.size(); i++) {
            try {
                resolver.delete(daily.get(i), null, null);
            } catch (RuntimeException e) {
                Log.w(TAG, "Couldn't remove old backup " + daily.get(i), e);
            }
        }
    }
}
