package com.example.weather.ui;

import android.Manifest;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.IBinder;
import android.provider.MediaStore;
import android.widget.ImageButton;
import android.widget.Toast;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.weather.Data.MusicDBHelper;
import com.example.weather.R;
import com.example.weather.model.MusicData;
import com.example.weather.service.MusicService;
import com.example.weather.util.RecyclerViewAdapter;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MusicListActivity extends BaseActivity {
    private static final int PERMISSION_REQUEST_CODE = 1001;
    private static final int PICK_MUSIC_REQUEST_CODE = 1002;
    
    // 默认歌曲的ID，这些歌曲不能被删除
    private static final String DEFAULT_SONG_1_ID = "1";
    private static final String DEFAULT_SONG_2_ID = "2";

    RecyclerView rc_songs_list;
    ImageButton btn_add_local_music;

    MusicService musicService;
    RecyclerViewAdapter adapter;
    List<MusicData> songs;
    
    // 数据库相关
    private MusicDBHelper musicDBHelper;
    private String currentUsername;
    private SharedPreferences sharedPreferences;

    private ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            MusicService.MusicBinder binder = (MusicService.MusicBinder) service;
            musicService = binder.getService();
            
            // 从数据库加载用户的网络歌曲（如果播放列表只有默认歌曲）
            loadUserMusicFromDatabase();
            
            // 获取当前播放列表并更新UI
            songs = musicService.getAllSongs();
            adapter.setData(songs);
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            musicService = null;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_songs_list);
        
        // 初始化数据库和用户信息
        initDatabase();
        
        init();
        bindMusicService();
    }

    private void initDatabase() {
        // 初始化数据库帮助类
        musicDBHelper = new MusicDBHelper(this);
        
        // 获取当前用户名
        sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        currentUsername = sharedPreferences.getString("current_username", "");
        
        if (currentUsername.isEmpty()) {
            Toast.makeText(this, "用户信息获取失败", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 从数据库加载用户的网络歌曲到播放服务
     */
    private void loadUserMusicFromDatabase() {
        if (currentUsername.isEmpty() || musicService == null) {
            return;
        }
        
        try {
            // 获取当前播放列表
            List<MusicData> currentSongs = musicService.getAllSongs();
            
            // 获取用户的网络音乐
            List<MusicData> onlineMusic = musicDBHelper.getUserOnlineMusic(currentUsername);
            
            // 检查哪些网络歌曲还没有在播放列表中
            List<MusicData> songsToAdd = new ArrayList<>();
            for (MusicData dbMusic : onlineMusic) {
                boolean exists = false;
                for (MusicData currentMusic : currentSongs) {
                    if (dbMusic.getId().equals(currentMusic.getId())) {
                        exists = true;
                        break;
                    }
                }
                if (!exists) {
                    songsToAdd.add(dbMusic);
                }
            }
            
            // 只添加不存在的歌曲
            for (MusicData musicData : songsToAdd) {
                musicService.addSong(musicData);
            }
            
            if (!songsToAdd.isEmpty()) {
                Toast.makeText(this, "已加载 " + songsToAdd.size() + " 首网络歌曲", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "加载网络歌曲失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 检查是否为默认歌曲
     * @param musicId 音乐ID
     * @return 是否为默认歌曲
     */
    private boolean isDefaultSong(String musicId) {
        return DEFAULT_SONG_1_ID.equals(musicId) || DEFAULT_SONG_2_ID.equals(musicId);
    }

    private void init() {
        adapter = new RecyclerViewAdapter();
        initView();
    }

    private void bindMusicService() {
        Intent intent = new Intent(this, MusicService.class);
        bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
    }

    private void unbindMusicService() {
        if (serviceConnection != null) {
            unbindService(serviceConnection);
        }
    }

    private void initView() {
        rc_songs_list = findViewById(R.id.rc_songs_list);
        btn_add_local_music = findViewById(R.id.btn_add_local_music);
        
        rc_songs_list.setLayoutManager(new LinearLayoutManager(this));
        rc_songs_list.setAdapter(adapter);
        
        adapter.setItemViewClickListener(new RecyclerViewAdapter.OnItemViewClickListener() {
            @Override
            public void onClick(int position) {
                //单击播放指定歌曲
                if (musicService != null) {
                    musicService.setPlaySongByPosition(position);
                }
            }

            @Override
            public void onLongClick(int position) {
                //长按删除歌曲，如果不止有一首歌
                if (songs.size() > 1) {
                    if (musicService != null) {
                        MusicData removedMusic = songs.get(position);
                        
                        // 检查是否为默认歌曲
                        if (isDefaultSong(removedMusic.getId())) {
                            Toast.makeText(MusicListActivity.this, "默认歌曲不能删除", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        
                        musicService.removeSong(position);
                        adapter.removeItemView(position);
                        
                        // 如果是网络歌曲，从数据库中也删除
                        if (!removedMusic.isLocal() && !currentUsername.isEmpty()) {
                            musicDBHelper.deleteMusic(currentUsername, removedMusic.getId());
                        }
                        
                        // 刷新列表
                        songs = musicService.getAllSongs();
                    }
                } else {
                    Toast.makeText(MusicListActivity.this, "只剩一个了", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // 添加本地音乐按钮点击事件
        btn_add_local_music.setOnClickListener(v -> {
            showAddMusicDialog();
        });
    }

    private void showAddMusicDialog() {
        final CharSequence[] options = {"从本地添加", "从 URL 添加", "取消"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("添加音乐");
        builder.setItems(options, (dialog, item) -> {
            if (options[item].equals("从本地添加")) {
                if (checkPermission()) {
                    pickLocalMusic();
                } else {
                    requestPermission();
                }
            } else if (options[item].equals("从 URL 添加")) {
                showAddMusicUrlDialog();
            } else if (options[item].equals("取消")) {
                dialog.dismiss();
            }
        });
        builder.show();
    }

    private void showAddMusicUrlDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_music_url, null);
        builder.setView(dialogView);

        final EditText etSongName = dialogView.findViewById(R.id.et_song_name);
        final EditText etArtistName = dialogView.findViewById(R.id.et_artist_name);
        final EditText etSongUrl = dialogView.findViewById(R.id.et_song_url);
        final EditText etCoverUrl = dialogView.findViewById(R.id.et_cover_url);

        builder.setTitle("从 URL 添加音乐")
                .setPositiveButton("添加", (dialog, which) -> {
                    String songName = etSongName.getText().toString().trim();
                    String artistName = etArtistName.getText().toString().trim();
                    String songUrl = etSongUrl.getText().toString().trim();
                    String coverUrl = etCoverUrl.getText().toString().trim();

                    if (songName.isEmpty() || artistName.isEmpty() || songUrl.isEmpty()) {
                        Toast.makeText(MusicListActivity.this, "歌曲名、作者和歌曲URL不能为空", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (currentUsername.isEmpty()) {
                        Toast.makeText(MusicListActivity.this, "用户信息获取失败", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    MusicData musicData = new MusicData();
                    musicData.setId(String.valueOf(System.currentTimeMillis())); // 使用时间戳作为ID
                    musicData.setName(songName);
                    musicData.setArtist(artistName);
                    musicData.setPlayUrl(songUrl);
                    musicData.setPicUrl(coverUrl);
                    musicData.setLocal(false);

                    // 保存到数据库
                    boolean savedToDB = musicDBHelper.addMusic(currentUsername, musicData);
                    if (!savedToDB) {
                        Toast.makeText(MusicListActivity.this, "该歌曲已存在", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // 添加到播放服务
                    if (musicService != null) {
                        musicService.addSong(musicData);
                        Toast.makeText(MusicListActivity.this, "已添加: " + songName, Toast.LENGTH_SHORT).show();
                        // 刷新列表
                        songs = musicService.getAllSongs();
                        adapter.setData(songs);
                    }
                })
                .setNegativeButton("取消", (dialog, which) -> dialog.dismiss());
        
        builder.create().show();
    }

    private boolean checkPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) 
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermission() {
        ActivityCompat.requestPermissions(this, 
                new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 
                PERMISSION_REQUEST_CODE);
    }

    private void pickLocalMusic() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("audio/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false); // 一次只能选择一个文件
        startActivityForResult(Intent.createChooser(intent, "选择音乐文件"), PICK_MUSIC_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                pickLocalMusic();
            } else {
                Toast.makeText(this, "需要存储权限才能选择本地音乐", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_MUSIC_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                addLocalMusic(uri);
            }
        }
    }

    private void addLocalMusic(Uri uri) {
        try {
            // 获取文件路径
            String path = getPathFromUri(uri);
            if (path != null) {
                // 检查文件是否存在
                File file = new File(path);
                if (!file.exists()) {
                    Toast.makeText(this, "文件不存在或无法访问", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                // 获取文件名作为歌曲名
                String fileName = file.getName();
                if (fileName.lastIndexOf('.') == -1) {
                    Toast.makeText(this, "不支持的文件格式", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                String name = fileName.substring(0, fileName.lastIndexOf('.'));
                
                // 检查是否已经添加过相同的文件
                for (MusicData existingMusic : songs) {
                    if (existingMusic.isLocal() && existingMusic.getLocalPath().equals(path)) {
                        Toast.makeText(this, "该音乐文件已存在", Toast.LENGTH_SHORT).show();
                        return;
                    }
                }
                
                // 创建MusicData对象
                MusicData musicData = new MusicData();
                musicData.setId(String.valueOf(System.currentTimeMillis())); // 使用时间戳作为ID
                musicData.setName(name);
                musicData.setArtist("本地音乐");
                musicData.setPicUrl(""); // 本地音乐没有专辑图片
                musicData.setLocalPath(path);
                musicData.setLocal(true);
                
                // 添加到播放列表
                if (musicService != null) {
                    musicService.addSong(musicData);
                    Toast.makeText(this, "已添加: " + name, Toast.LENGTH_SHORT).show();
                    // 刷新列表
                    songs = musicService.getAllSongs();
                    adapter.setData(songs);
                }
            } else {
                Toast.makeText(this, "无法获取文件路径", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "添加失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private String getPathFromUri(Uri uri) {
        String[] projection = {MediaStore.Audio.Media.DATA};
        Cursor cursor = getContentResolver().query(uri, projection, null, null, null);
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA);
                    return cursor.getString(columnIndex);
                }
            } finally {
                cursor.close();
            }
        }
        return null;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unbindMusicService();
        
        // 关闭数据库连接
        if (musicDBHelper != null) {
            musicDBHelper.close();
        }
    }
}