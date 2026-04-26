package com.example.weather.ui;


import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.weather.Adapter.FutureAdapter;
import com.example.weather.Adapter.NowAdapter;
import com.example.weather.Bean.FutureBean;
import com.example.weather.Bean.NowBean;
import com.example.weather.Data.CalendarDBHelper;
import com.example.weather.R;
import com.example.weather.model.MusicData;
import com.example.weather.service.MusicService;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // 声明控件
    private TextView cityTextView;
    private TextView tem;
    private ImageView weaImg;
    private TextView wea;
    private TextView humidity;
    private TextView win;
    private TextView winSpeed;
    private RecyclerView rvNow;
    private ImageView imgAdd;
    private RecyclerView futuer;
    private ImageView tvMusic;
    private ImageView tvDate;
    private ImageView tvProfile;
    private TextView chuanyi;
    private TextView daisan;
    private TextView ganmao;
    private TextView chenlian;
    private TextView ziwaixian;
    private TextView liangshai;
    private TextView xiche;
    private TextView lvyou;
    private TextView diaoyu;
    private TextView kouzhaoTextView;
    private TextView yundongTextView;
    private TextView jinghuaqiTextView;
    private String city;
    private String ip;
    
    // 音乐服务相关
    private MusicService musicService;
    private boolean isMusicServiceBound = false;
    private List<MusicData> weatherMusicList;
    
    private SharedPreferences sharedPreferences;
    private String currentUsername;
    
    private ServiceConnection musicServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            MusicService.MusicBinder binder = (MusicService.MusicBinder) service;
            musicService = binder.getService();
            isMusicServiceBound = true;
            
            // 初始化天气音乐列表
            initWeatherMusicList();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            musicService = null;
            isMusicServiceBound = false;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        // 初始化SharedPreferences和当前用户名
        sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        currentUsername = sharedPreferences.getString("current_username", "");
        
        initView(); // 初始化控件
        check();
        addCity();//添加城市
        
        // 绑定音乐服务
        bindMusicService();
        
        String currentCity = cityTextView.getText().toString();
        Log.d("WeatherDebug", "当前城市: " + currentCity);
        
        if (currentCity.equals("当前位置")) {
            Log.d("WeatherDebug", "使用IP定位获取天气");
            nowWeather(true);  //获取当前天气
            futureWeather(true);//获取未来7天天气
        }
        else{
            Log.d("WeatherDebug", "使用城市名称获取天气: " + currentCity);
            nowWeather(false);  //获取当前天气
            futureWeather(false);//获取未来7天天气
        }
        tvMusic.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this,MusicPlayActivity.class);
            startActivity(intent);
        });

        tvDate.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this,DateActivity.class);
            startActivity(intent);
        });

        tvProfile.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
            startActivity(intent);
        });
        
        checkAndNotifyEvents();
    }

    private void checkAndNotifyEvents() {
        CalendarDBHelper dbHelper = new CalendarDBHelper(this);
        java.util.Calendar c = java.util.Calendar.getInstance();
        int year = c.get(java.util.Calendar.YEAR);
        int month = c.get(java.util.Calendar.MONTH) + 1;
        int day = c.get(java.util.Calendar.DAY_OF_MONTH);

        com.haibin.calendarview.Calendar event = dbHelper.getEventForDate(year, month, day, currentUsername);

        if (event != null) {
            showNotification("今日日程提醒", event.getScheme());
        }
    }

    private void showNotification(String title, String content) {
        NotificationManager notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        String channelId = "event_notification_channel";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "Event Notifications", NotificationManager.IMPORTANCE_DEFAULT);
            notificationManager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.mipmap.ic_launcher) // an icon is required
                .setContentTitle(title)
                .setContentText(content)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        notificationManager.notify(1, builder.build());
    }

    // 查询城市
    private void check() {
        // 获取传递过来的城市信息
        String selectedCity = getIntent().getStringExtra("selected_city");

        // 判断选中城市信息是否存在，并去掉结尾的"市"或"区"
        if (selectedCity != null && (selectedCity.endsWith("市") || selectedCity.endsWith("区"))) {
            selectedCity = selectedCity.substring(0, selectedCity.length() - 1);
        } else if (city != null && (city.endsWith("市") || city.endsWith("区"))) {
            city = city.substring(0, city.length() - 1);
        }

        // 在activity中的逻辑中进行判断并设置默认城市
        if (selectedCity == null) {
            selectedCity = "当前位置"; // 设置默认城市为当前位置
        }

        // 将城市信息显示在TextView中
        cityTextView.setText(selectedCity);
        
        // 保存当前城市到SharedPreferences，供日记页面使用
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("current_city", selectedCity);
        editor.apply();
    }

    // 修改添加城市
    private void addCity() {
        imgAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, CityActivity.class);
                startActivity(intent);
            }
        });
    }

    // 获取当天实时天气
    private void nowWeather(Boolean useIP) {
        String cityName = cityTextView.getText().toString(); // 获取城市名称
        RequestQueue queue = Volley.newRequestQueue(MainActivity.this); // 创建请求队列

        if(useIP) {
            // 先获取IP地址
            String ipUrl = "http://ip-api.com/json/";
            JsonObjectRequest ipRequest = new JsonObjectRequest(Request.Method.GET, ipUrl, null,
                    new Response.Listener<JSONObject>(){
                        @Override
                        public void onResponse(JSONObject response){
                            try {
                                String ipAddress = response.getString("query");
                                ip = ipAddress;
                                // 获取到IP后，请求天气数据
                                String weatherUrl = "http://v1.yiketianqi.com/api?unescape=1&version=v62&appid=67576641&appsecret=RCo4zeu4&ip=" + ipAddress;
                                requestWeatherData(queue, weatherUrl);
                            } catch (JSONException e) {
                                e.printStackTrace();
                                // IP获取失败，使用默认城市
                                String defaultUrl = "http://v1.yiketianqi.com/api?unescape=1&version=v62&appid=67576641&appsecret=RCo4zeu4&city=北京";
                                requestWeatherData(queue, defaultUrl);
                            }
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            error.printStackTrace();
                            // IP获取失败，使用默认城市
                            String defaultUrl = "http://v1.yiketianqi.com/api?unescape=1&version=v62&appid=67576641&appsecret=RCo4zeu4&city=北京";
                            requestWeatherData(queue, defaultUrl);
                        }
                    });
            queue.add(ipRequest);
        } else {
            // 直接使用城市名称
            String weatherUrl = "http://v1.yiketianqi.com/api?unescape=1&version=v62&appid=67576641&appsecret=RCo4zeu4&city=" + cityName;
            requestWeatherData(queue, weatherUrl);
        }
    }

    // 请求天气数据的通用方法
    private void requestWeatherData(RequestQueue queue, String url) {
        Log.d("WeatherDebug", "请求天气数据URL: " + url);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("WeatherDebug", "天气数据获取成功: " + response.toString());
                        try {
                            // 检查返回的数据结构
                            if (!response.has("city")) {
                                Log.e("WeatherDebug", "API返回数据缺少city字段，完整返回: " + response.toString());
                                // 尝试使用默认城市
                                cityTextView.setText("北京");
                            } else {
                                String cityName = response.getString("city");
                                cityTextView.setText(cityName);
                                
                                // 保存当前城市到SharedPreferences，供日记页面使用
                                SharedPreferences.Editor editor = sharedPreferences.edit();
                                editor.putString("current_city", cityName);
                                editor.apply();
                            }
                            
                            JSONObject weatherData = response; // 获取天气数据
                            NowBean nowBean = new NowBean(); // 创建实时天气Bean对象
                            
                            // 安全地获取天气信息，如果字段不存在则使用默认值
                            nowBean.setWea(response.optString("wea", "未知"));
                            nowBean.setWea_img(response.optString("wea_img", "yin"));
                            nowBean.setWin(response.optString("win", "无"));
                            nowBean.setWin_speed(response.optString("win_speed", "0级"));
                            nowBean.setHumidity(response.optString("humidity", "0%"));

                            // 将温度转换为整数显示
                            String temString = response.optString("tem", "0");
                            try {
                                int temInt = Integer.parseInt(temString);
                                nowBean.setTem(String.valueOf(temInt));
                            } catch (NumberFormatException e) {
                                try {
                                    double temDouble = Double.parseDouble(temString);
                                    nowBean.setTem(String.valueOf((int) temDouble));
                                } catch (NumberFormatException e2) {
                                    nowBean.setTem("0");
                                }
                            }

                            // 设置天气信息给对应的TextView
                            win.setText(nowBean.getWin());
                            winSpeed.setText(nowBean.getWin_speed());
                            tem.setText(nowBean.getTem());
                            humidity.setText(nowBean.getHumidity());
                            wea.setText(nowBean.getWea());

                            // 根据天气切换对应的图标
                            switch (nowBean.getWea_img()) {
                                case "qing":
                                    weaImg.setImageResource(R.drawable.qing);
                                    break;
                                case "lei":
                                    weaImg.setImageResource(R.drawable.lei);
                                    break;
                                case "shachen":
                                    weaImg.setImageResource(R.drawable.shachen);
                                    break;
                                case "wu":
                                    weaImg.setImageResource(R.drawable.wu);
                                    break;
                                case "xiaoyu":
                                    weaImg.setImageResource(R.drawable.xiaoyu);
                                    break;
                                case "xue":
                                    weaImg.setImageResource(R.drawable.xue);
                                    break;
                                case "yin":
                                    weaImg.setImageResource(R.drawable.yin);
                                    break;
                                case "yu":
                                    weaImg.setImageResource(R.drawable.yu);
                                    break;
                                case "yujiaxue":
                                    weaImg.setImageResource(R.drawable.yujiaxue);
                                    break;
                                case "yun":
                                    weaImg.setImageResource(R.drawable.yun);
                                    break;
                                default:
                                    weaImg.setImageResource(R.drawable.yin);
                                    break;
                            }

                            // 根据天气自动播放音乐
                            playMusicBasedOnWeather(nowBean.getWea_img());

                            // 处理rv_now数据源
                            if (response.has("hours")) {
                                JSONArray hourlyDataArray = response.getJSONArray("hours");
                                List<NowBean.HoursBean> nowBeanList = new ArrayList<>();
                                for (int i = 0; i < hourlyDataArray.length(); i++) {
                                    JSONObject hourlyData = hourlyDataArray.getJSONObject(i);
                                    NowBean.HoursBean hoursBean = new NowBean.HoursBean();
                                    hoursBean.setHours(hourlyData.optString("hours", ""));
                                    hoursBean.setWea_img(hourlyData.optString("wea_img", "yin"));
                                    hoursBean.setWea(hourlyData.optString("wea", ""));
                                    hoursBean.setTem(hourlyData.optString("tem", "0"));
                                    hoursBean.setWin(hourlyData.optString("win", ""));
                                    hoursBean.setWin_speed(hourlyData.optString("win_speed", ""));
                                    nowBeanList.add(hoursBean);
                                }

                                // 设置RecyclerView
                                rvNow.setLayoutManager(new LinearLayoutManager(MainActivity.this, LinearLayoutManager.HORIZONTAL, false));
                                List<NowBean.HoursBean> displayedDataList = nowBeanList.subList(0, Math.min(24, nowBeanList.size()));
                                rvNow.setAdapter(new NowAdapter(MainActivity.this, displayedDataList));
                            }

                            // 设置生活指数信息
                            if (response.has("zhishu")) {
                                JSONObject zhishu = response.getJSONObject("zhishu");
                                String chuanyiLevel = zhishu.optString("chuanyi", "{}");
                                String daisanLevel = zhishu.optString("daisan", "{}");
                                String ganmaoLevel = zhishu.optString("ganmao", "{}");
                                String chenlianLevel = zhishu.optString("chenlian", "{}");
                                String ziwaixianLevel = zhishu.optString("ziwaixian", "{}");
                                String liangshaiLevel = zhishu.optString("liangshai", "{}");
                                String xicheLevel = zhishu.optString("xiche", "{}");
                                String lvyouLevel = zhishu.optString("lvyou", "{}");
                                String diaoyuLevel = zhishu.optString("diaoyu", "{}");

                                // 将指数信息显示在页面中
                                chuanyi.setText(parseLevels(chuanyiLevel));
                                daisan.setText(parseLevels(daisanLevel));
                                ganmao.setText(parseLevels(ganmaoLevel));
                                chenlian.setText(parseLevels(chenlianLevel));
                                ziwaixian.setText(parseLevels(ziwaixianLevel));
                                liangshai.setText(parseLevels(liangshaiLevel));
                                xiche.setText(parseLevels(xicheLevel));
                                lvyou.setText(parseLevels(lvyouLevel));
                                diaoyu.setText(parseLevels(diaoyuLevel));
                            }

                            // 获取生活指数相关信息
                            if (response.has("aqi")) {
                                JSONObject aqi = response.getJSONObject("aqi");
                                NowBean.AqiBean aqiBean = new NowBean.AqiBean();
                                aqiBean.setKouzhao(aqi.optString("kouzhao", ""));
                                aqiBean.setYundong(aqi.optString("yundong", ""));
                                aqiBean.setJinghuaqi(aqi.optString("jinghuaqi", ""));
                                nowBean.setAqi(aqiBean);

                                kouzhaoTextView.setText(nowBean.getAqi().getKouzhao());
                                yundongTextView.setText(nowBean.getAqi().getYundong());
                                jinghuaqiTextView.setText(nowBean.getAqi().getJinghuaqi());
                            }
                            
                            Log.d("WeatherDebug", "天气数据设置完成");
                        } catch (JSONException e) {
                            Log.e("WeatherDebug", "解析天气数据失败", e);
                            e.printStackTrace();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.e("WeatherDebug", "天气数据请求失败", error);
                error.printStackTrace();
                // 处理网络请求失败
            }
        });

        queue.add(request); // 将请求添加到请求队列
    }

    private String parseTips(String jsonString) {
        try {
            JSONObject obj = new JSONObject(jsonString);
            return obj.getString("tips");
        } catch (JSONException e) {
            return ""; // 如果解析失败或没有tips，返回空字符串
        }
    }
    private String parseLevels(String jsonString) {
        try {
            JSONObject obj = new JSONObject(jsonString);
            return obj.getString("level");
        } catch (JSONException e) {
            return ""; // 如果解析失败或没有tips，返回空字符串
        }
    }

    // 未来七天天气
    private void futureWeather(Boolean useIP) {
        // 发送网络请求获取 JSON 数据
        String cityName = cityTextView.getText().toString();
        RequestQueue queue = Volley.newRequestQueue(MainActivity.this);

        if(useIP) {
            // 先获取IP地址
            String ipUrl = "http://ip-api.com/json/";
            JsonObjectRequest ipRequest = new JsonObjectRequest(Request.Method.GET, ipUrl, null,
                    new Response.Listener<JSONObject>(){
                        @Override
                        public void onResponse(JSONObject response){
                            try {
                                String ipAddress = response.getString("query");
                                ip = ipAddress;
                                // 获取到IP后，请求天气数据
                                String weatherUrl = "http://v1.yiketianqi.com/api?unescape=1&version=v91&appid=67576641&appsecret=RCo4zeu4&ip=" + ipAddress;
                                requestFutureWeatherData(queue, weatherUrl);
                            } catch (JSONException e) {
                                e.printStackTrace();
                                // IP获取失败，使用默认城市
                                String defaultUrl = "http://v1.yiketianqi.com/api?unescape=1&version=v91&appid=67576641&appsecret=RCo4zeu4&city=北京";
                                requestFutureWeatherData(queue, defaultUrl);
                            }
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            error.printStackTrace();
                            // IP获取失败，使用默认城市
                            String defaultUrl = "http://v1.yiketianqi.com/api?unescape=1&version=v91&appid=67576641&appsecret=RCo4zeu4&city=北京";
                            requestFutureWeatherData(queue, defaultUrl);
                        }
                    });
            queue.add(ipRequest);
        } else {
            // 直接使用城市名称
            String weatherUrl = "http://v1.yiketianqi.com/api?unescape=1&version=v91&appid=67576641&appsecret=RCo4zeu4&city=" + cityName;
            requestFutureWeatherData(queue, weatherUrl);
        }
    }

    // 请求未来天气数据的通用方法
    private void requestFutureWeatherData(RequestQueue queue, String url) {
        Log.d("WeatherDebug", "请求未来天气数据URL: " + url);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("WeatherDebug", "未来天气数据获取成功: " + response.toString());
                        try {
                            JSONArray data = response.getJSONArray("data");
                            // 获取数据并转为天气数据列表
                            List<FutureBean.DataBean> dataList = new ArrayList<>();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject item = data.getJSONObject(i);
                                String date = item.getString("date");
                                String week = item.getString("week");
                                String weaImg = item.getString("wea_img");
                                String wea_day_img = item.getString("wea_day_img");
                                String wea_night_img = item.getString("wea_night_img");
                                String wea_day = item.getString("wea_day");
                                String wea_night = item.getString("wea_night");
                                String tem1 = item.getString("tem1");
                                String tem2 = item.getString("tem2");
                                String winSpeed = item.getString("win_speed");

                                // 创建天气数据对象并添加到列表中
                                FutureBean.DataBean dataBean = new FutureBean.DataBean();
                                dataBean.setDate(date);
                                dataBean.setWeek(week);
                                dataBean.setWea_day_img(wea_day_img);
                                dataBean.setWea_night_img(wea_night_img);
                                dataBean.setWea_day(wea_day);
                                dataBean.setWea_night(wea_night);
                                dataBean.setTem1(tem1);
                                dataBean.setTem2(tem2);
                                dataBean.setWin_speed(winSpeed);
                                dataList.add(dataBean);
                            }

                            // 初始化 RecyclerView
                            RecyclerView recyclerView = findViewById(R.id.futuer);
                            recyclerView.setLayoutManager(new LinearLayoutManager(MainActivity.this, LinearLayoutManager.HORIZONTAL, false));

                            // 创建适配器并设置到 RecyclerView
                            FutureAdapter adapter = new FutureAdapter(MainActivity.this, dataList);
                            recyclerView.setAdapter(adapter);
                            
                            Log.d("WeatherDebug", "未来天气数据设置完成，共" + dataList.size() + "天");

                        } catch (JSONException e) {
                            Log.e("WeatherDebug", "解析未来天气数据失败", e);
                            e.printStackTrace();
                            // JSON解析错误的处理
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("WeatherDebug", "未来天气数据请求失败", error);
                        error.printStackTrace();
                        // 网络请求失败的处理
                    }
                });
        // 将请求添加到请求队列
        queue.add(request);
    }

    // 初始化控件
    private void initView() {
        cityTextView = findViewById(R.id.cityTextView);
        tem = findViewById(R.id.tem);
        weaImg = findViewById(R.id.wea_img);
        wea = findViewById(R.id.wea);
        humidity = findViewById(R.id.humidity);
        win = findViewById(R.id.win);
        winSpeed = findViewById(R.id.win_speed);
        rvNow = findViewById(R.id.rv_now);
        imgAdd = findViewById(R.id.img_add);
        futuer = findViewById(R.id.futuer);
        tvMusic = findViewById(R.id.music_item);
        tvDate = findViewById(R.id.date_item);
        tvProfile = findViewById(R.id.profile_item);
        chuanyi = findViewById(R.id.chuanyi);
        daisan = findViewById(R.id.daisan);
        ganmao = findViewById(R.id.ganmao);
        chenlian = findViewById(R.id.chenlian);
        ziwaixian = findViewById(R.id.ziwaixian);
        liangshai = findViewById(R.id.liangshai);
        xiche = findViewById(R.id.xiche);
        lvyou = findViewById(R.id.lvyou);
        diaoyu = findViewById(R.id.diaoyu);
        kouzhaoTextView = findViewById(R.id.kouzhao);
        yundongTextView = findViewById(R.id.yundong);
        jinghuaqiTextView = findViewById(R.id.jinghuaqi);
    }

    private void bindMusicService() {
        Intent intent = new Intent(this, MusicService.class);
        bindService(intent, musicServiceConnection, Context.BIND_AUTO_CREATE);
    }

    private void unbindMusicService() {
        if (isMusicServiceBound) {
            unbindService(musicServiceConnection);
            isMusicServiceBound = false;
        }
    }

    private void initWeatherMusicList() {
        weatherMusicList = new ArrayList<>();
        
        // 第一首音乐（晴天时播放）
        MusicData sunnyMusic = new MusicData();
        sunnyMusic.setId("weather_sunny");
        sunnyMusic.setArtist("ヨルシカ");
        sunnyMusic.setPicUrl("https://sealand.oss-cn-beijing.aliyuncs.com/%E5%8F%88%E4%B8%89%E9%83%8E-%E3%83%A8%E3%83%AB%E3%82%B7%E3%82%AB%20%28Yorushika%291749556361609.jpg");
        sunnyMusic.setName("又三郎");
        sunnyMusic.setPlayUrl("https://sealand.oss-cn-beijing.aliyuncs.com/%E3%83%A8%E3%83%AB%E3%82%B7%E3%82%AB%20-%20%E5%8F%88%E4%B8%89%E9%83%8E.mp3");
        
        // 第二首音乐（其他天气时播放）
        MusicData otherWeatherMusic = new MusicData();
        otherWeatherMusic.setId("weather_other");
        otherWeatherMusic.setArtist("Aimer");
        otherWeatherMusic.setPicUrl("https://sealand.oss-cn-beijing.aliyuncs.com/%E8%9D%B6%E3%80%85%E7%B5%90%E3%81%B3%20%28%E8%9D%B4%E8%9D%B6%E7%BB%93%29-Aimer%20%28%E3%82%A8%E3%83%A1%291749556448470.jpg");
        otherWeatherMusic.setName("蝶々結び");
        otherWeatherMusic.setPlayUrl("https://sealand.oss-cn-beijing.aliyuncs.com/Aimer%20-%20%E8%9D%B6%E3%80%85%E7%B5%90%E3%81%B3%20%28%E8%9D%B4%E8%9D%B6%E7%BB%93%29.mp3");
        
        weatherMusicList.add(sunnyMusic);
        weatherMusicList.add(otherWeatherMusic);
    }

    // 根据天气播放音乐
    private void playMusicBasedOnWeather(String weatherType) {
        // 检查是否开启了音乐自动播放
        SharedPreferences settingsPrefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE);
        boolean autoMusicEnabled = settingsPrefs.getBoolean("auto_music_enabled", true);
        
        if (!autoMusicEnabled) {
            Log.d("MainActivity", "音乐自动播放已关闭");
            return;
        }
        
        if (!isMusicServiceBound || musicService == null || weatherMusicList == null || weatherMusicList.isEmpty()) {
            Log.w("MainActivity", "音乐服务未绑定或音乐列表为空");
            return;
        }
        
        try {
            // 检查是否为晴天
            boolean isSunny = "qing".equals(weatherType);
            
            // 设置完整的歌曲列表
            musicService.setSongs(weatherMusicList);
            
            // 根据天气选择播放位置
            int playIndex = isSunny ? 0 : 1; // 晴天播放第一首，其他天气播放第二首
            
            Log.d("MainActivity", "天气类型: " + weatherType + ", 播放音乐: " + weatherMusicList.get(playIndex).getName());
            
            // 设置播放位置
            musicService.setPlaySongByPosition(playIndex);
            
            // 延迟一点时间确保歌曲准备完成
            new android.os.Handler().postDelayed(() -> {
                if (musicService != null && musicService.isPrepared()) {
                    musicService.start();
                    Log.d("MainActivity", "开始播放天气音乐: " + weatherMusicList.get(playIndex).getName());
                }
            }, 1000);
            
        } catch (Exception e) {
            Log.e("MainActivity", "播放天气音乐失败", e);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unbindMusicService();
    }
}
