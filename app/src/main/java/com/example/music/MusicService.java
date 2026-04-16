package com.example.music;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.IBinder;

import androidx.core.app.NotificationCompat;

import java.io.IOException;
import java.io.InputStream;

public class MusicService extends Service {

    public static MediaPlayer mediaPlayer;
    public static final String ACTION_NEXT_SONG = "com.example.music.NEXT";
    public static final String ACTION_PREV_SONG = "com.example.music.PREV";

    private String currentTitle = "Song Title";
    private String currentImageName = "";

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.getAction() != null) {
            String action = intent.getAction();

            if (action.equals("PLAY_NEW")) {
                String fileName = intent.getStringExtra("fileName");
                currentTitle = intent.getStringExtra("title");
                currentImageName = intent.getStringExtra("imageName");
                playSong(fileName);
            } else if (action.equals("PAUSE")) {
                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                    showNotification(currentTitle); // Update notification to show PLAY icon
                }
            } else if (action.equals("RESUME")) {
                if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
                    mediaPlayer.start();
                    showNotification(currentTitle); // Update notification to show PAUSE icon
                }
            } else if (action.equals("NEXT")) {
                sendBroadcast(new Intent(ACTION_NEXT_SONG));
            } else if (action.equals("PREV")) {
                sendBroadcast(new Intent(ACTION_PREV_SONG));
            }
        }
        return START_NOT_STICKY;
    }

    private void playSong(String fileName) {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
        }

        mediaPlayer = new MediaPlayer();
        try {
            AssetFileDescriptor afd = getAssets().openFd(fileName);
            mediaPlayer.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            afd.close();

            mediaPlayer.prepare();
            mediaPlayer.start();

            mediaPlayer.setOnCompletionListener(mp -> {
                Intent nextIntent = new Intent(ACTION_NEXT_SONG);
                sendBroadcast(nextIntent);
            });

            showNotification(currentTitle);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showNotification(String title) {
        String CHANNEL_ID = "music_channel";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Music Playback", NotificationManager.IMPORTANCE_LOW);
            channel.setSound(null, null); // Sound band rakhein taaki update par disturb na ho
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }

        // Album Art setup
        Bitmap albumArt = null;
        try {
            InputStream is = getAssets().open(currentImageName);
            albumArt = BitmapFactory.decodeStream(is);
        } catch (Exception e) {
            albumArt = BitmapFactory.decodeResource(getResources(), android.R.drawable.ic_menu_report_image);
        }

        // --- PENDING INTENTS FOR BUTTONS ---

        // Play/Pause Toggle
        Intent playIntent = new Intent(this, MusicService.class).setAction(mediaPlayer.isPlaying() ? "PAUSE" : "RESUME");
        PendingIntent playPending = PendingIntent.getService(this, 0, playIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // Previous
        Intent prevIntent = new Intent(this, MusicService.class).setAction("PREV");
        PendingIntent prevPending = PendingIntent.getService(this, 1, prevIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // Next
        Intent nextIntent = new Intent(this, MusicService.class).setAction("NEXT");
        PendingIntent nextPending = PendingIntent.getService(this, 2, nextIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // Open App on Click
        Intent notificationIntent = new Intent(this, PlayerActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 3, notificationIntent, PendingIntent.FLAG_IMMUTABLE);

        // Dynamic Icon (Play or Pause)
        int playPauseIcon = mediaPlayer.isPlaying() ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play;

        // Build Notification
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(title)
                .setContentText("Playing from Assets")
                .setSmallIcon(android.R.drawable.ic_media_play) // Notification bar icon
                .setLargeIcon(albumArt) // Song image
                .setContentIntent(pendingIntent)
                .setOnlyAlertOnce(true) // Baar baar vibrate na ho
                .setShowWhen(false)

                // Buttons add karna (Order: 0-Prev, 1-Play, 2-Next)
                .addAction(android.R.drawable.ic_media_previous, "Previous", prevPending)
                .addAction(playPauseIcon, "Play/Pause", playPending)
                .addAction(android.R.drawable.ic_media_next, "Next", nextPending)

                // MEDIA STYLE (Buttons dikhane ke liye sabse zaroori)
                .setStyle(new androidx.media.app.NotificationCompat.MediaStyle()
                        .setShowActionsInCompactView(0, 1, 2))

                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();

        startForeground(1, notification);
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }

    @Override
    public void onDestroy() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        super.onDestroy();
    }
}