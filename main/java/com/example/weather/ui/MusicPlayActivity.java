package com.example.weather.ui;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.weather.R;
import com.example.weather.model.MusicData;
import com.example.weather.service.MusicService;

import java.util.ArrayList;
import java.util.List;


public class MusicPlayActivity extends BaseActivity {
    private static final int CODE_REQUEST_PERMISSION = 1;

    private Toolbar tb_main;                    //工具栏
    private ImageView iv_mp3_pic;               //专辑图片
    private TextView tx_mp3_song_name;          //歌曲名字
    private TextView tx_mp3_artist;             //歌手名字
    private SeekBar sk_mp3;                     //拖动条
    private TextView tx_mp3_current_time;       //当前播放进度显示
    private TextView tx_mp3_total_time;         //总时间显示
    private ImageButton ib_mp3_loop_mode;       //循环模式按钮
    private ImageButton ib_mp3_previous;        //上一首按钮
    private ImageButton ib_mp3_start_pause;     //开始或暂停按钮
    private ImageButton ib_mp3_next;            //下一首按钮
    private ImageButton ib_mp3_songs_list;      //歌曲列表按钮

    private List<MusicData> songs;          //歌曲列表
    private MusicService musicService;      //音乐服务
    private ObjectAnimator animator;        //动画

    private boolean isPlaying = false;      //是否正在播放
    private boolean goThread = true;        //是否循环
    private boolean isAnimation = true;     //是否需要开启动画
    private long lastActionTime = 0;        //上次按下返回的时间
    private int playMode = MusicService.MODE_LIST_LOOP;//循环模式

    private ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            try {
                MusicService.MusicBinder binder = (MusicService.MusicBinder) service;
                musicService = binder.getService();
                if (musicService != null) {
                    // 设置播放状态监听器
                    musicService.setPlayStateListener(new MusicService.PlayStateListener() {
                        @SuppressLint("UseCompatLoadingForDrawables")
                        @Override
                        public void onStart() {
                            //开始播放
                            isPlaying = true;
                            if (isAnimation && animator != null)
                                animator.resume();
                            ib_mp3_start_pause.setBackground(getDrawable(R.drawable.pause));
                        }

                        @SuppressLint("UseCompatLoadingForDrawables")
                        @Override
                        public void onPause() {
                            //暂停
                            isPlaying = false;
                            if (animator != null) {
                                animator.pause();
                            }
                            ib_mp3_start_pause.setBackground(getDrawable(R.drawable.start));
                        }

                        @Override
                        public void onPreparing() {
                            //准备中
                            setDisplayDataWithoutPrepared();
                        }

                        @Override
                        public void onPrepared() {
                            //准备好
                            setDisplayDataWithPrepared();
                            if (musicService != null && musicService.isPrepared())
                                musicService.start();
                        }

                        @Override
                        public void onError() {
                            //出错
                            Toast.makeText(MusicPlayActivity.this, "播放失败，可能是VIP歌曲", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onCompletion() {
                            //播放完毕
                            if (musicService != null) {
                                musicService.playNext();
                            }
                        }
                    });
                    
                    // 设置歌曲列表（只在服务中没有歌曲时才设置）
                    if (musicService.getAllSongs().isEmpty()) {
                        musicService.setSongs(songs);
                    } else {
                        // 如果服务中已有歌曲，同步当前状态
                        updateUIFromService();
                        // 更新本地的歌曲列表以匹配服务中的列表
                        songs.clear();
                        songs.addAll(musicService.getAllSongs());
                    }
                }
            } catch (Exception e) {
                Log.e("MusicPlayActivity", "服务连接失败", e);
                Toast.makeText(MusicPlayActivity.this, "音乐服务连接失败", Toast.LENGTH_SHORT).show();
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            musicService = null;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_music_play);
        requestNotificationPermission();
        initVIew();
        init();
        bindMusicService();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CODE_REQUEST_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // 权限获取成功，可以继续
                Log.d("MusicPlayActivity", "权限获取成功");
            } else {
                // 权限被拒绝，但仍然可以继续，只是可能无法显示通知
                Log.w("MusicPlayActivity", "权限被拒绝");
                Toast.makeText(this, "通知权限被拒绝，可能无法显示播放通知", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void init() {
        initData();
        viewConfig();
    }

    private void bindMusicService() {
        try {
            Intent intent = new Intent(this, MusicService.class);
            startService(intent);
            bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
        } catch (Exception e) {
            Log.e("MusicPlayActivity", "绑定服务失败", e);
            Toast.makeText(this, "启动音乐服务失败", Toast.LENGTH_SHORT).show();
        }
    }

    private void unbindMusicService() {
        try {
            if (serviceConnection != null) {
                unbindService(serviceConnection);
            }
        } catch (Exception e) {
            Log.e("MusicPlayActivity", "解绑服务失败", e);
        }
    }

    private void initVIew() {
        tb_main = findViewById(R.id.tb_main);
        iv_mp3_pic = findViewById(R.id.iv_mp3_pic);
        tx_mp3_song_name = findViewById(R.id.tx_mp3_song_name);
        tx_mp3_artist = findViewById(R.id.tx_mp3_artist);
        sk_mp3 = findViewById(R.id.sk_mp3);
        tx_mp3_current_time = findViewById(R.id.tx_mp3_current_time);
        tx_mp3_total_time = findViewById(R.id.tx_mp3_total_time);
        ib_mp3_loop_mode = findViewById(R.id.ib_mp3_loop_mode);
        ib_mp3_previous = findViewById(R.id.ib_mp3_previous);
        ib_mp3_start_pause = findViewById(R.id.ib_mp3_start_pause);
        ib_mp3_next = findViewById(R.id.ib_mp3_next);
        ib_mp3_songs_list = findViewById(R.id.ib_mp3_songs_list);

        animator = ObjectAnimator.ofFloat(iv_mp3_pic, "rotation", 0.0f, 360.0f);
        animator.setDuration(16 * 1000);
        animator.setRepeatCount(Animation.INFINITE);        //无限循环
        animator.setRepeatMode(ObjectAnimator.RESTART);     //循环模式
        animator.setInterpolator(new LinearInterpolator()); //匀速
    }

    private void initData() {
        //默认歌曲
        songs = new ArrayList<>();
        MusicData data1 = new MusicData();
        data1.setId("1");
        data1.setArtist("ヨルシカ");
        data1.setPicUrl("https://sealand.oss-cn-beijing.aliyuncs.com/%E5%8F%88%E4%B8%89%E9%83%8E-%E3%83%A8%E3%83%AB%E3%82%B7%E3%82%AB%20%28Yorushika%291749556361609.jpg");
        data1.setName("又三郎");
        data1.setPlayUrl("https://sealand.oss-cn-beijing.aliyuncs.com/%E3%83%A8%E3%83%AB%E3%82%B7%E3%82%AB%20-%20%E5%8F%88%E4%B8%89%E9%83%8E.mp3");

        MusicData data2 = new MusicData();
        data2.setId("2");
        data2.setArtist("Aimer");
        data2.setPicUrl("https://sealand.oss-cn-beijing.aliyuncs.com/%E8%9D%B6%E3%80%85%E7%B5%90%E3%81%B3%20%28%E8%9D%B4%E8%9D%B6%E7%BB%93%29-Aimer%20%28%E3%82%A8%E3%83%A1%291749556448470.jpg");
        data2.setName("蝶々結び");
        data2.setPlayUrl("https://sealand.oss-cn-beijing.aliyuncs.com/Aimer%20-%20%E8%9D%B6%E3%80%85%E7%B5%90%E3%81%B3%20%28%E8%9D%B4%E8%9D%B6%E7%BB%93%29.mp3");

        songs.add(data1);
        songs.add(data2);
    }

    //设置监听器等
    private void viewConfig() {
        setSupportActionBar(tb_main);
        
        sk_mp3.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                //显示拖动的位置
                tx_mp3_current_time.setText(getMinAndSec(progress));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                //触摸到，暂停播放
                if (isPlaying && musicService != null)
                    musicService.pause();
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                //松开，开始播放
                if (!isPlaying && musicService != null) {
                    musicService.start();
                    musicService.seekTo(seekBar.getProgress());
                }
            }
        });

        new Thread(() -> {
            while (goThread) {
                if (isPlaying && musicService != null) {
                    //把当前的播放进度设置到seekBar上
                    sk_mp3.setProgress(musicService.getCurrentPosition());
                }
                //歇0.5s
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }).start();

        ib_mp3_start_pause.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //开始或暂停按钮
                if (musicService != null) {
                    musicService.startOrPause();
                }
            }
        });
        ib_mp3_next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //下一首按钮
                if (musicService != null) {
                    musicService.playNext();
                }
            }
        });
        ib_mp3_previous.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //上一首按钮
                if (musicService != null) {
                    musicService.playPrevious();
                }
            }
        });
        ib_mp3_loop_mode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //播放模式按钮
                if (musicService != null) {
                    //现根据当前模式设置点击后的图片和变更后的模式
                    //最后在将playMode和播放器的mode同步
                    switch (playMode) {
                        case MusicService.MODE_LIST_LOOP:
                            musicService.setPlayMode(MusicService.MODE_SINGLE_LOOP);
                            ib_mp3_loop_mode.setBackground(getDrawable(R.drawable.signle_loop));
                            break;
                        case MusicService.MODE_SINGLE_LOOP:
                            musicService.setPlayMode(MusicService.MODE_RANDOM);
                            ib_mp3_loop_mode.setBackground(getDrawable(R.drawable.random));
                            break;
                        case MusicService.MODE_RANDOM:
                            musicService.setPlayMode(MusicService.MODE_LIST_LOOP);
                            ib_mp3_loop_mode.setBackground(getDrawable(R.drawable.list_loop));
                            break;
                    }
                    playMode = musicService.getPlayMode();
                }
            }
        });
        ib_mp3_songs_list.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //歌单列表，打开新的活动
                startActivity(new Intent(MusicPlayActivity.this
                        , MusicListActivity.class));
            }
        });
    }


    @Override
    protected void onStop() {
        super.onStop();
        // 暂停动画但不影响音乐播放
        if (animator != null) {
            animator.pause();
        }
        isAnimation = false;
        // 不解绑服务，保持音乐继续播放
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        // 恢复动画状态
        isAnimation = true;
        if (musicService != null) {
            // 同步当前播放状态
            isPlaying = musicService.isPlaying();
            if (isPlaying && animator != null) {
                animator.resume();
            }
            // 更新UI显示
            updateUIFromService();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 释放资源
        goThread = false;
        if (animator != null) {
            animator.cancel();
        }
        unbindMusicService();
    }

    // 从服务同步UI状态
    private void updateUIFromService() {
        if (musicService != null) {
            // 更新播放状态
            isPlaying = musicService.isPlaying();
            
            // 更新播放按钮图标
            if (isPlaying) {
                ib_mp3_start_pause.setBackground(getDrawable(R.drawable.pause));
                if (animator != null) {
                    animator.resume();
                }
            } else {
                ib_mp3_start_pause.setBackground(getDrawable(R.drawable.start));
                if (animator != null) {
                    animator.pause();
                }
            }
            
            // 更新播放模式
            playMode = musicService.getPlayMode();
            updatePlayModeIcon();
            
            // 更新当前歌曲信息
            if (musicService.getCurrentMusicData() != null) {
                setDisplayDataWithoutPrepared();
                if (musicService.isPrepared()) {
                    setDisplayDataWithPrepared();
                }
            }
        }
    }

    // 更新播放模式图标
    private void updatePlayModeIcon() {
        switch (playMode) {
            case MusicService.MODE_SINGLE_LOOP:
                ib_mp3_loop_mode.setBackground(getDrawable(R.drawable.signle_loop));
                break;
            case MusicService.MODE_RANDOM:
                ib_mp3_loop_mode.setBackground(getDrawable(R.drawable.random));
                break;
            case MusicService.MODE_LIST_LOOP:
            default:
                ib_mp3_loop_mode.setBackground(getDrawable(R.drawable.list_loop));
                break;
        }
    }

    private void setDisplayDataWithoutPrepared() {
        // 避免Activity已销毁时还加载图片
        if (isFinishing() || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && isDestroyed())) {
            return;
        }
        //设置一些不需要播放器准备好就可以显示的
        //专题图片、歌手、歌曲名
        //调用start（）使动画重新开始
        if (musicService != null && musicService.getCurrentMusicData() != null) {
            MusicData currentMusic = musicService.getCurrentMusicData();
            tx_mp3_song_name.setText(currentMusic.getName());
            tx_mp3_artist.setText(currentMusic.getArtist());
            
            // 根据是否为本地音乐设置不同的图片
            if (currentMusic.isLocal() || currentMusic.getPicUrl().isEmpty()) {
                // 本地音乐或没有专辑图片时使用默认图片
                iv_mp3_pic.setImageResource(R.drawable.music);
            } else {
                // 网络音乐使用Glide加载图片
                Glide.with(this)
                        .load(currentMusic.getPicUrl())
                        .circleCrop()
                        .into(iv_mp3_pic);
            }
        }
        
        tx_mp3_total_time.setText(getMinAndSec(0));
        tx_mp3_current_time.setText(getMinAndSec(0));
        sk_mp3.setProgress(0);
        animator.start();
    }

    private void setDisplayDataWithPrepared() {
        //设置需要播放器准备好才可以显示的内容
        //歌曲时长
        if (musicService != null) {
            tx_mp3_total_time.setText(getMinAndSec(musicService.getDuration()));
            sk_mp3.setMax(musicService.getDuration());
        }
    }


    //将int类型的ms值 转换为mm：ss形式的字符串
    public String getMinAndSec(int data) {
        data /= 1000;
        String m = "" + data / 60;
        String s = data % 60 < 10 ? ("" + 0 + data % 60) : "" + data % 60;
        return m + ":" + s;
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) 
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, 
                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, 
                        CODE_REQUEST_PERMISSION);
            }
        }
    }
}