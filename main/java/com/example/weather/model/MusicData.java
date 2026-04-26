package com.example.weather.model;

import androidx.annotation.NonNull;

//封装歌曲有用的信息
public class MusicData {
    private String name;    //歌曲名字
    private String id;      //歌曲id
    private String picUrl;  //专辑url
    private String artist;  //歌手
    private String playUrl; //播放链接
    private String localPath; //本地文件路径
    private boolean isLocal; //是否为本地文件

    @NonNull
    @Override
    public String toString() {
        return "MusicData{" +
                "name='" + name + '\'' +
                ", id='" + id + '\'' +
                ", picUrl='" + picUrl + '\'' +
                ", artist='" + artist + '\'' +
                ", playUrl='" + playUrl + '\'' +
                ", localPath='" + localPath + '\'' +
                ", isLocal=" + isLocal +
                '}';
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPicUrl() {
        return picUrl;
    }

    public void setPicUrl(String picUrl) {
        this.picUrl = picUrl;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public void setPlayUrl(String playUrl) {
        this.playUrl = playUrl;
    }

    public String getPlayUrl() {
        return playUrl;
    }

    public String getLocalPath() {
        return localPath;
    }

    public void setLocalPath(String localPath) {
        this.localPath = localPath;
    }

    public boolean isLocal() {
        return isLocal;
    }

    public void setLocal(boolean local) {
        isLocal = local;
    }
}
