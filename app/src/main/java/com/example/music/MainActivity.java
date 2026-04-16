package com.example.music;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private ListView songListView;
    private ArrayList<Song> songList;
    private int currentPosition = 0;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> songTitles;

    // --- 1. RECEIVER: Notification handle karne ke liye ---
    private final BroadcastReceiver musicReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (MusicService.ACTION_NEXT_SONG.equals(action)) {
                playNext();
            } else if (MusicService.ACTION_PREV_SONG.equals(action)) {
                playPrevious();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Notification Permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
        }

        songListView = findViewById(R.id.songListView);
        songList = new ArrayList<>();
        songTitles = new ArrayList<>();

        // --- DATA LOAD KARNA ---
        loadSongsFromAssets();

        // Stylish ListView Adapter
        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, songTitles) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                try {
                    view.setBackgroundResource(R.drawable.item_background);
                } catch (Exception e) {
                    view.setBackgroundColor(Color.WHITE);
                }
                TextView textView = view.findViewById(android.R.id.text1);
                textView.setTextColor(Color.parseColor("#7B1FA2"));
                textView.setTextSize(18f);
                textView.setGravity(Gravity.CENTER);
                textView.setTypeface(Typeface.SERIF, Typeface.BOLD);
                view.setPadding(20, 50, 20, 50);
                return view;
            }
        };

        songListView.setAdapter(adapter);

        // Click Listener
        songListView.setOnItemClickListener((parent, view, position, id) -> {
            currentPosition = position;
            startMusicService(position);

            Intent intent = new Intent(MainActivity.this, PlayerActivity.class);
            intent.putExtra("list", songList);
            intent.putExtra("pos", position);
            startActivity(intent);
        });

        // Register Receiver
        IntentFilter filter = new IntentFilter();
        filter.addAction(MusicService.ACTION_NEXT_SONG);
        filter.addAction(MusicService.ACTION_PREV_SONG);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(musicReceiver, filter, Context.RECEIVER_EXPORTED);
        } else {
            registerReceiver(musicReceiver, filter);
        }
    }

    private void loadSongsFromAssets() {
        try {
            // YAHAN CHANGE KIYA HAI: "songs.json" ko "songs_data.json" kar diya
            InputStream is = getAssets().open("songs_data.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            String json = new String(buffer, "UTF-8");

            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);

                String title = obj.getString("title");
                String artist = obj.getString("artist");
                String fileName = obj.getString("fileName");
                String imageName = obj.getString("imageName");

                songList.add(new Song(title, artist, fileName, imageName));
                songTitles.add(title + " - " + artist);
            }

            // Adapter ko update karna zaroori hai
            if (adapter != null) {
                adapter.notifyDataSetChanged();
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "JSON Load Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void playNext() {
        if (songList.size() > 0) {
            currentPosition = (currentPosition + 1) % songList.size();
            startMusicService(currentPosition);
        }
    }

    private void playPrevious() {
        if (songList.size() > 0) {
            currentPosition = (currentPosition - 1 + songList.size()) % songList.size();
            startMusicService(currentPosition);
        }
    }

    private void startMusicService(int position) {
        Song currentSong = songList.get(position);
        Intent serviceIntent = new Intent(this, MusicService.class);
        serviceIntent.setAction("PLAY_NEW");
        serviceIntent.putExtra("fileName", currentSong.getFileName());
        serviceIntent.putExtra("imageName", currentSong.getImageName());
        serviceIntent.putExtra("title", currentSong.getTitle());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent);
        } else {
            startService(serviceIntent);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            unregisterReceiver(musicReceiver);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}