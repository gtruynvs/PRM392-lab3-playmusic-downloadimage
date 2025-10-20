package com.example.lab3_playmusic;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.InputStream;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_INTERNET = 1001;

    private Button playButton;
    private Button pauseButton;
    private Button stopButton;
    private Button downloadButton;
    private ImageView imageView;
    private EditText urlEditText;

    private final BroadcastReceiver imageDownloadedReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (ImageDownloadService.ACTION_IMAGE_DOWNLOADED.equals(intent.getAction())) {
                Uri contentUri = intent.getParcelableExtra(ImageDownloadService.EXTRA_IMAGE_URI);
                if (contentUri != null) {
                    loadImageFromContentProvider(contentUri);
                    Toast.makeText(MainActivity.this, "Image downloaded", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, "Download failed", Toast.LENGTH_SHORT).show();
                }
            }
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        playButton = findViewById(R.id.playButton);
        pauseButton = findViewById(R.id.pauseButton);
        stopButton = findViewById(R.id.stopButton);
        downloadButton = findViewById(R.id.downloadButton);
        imageView = findViewById(R.id.imageView);
        urlEditText = findViewById(R.id.urlEditText);

        playButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, MusicService.class);
                intent.setAction(MusicService.ACTION_PLAY);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    ContextCompat.startForegroundService(MainActivity.this, intent);
                } else {
                    startService(intent);
                }
            }
        });

        pauseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, MusicService.class);
                intent.setAction(MusicService.ACTION_PAUSE);
                startService(intent);
            }
        });

        stopButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, MusicService.class);
                intent.setAction(MusicService.ACTION_STOP);
                startService(intent);
            }
        });

        downloadButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String url = urlEditText.getText().toString().trim();
                if (url.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Enter image URL", Toast.LENGTH_SHORT).show();
                    return;
                }
                requestInternetPermissionIfNeeded();
                Intent intent = new Intent(MainActivity.this, ImageDownloadService.class);
                intent.putExtra(ImageDownloadService.EXTRA_IMAGE_URL, url);
                // Regular background service is sufficient for short download task
                startService(intent);
            }
        });
    }

    private void requestInternetPermissionIfNeeded() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.INTERNET) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.INTERNET}, REQUEST_INTERNET);
        }
    }

    private void loadImageFromContentProvider(Uri contentUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(contentUri);
            if (inputStream != null) {
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                imageView.setImageBitmap(bitmap);
                inputStream.close();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Failed to display image", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter filter = new IntentFilter(ImageDownloadService.ACTION_IMAGE_DOWNLOADED);
        registerReceiver(imageDownloadedReceiver, filter);
    }

    @Override
    protected void onStop() {
        super.onStop();
        unregisterReceiver(imageDownloadedReceiver);
    }
}

