package com.example.weather.util;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Build;

import androidx.annotation.NonNull;

public class AudioFocusManager implements AudioManager.OnAudioFocusChangeListener {

    private final AudioManager mAudioManager;
    private AudioFocusRequest mAudioFocusRequest;
    private AudioAttributes mAudioAttributes;       //音频属性

    private OnAudioFocusChangeListener mOnAudioFocusChangeListener;


    public AudioFocusManager(@NonNull Context context) {
        //获取系统服务
        mAudioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
    }

    @Override
    public void onAudioFocusChange(int focusChange) {
        //将focusChange通过自定义的接口传递出去
        if (mOnAudioFocusChangeListener != null) {
            mOnAudioFocusChangeListener.onAudioFocusChange(focusChange);
        }
    }

    public void requestFocus() {
        //请求音频焦点
        if (mAudioFocusRequest == null) {
            if (mAudioAttributes == null) {
                mAudioAttributes = new AudioAttributes.Builder()
                        //用途 媒体
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        //内容类型 音乐
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build();
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                mAudioFocusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                        .setAudioAttributes(mAudioAttributes)
                        .setAcceptsDelayedFocusGain(true)
                        .setOnAudioFocusChangeListener(this)
                        .build();
            }
        }
        //发起请求，获取结果码
        int result = 0;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            result = mAudioManager.requestAudioFocus(mAudioFocusRequest);
        } else {
            result = mAudioManager.requestAudioFocus(this, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
        }
        // 只有在请求失败时才触发回调，避免无限递归
        if (result != AudioManager.AUDIOFOCUS_REQUEST_GRANTED && mOnAudioFocusChangeListener != null) {
            mOnAudioFocusChangeListener.onAudioFocusChange(result);
        }
    }

    public void releaseFocus() {
        //释放音频焦点
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            mAudioManager.abandonAudioFocusRequest(mAudioFocusRequest);
        } else {
            mAudioManager.abandonAudioFocus(this);
        }
        if (mOnAudioFocusChangeListener != null)
            mOnAudioFocusChangeListener.onAudioFocusChange(AudioManager.AUDIOFOCUS_LOSS);
    }

    public interface OnAudioFocusChangeListener {
        void onAudioFocusChange(int focusChange);
    }

    public void setOnAudioFocusChangeListener(OnAudioFocusChangeListener l) {
        this.mOnAudioFocusChangeListener = l;
    }
}
