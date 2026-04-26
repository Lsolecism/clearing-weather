package com.example.weather.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.example.weather.R;
import com.example.weather.model.MusicData;
import com.example.weather.ui.MusicPlayActivity;
import com.example.weather.util.AudioFocusManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MusicService extends Service {
    private static final String TAG = "MusicService";
    private static final String CHANNEL_ID = "music_service_channel";
    private static final int NOTIFICATION_ID = 1;

    private final IBinder binder = new MusicBinder();
    private MediaPlayer mediaPlayer;
    private AudioFocusManager audioFocusManager;
    
    private List<MusicData> songs = new ArrayList<>();
    private int currentIndex = 0;
    private int playMode = 2; // 默认列表循环
    private boolean isPlaying = false;
    private boolean isPrepared = false;
    
    private PlayStateListener playStateListener;
    
    public static final int MODE_SINGLE_LOOP = 1;   //单曲循环
    public static final int MODE_LIST_LOOP = 2;     //列表循环
    public static final int MODE_RANDOM = 3;        //随机播放

    public interface PlayStateListener {
        void onStart();
        void onPause();
        void onPreparing();
        void onPrepared();
        void onError();
        void onCompletion();
    }

    public class MusicBinder extends Binder {
        public MusicService getService() {
            return MusicService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        audioFocusManager = new com.example.weather.util.AudioFocusManager(this);
        initMediaPlayer();
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        try {
            startForeground(NOTIFICATION_ID, createNotification());
        } catch (Exception e) {
            Log.e(TAG, "启动前台服务失败", e);
        }
        return START_STICKY; // 服务被杀死后自动重启
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    private void initMediaPlayer() {
        mediaPlayer = new MediaPlayer();
        mediaPlayer.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build());

        mediaPlayer.setOnPreparedListener(mp -> {
            isPrepared = true;
            if (playStateListener != null) {
                playStateListener.onPrepared();
            }
        });

        mediaPlayer.setOnCompletionListener(mp -> {
            if (playStateListener != null) {
                playStateListener.onCompletion();
            }
            playNext();
        });

        mediaPlayer.setOnErrorListener((mp, what, extra) -> {
            isPlaying = false;
            isPrepared = false;
            if (playStateListener != null) {
                playStateListener.onError();
                playStateListener.onPause();
            }
            Log.e(TAG, "播放错误: what=" + what + ", extra=" + extra);
            return true;
        });

        audioFocusManager.setOnAudioFocusChangeListener(focusChange -> {
            switch (focusChange) {
                case AudioManager.AUDIOFOCUS_LOSS:
                case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT:
                    // 暂停播放，但不重新请求焦点
                    if (isPrepared && isPlaying && mediaPlayer != null) {
                        try {
                            mediaPlayer.pause();
                            isPlaying = false;
                            if (playStateListener != null) {
                                playStateListener.onPause();
                            }
                            updateNotification();
                        } catch (Exception e) {
                            Log.e(TAG, "暂停播放失败", e);
                        }
                    }
                    break;
                case AudioManager.AUDIOFOCUS_GAIN:
                    // 恢复播放，但不重新请求焦点
                    if (isPrepared && !isPlaying && mediaPlayer != null) {
                        try {
                            mediaPlayer.start();
                            isPlaying = true;
                            if (playStateListener != null) {
                                playStateListener.onStart();
                            }
                            updateNotification();
                        } catch (Exception e) {
                            Log.e(TAG, "恢复播放失败", e);
                        }
                    }
                    break;
            }
        });
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "音乐播放服务",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("用于音乐播放的后台服务");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private Notification createNotification() {
        try {
            Intent notificationIntent = new Intent(this, MusicPlayActivity.class);
            PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, notificationIntent,
                    PendingIntent.FLAG_IMMUTABLE);

            String title = "音乐播放器";
            String content = "正在播放音乐";
            
            if (!songs.isEmpty() && currentIndex < songs.size()) {
                MusicData currentMusic = songs.get(currentIndex);
                if (currentMusic != null) {
                    title = currentMusic.getName();
                    content = currentMusic.getArtist();
                }
            }

            return new NotificationCompat.Builder(this, CHANNEL_ID)
                    .setContentTitle(title)
                    .setContentText(content)
                    .setSmallIcon(R.drawable.music)
                    .setContentIntent(pendingIntent)
                    .setOngoing(true)
                    .build();
        } catch (Exception e) {
            Log.e(TAG, "创建通知失败", e);
            // 返回一个简单的通知
            return new NotificationCompat.Builder(this, CHANNEL_ID)
                    .setContentTitle("音乐播放器")
                    .setContentText("正在播放")
                    .setSmallIcon(R.drawable.music)
                    .setOngoing(true)
                    .build();
        }
    }

    public void setSongs(List<MusicData> songs) {
        if (songs != null) {
            // 如果当前没有歌曲列表，或者歌曲列表完全不同，才重置
            boolean shouldReset = this.songs.isEmpty() || !areSongsEqual(this.songs, songs);
            
            this.songs.clear();
            this.songs.addAll(songs);
            
            if (shouldReset && !songs.isEmpty()) {
                currentIndex = 0;
                prepareCurrentSong();
            }
        }
    }

    // 检查两个歌曲列表是否相同
    private boolean areSongsEqual(List<MusicData> list1, List<MusicData> list2) {
        if (list1.size() != list2.size()) {
            return false;
        }
        
        for (int i = 0; i < list1.size(); i++) {
            MusicData song1 = list1.get(i);
            MusicData song2 = list2.get(i);
            if (!song1.getName().equals(song2.getName()) || 
                !song1.getArtist().equals(song2.getArtist()) ||
                !song1.getPlayUrl().equals(song2.getPlayUrl())) {
                return false;
            }
        }
        return true;
    }

    public void setPlayStateListener(PlayStateListener listener) {
        this.playStateListener = listener;
    }

    public void start() {
        if (isPrepared && !isPlaying && mediaPlayer != null) {
            try {
                audioFocusManager.requestFocus();
                mediaPlayer.start();
                isPlaying = true;
                if (playStateListener != null) {
                    playStateListener.onStart();
                }
                updateNotification();
            } catch (Exception e) {
                Log.e(TAG, "开始播放失败", e);
            }
        }
    }

    public void pause() {
        if (isPrepared && isPlaying && mediaPlayer != null) {
            try {
                audioFocusManager.releaseFocus();
                mediaPlayer.pause();
                isPlaying = false;
                if (playStateListener != null) {
                    playStateListener.onPause();
                }
                updateNotification();
            } catch (Exception e) {
                Log.e(TAG, "暂停播放失败", e);
            }
        }
    }

    public void startOrPause() {
        if (isPlaying) {
            pause();
        } else {
            start();
        }
    }

    public void playNext() {
        if (songs.size() > 1) {
            switch (playMode) {
                case MODE_SINGLE_LOOP:
                    // 单曲循环，不改变索引
                    break;
                case MODE_LIST_LOOP:
                    if (currentIndex == songs.size() - 1) {
                        currentIndex = 0;
                    } else {
                        currentIndex++;
                    }
                    break;
                case MODE_RANDOM:
                    currentIndex = new Random().nextInt(songs.size());
                    break;
            }
        }
        prepareCurrentSong();
    }

    public void playPrevious() {
        if (songs.size() > 1) {
            switch (playMode) {
                case MODE_SINGLE_LOOP:
                    // 单曲循环，不改变索引
                    break;
                case MODE_LIST_LOOP:
                    if (currentIndex == 0) {
                        currentIndex = songs.size() - 1;
                    } else {
                        currentIndex--;
                    }
                    break;
                case MODE_RANDOM:
                    currentIndex = new Random().nextInt(songs.size());
                    break;
            }
        }
        prepareCurrentSong();
    }

    public void setPlaySongByPosition(int position) {
        if (position >= 0 && position < songs.size() && position != currentIndex) {
            currentIndex = position;
            prepareCurrentSong();
        }
    }

    private void prepareCurrentSong() {
        if (songs.isEmpty() || currentIndex < 0 || currentIndex >= songs.size()) {
            return;
        }

        isPrepared = false;
        isPlaying = false;
        
        if (playStateListener != null) {
            playStateListener.onPreparing();
        }

        try {
            mediaPlayer.reset();
            MusicData currentMusic = songs.get(currentIndex);
            
            if (currentMusic.isLocal()) {
                mediaPlayer.setDataSource(currentMusic.getLocalPath());
            } else {
                mediaPlayer.setDataSource(currentMusic.getPlayUrl());
            }
            
            mediaPlayer.prepareAsync();
        } catch (IOException e) {
            Log.e(TAG, "设置数据源失败", e);
            if (playStateListener != null) {
                playStateListener.onError();
            }
        }
    }

    public void seekTo(int position) {
        if (isPrepared) {
            mediaPlayer.seekTo(position);
        }
    }

    public void setPlayMode(int mode) {
        this.playMode = mode;
    }

    public int getPlayMode() {
        return playMode;
    }

    public boolean isPlaying() {
        return isPlaying;
    }

    public boolean isPrepared() {
        return isPrepared;
    }

    public int getCurrentPosition() {
        if (isPlaying && isPrepared) {
            return mediaPlayer.getCurrentPosition();
        }
        return 0;
    }

    public int getDuration() {
        if (isPrepared) {
            return mediaPlayer.getDuration();
        }
        return 0;
    }

    public MusicData getCurrentMusicData() {
        if (!songs.isEmpty() && currentIndex < songs.size()) {
            return songs.get(currentIndex);
        }
        return null;
    }

    public List<MusicData> getAllSongs() {
        return new ArrayList<>(songs);
    }

    private void updateNotification() {
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.notify(NOTIFICATION_ID, createNotification());
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            if (isPlaying) {
                audioFocusManager.releaseFocus();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    public void addSong(MusicData musicData) {
        // 检查是否已存在相同ID的歌曲
        boolean exists = false;
        for (MusicData existingSong : songs) {
            if (existingSong.getId().equals(musicData.getId())) {
                exists = true;
                break;
            }
        }
        
        if (!exists) {
            songs.add(musicData);
            updateNotification();
        }
    }

    public void removeSong(int position) {
        if (position >= 0 && position < songs.size()) {
            if (position == currentIndex) {
                // 如果删除当前播放的歌曲，顺序播放下一首歌
                pause();
                playNext();
                songs.remove(position);
                if (currentIndex >= position) {
                    currentIndex--;
                }
            } else if (position < currentIndex) {
                // 先删除的歌位置靠上，当前索引减1
                currentIndex--;
                songs.remove(position);
            } else {
                songs.remove(position);
            }
            updateNotification();
        }
    }

    public void addAllSongs(List<MusicData> list) {
        pause();
        songs.clear();
        songs.addAll(list);
        currentIndex = 0;
        if (!songs.isEmpty()) {
            prepareCurrentSong();
        }
        updateNotification();
    }
} 