package com.example.music;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.bumptech.glide.Glide;

import java.util.ArrayList;

public class PlayerActivity extends AppCompatActivity {

    private TextView playerTitle, tvCurrentTime, tvTotalDuration;
    private ImageView songImage;
    private AppCompatButton btnPlay, btnNext, btnPrev;
    private ImageButton btnBack;
    private SeekBar songSeekBar;

    private ArrayList<Song> songList;
    private int position;
    private boolean isPlaying = true;
    private Handler mHandler = new Handler();
    private BroadcastReceiver nextSongReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        // 1. UI Initialization
        playerTitle = findViewById(R.id.playerTitle);
        songImage = findViewById(R.id.songImage);
        tvCurrentTime = findViewById(R.id.tvCurrentTime);
        tvTotalDuration = findViewById(R.id.tvTotalDuration);
        btnPlay = findViewById(R.id.btnPlay);
        btnNext = findViewById(R.id.btnNext);
        btnPrev = findViewById(R.id.btnPrev);
        btnBack = findViewById(R.id.btnBack);
        songSeekBar = findViewById(R.id.songSeekBar);

        // 2. Intent se data lena
        songList = (ArrayList<Song>) getIntent().getSerializableExtra("list");
        position = getIntent().getIntExtra("pos", 0);

        // Gaana start karein
        playSong();
        updateSeekBar();

        // 3. Click Listeners
        btnBack.setOnClickListener(v -> finish());

        btnPlay.setOnClickListener(v -> {
            Intent intent = new Intent(this, MusicService.class);
            if (isPlaying) {
                intent.setAction("PAUSE");
                btnPlay.setText("PLAY");
                isPlaying = false;
            } else {
                intent.setAction("RESUME");
                btnPlay.setText("PAUSE");
                isPlaying = true;
            }
            startService(intent);
        });

        btnNext.setOnClickListener(v -> {
            position = (position + 1) % songList.size();
            playSong();
        });

        btnPrev.setOnClickListener(v -> {
            position = (position > 0) ? position - 1 : songList.size() - 1;
            playSong();
        });

        songSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && MusicService.mediaPlayer != null) {
                    MusicService.mediaPlayer.seekTo(progress);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Auto-next receiver
        nextSongReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                // Jab MusicService se NEXT ka signal aaye toh UI update karo
                position = (position + 1) % songList.size();
                updateUI();
            }
        };
    }

    private void playSong() {
        if (songList == null || songList.isEmpty()) return;

        Song currentSong = songList.get(position);
        updateUI();

        Intent intent = new Intent(this, MusicService.class);
        intent.setAction("PLAY_NEW");
        // Ab hum fileName aur imageName (Strings) bhej rahe hain
        intent.putExtra("fileName", currentSong.getFileName());
        intent.putExtra("title", currentSong.getTitle());
        intent.putExtra("imageName", currentSong.getImageName());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }
    }

    // UI Update karne ke liye alag function (Image aur Title ke liye)
    private void updateUI() {
        Song currentSong = songList.get(position);
        playerTitle.setText(currentSong.getTitle());

        // GLIDE: Assets se image load karna aur Crop issue fix karna
        Glide.with(this)
                .load("file:///android_asset/" + currentSong.getImageName())
                .centerCrop() // Isse image poori frame cover karegi bina khali jagah chhode
                .into(songImage);

        btnPlay.setText("PAUSE");
        isPlaying = true;
    }

    private void updateSeekBar() {
        mHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (MusicService.mediaPlayer != null) {
                    try {
                        int currentPos = MusicService.mediaPlayer.getCurrentPosition();
                        int totalDur = MusicService.mediaPlayer.getDuration();
                        songSeekBar.setMax(totalDur);
                        songSeekBar.setProgress(currentPos);
                        tvCurrentTime.setText(formatTime(currentPos));
                        tvTotalDuration.setText(formatTime(totalDur));
                    } catch (Exception e) {
                        // Media player taiyar nahi hai
                    }
                }
                mHandler.postDelayed(this, 1000);
            }
        }, 1000);
    }

    private String formatTime(int ms) {
        int min = (ms / 1000) / 60;
        int sec = (ms / 1000) % 60;
        return String.format("%02d:%02d", min, sec);
    }

    @Override
    protected void onResume() {
        super.onResume();
        IntentFilter filter = new IntentFilter(MusicService.ACTION_NEXT_SONG);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(nextSongReceiver, filter, Context.RECEIVER_EXPORTED);
        } else {
            registerReceiver(nextSongReceiver, filter);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        try {
            unregisterReceiver(nextSongReceiver);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}