package com.example.lab3_playmusic;

import android.app.Service;
import android.content.Intent;
import android.net.Uri;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ImageDownloadService extends Service {

    public static final String EXTRA_IMAGE_URL = "extra_image_url";
    public static final String ACTION_IMAGE_DOWNLOADED = "com.example.lab3_playmusic.IMAGE_DOWNLOADED";
    public static final String EXTRA_IMAGE_URI = "extra_image_uri";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            final String url = intent.getStringExtra(EXTRA_IMAGE_URL);
            if (url != null && !url.isEmpty()) {
                executor.execute(new Runnable() {
                    @Override
                    public void run() {
                        Uri result = downloadAndStore(url);
                        Intent broadcast = new Intent(ACTION_IMAGE_DOWNLOADED);
                        if (result != null) {
                            broadcast.putExtra(EXTRA_IMAGE_URI, result);
                        }
                        sendBroadcast(broadcast);
                        stopSelf();
                    }
                });
            } else {
                stopSelf();
            }
        }
        return START_NOT_STICKY;
    }

    private Uri downloadAndStore(String imageUrl) {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(imageUrl);
            connection = (HttpURLConnection) url.openConnection();
            connection.setDoInput(true);
            connection.connect();

            InputStream input = connection.getInputStream();
            File imagesDir = new File(getFilesDir(), "images");
            if (!imagesDir.exists()) {
                imagesDir.mkdirs();
            }
            File outFile = new File(imagesDir, "downloaded_image.jpg");
            FileOutputStream output = new FileOutputStream(outFile);

            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = input.read(buffer)) != -1) {
                output.write(buffer, 0, bytesRead);
            }
            output.flush();
            output.close();
            input.close();

            return Uri.parse("content://" + ImageContentProvider.AUTHORITY + "/" + ImageContentProvider.IMAGES_PATH);
        } catch (Exception e) {
            Log.e("ImageDownloadService", "download error: " + e.getMessage());
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}

