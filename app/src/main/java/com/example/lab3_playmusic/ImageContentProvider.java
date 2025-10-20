package com.example.lab3_playmusic;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.FileNotFoundException;

public class ImageContentProvider extends ContentProvider {

    public static final String AUTHORITY = "com.example.lab3_playmusic.provider";
    public static final String IMAGES_PATH = "images";
    private static final int IMAGES_CODE = 1;

    private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);
    static {
        uriMatcher.addURI(AUTHORITY, IMAGES_PATH, IMAGES_CODE);
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        if (uriMatcher.match(uri) == IMAGES_CODE) {
            MatrixCursor cursor = new MatrixCursor(new String[]{"_id", "name", "path"});
            File imageFile = new File(getContext().getFilesDir(), "images/downloaded_image.jpg");
            if (imageFile.exists()) {
                cursor.addRow(new Object[]{1, imageFile.getName(), imageFile.getAbsolutePath()});
            }
            return cursor;
        }
        throw new IllegalArgumentException("Unknown URI: " + uri);
    }

    @Override
    public String getType(Uri uri) {
        if (uriMatcher.match(uri) == IMAGES_CODE) {
            return "vnd.android.cursor.dir/vnd.example.images";
        }
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        if (uriMatcher.match(uri) == IMAGES_CODE) {
            File file = new File(getContext().getFilesDir(), "images/downloaded_image.jpg");
            if (!file.exists()) {
                throw new FileNotFoundException("File not found");
            }
            return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
        }
        throw new FileNotFoundException("Unknown URI: " + uri);
    }
}

