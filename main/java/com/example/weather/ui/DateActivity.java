package com.example.weather.ui;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.listener.OnItemClickListener;
import com.example.weather.R;
import com.example.weather.Data.CalendarDBHelper;
import com.example.weather.util.AlarmManagerUtil;
import com.getbase.floatingactionbutton.FloatingActionButton;
import com.getbase.floatingactionbutton.FloatingActionsMenu;
import com.haibin.calendarview.Calendar;
import com.haibin.calendarview.CalendarView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DateActivity extends AppCompatActivity {
    // 设置日程消息提醒标记
    private CalendarDBHelper dbHelper;
    private SharedPreferences sharedPreferences;
    private String currentUsername;
    CalendarView calendarView;
    private RecyclerView recyclerView;
    
    // 新增的UI控件
    private AppCompatEditText etSearch;
    private ImageView ivSearch;
    private Button btnDay, btnWeek, btnMonth;
    
    // 视图模式
    private static final int VIEW_MODE_DAY = 0;
    private static final int VIEW_MODE_WEEK = 1;
    private static final int VIEW_MODE_MONTH = 2;
    private int currentViewMode = VIEW_MODE_DAY;
    
    // 搜索相关
    private String searchKeyword = "";
    private List<Map<String, Object>> allEvents = new ArrayList<>();
    
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // 设置全屏模式 - 更彻底的设置
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            View decorView = getWindow().getDecorView();
            int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
            decorView.setSystemUiVisibility(flags);
            getWindow().setStatusBarColor(Color.TRANSPARENT);
            getWindow().setNavigationBarColor(Color.TRANSPARENT);
        } else {
            // 对于旧版本Android
            getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
            );
        }
        
        setContentView(R.layout.activity_date);
        initViews();
        initData();
        setupListeners();
        loadEvents();
        showEventDetails(calendarView.getSelectedCalendar());
    }
    
    private void initViews() {
        calendarView = findViewById(R.id.calendarView);
        AppCompatTextView tvDate = findViewById(R.id.tv_date);
        recyclerView = findViewById(R.id.recyclerView);
        
        // 搜索相关控件
        etSearch = findViewById(R.id.et_search);
        ivSearch = findViewById(R.id.iv_search);
        btnDay = findViewById(R.id.btn_day);
        btnWeek = findViewById(R.id.btn_week);
        btnMonth = findViewById(R.id.btn_month);
        
        dbHelper = new CalendarDBHelper(this);
        
        // 初始化SharedPreferences和当前用户名
        sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        currentUsername = sharedPreferences.getString("current_username", "");

        tvDate.setText(calendarView.getCurYear() +"年"+ calendarView.getCurMonth()+"月");
        Calendar calendar = new Calendar();
        calendar.setYear(calendarView.getCurYear());
        calendar.setMonth(calendarView.getCurMonth());
        calendar.setDay(calendarView.getCurDay());
    }
    
    private void initData() {
        // 加载所有事件数据用于搜索
        loadAllEvents();
    }
    
    private void setupListeners() {
        // 日历监听器
        calendarView.setOnMonthChangeListener(new CalendarView.OnMonthChangeListener() {
            @Override
            public void onMonthChange(int year, int month) {
                AppCompatTextView tvDate = findViewById(R.id.tv_date);
                tvDate.setText(year +"年"+ month+"月");
            }
        });
        
        calendarView.setOnCalendarSelectListener(new CalendarView.OnCalendarSelectListener() {
            @Override
            public void onCalendarOutOfRange(Calendar calendar) {
            }

            @Override
            public void onCalendarSelect(Calendar calendar, boolean isClick) {
                showEventDetails(calendar);
            }
        });

        // 搜索监听器
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchKeyword = s.toString().trim();
                performSearch();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
        
        ivSearch.setOnClickListener(v -> {
            searchKeyword = etSearch.getText().toString().trim();
            performSearch();
        });
        
        // 视图切换按钮监听器
        btnDay.setOnClickListener(v -> switchViewMode(VIEW_MODE_DAY));
        btnWeek.setOnClickListener(v -> switchViewMode(VIEW_MODE_WEEK));
        btnMonth.setOnClickListener(v -> switchViewMode(VIEW_MODE_MONTH));
        
        // 浮动按钮设置
        fab_setting();
    }
    
    private void switchViewMode(int viewMode) {
        currentViewMode = viewMode;
        updateViewModeButtons();
        
        switch (viewMode) {
            case VIEW_MODE_DAY:
                showDayView();
                break;
            case VIEW_MODE_WEEK:
                showWeekView();
                break;
            case VIEW_MODE_MONTH:
                showMonthView();
                break;
        }
    }
    
    private void updateViewModeButtons() {
        // 重置所有按钮样式
        btnDay.setBackgroundResource(R.drawable.bg_button_normal);
        btnWeek.setBackgroundResource(R.drawable.bg_button_normal);
        btnMonth.setBackgroundResource(R.drawable.bg_button_normal);
        btnDay.setTextColor(getResources().getColor(R.color.black));
        btnWeek.setTextColor(getResources().getColor(R.color.black));
        btnMonth.setTextColor(getResources().getColor(R.color.black));
        
        // 设置选中按钮样式
        switch (currentViewMode) {
            case VIEW_MODE_DAY:
                btnDay.setBackgroundResource(R.drawable.bg_button_selected);
                btnDay.setTextColor(getResources().getColor(R.color.white));
                break;
            case VIEW_MODE_WEEK:
                btnWeek.setBackgroundResource(R.drawable.bg_button_selected);
                btnWeek.setTextColor(getResources().getColor(R.color.white));
                break;
            case VIEW_MODE_MONTH:
                btnMonth.setBackgroundResource(R.drawable.bg_button_selected);
                btnMonth.setTextColor(getResources().getColor(R.color.white));
                break;
        }
    }
    
    private void showDayView() {
        // 显示单日视图
        Calendar selectedCalendar = calendarView.getSelectedCalendar();
        showEventDetails(selectedCalendar);
    }
    
    private void showWeekView() {
        // 显示周视图
        Calendar selectedCalendar = calendarView.getSelectedCalendar();
        showWeekEvents(selectedCalendar);
    }
    
    private void showMonthView() {
        // 显示月视图
        showMonthEvents();
    }
    
    private void showWeekEvents(Calendar startCalendar) {
        List<String> items = new ArrayList<>();
        
        // 获取一周的事件
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.setTimeInMillis(startCalendar.getTimeInMillis());
        
        // 调整到本周开始（周一）
        int dayOfWeek = calendar.get(java.util.Calendar.DAY_OF_WEEK);
        if (dayOfWeek == java.util.Calendar.SUNDAY) {
            calendar.add(java.util.Calendar.DAY_OF_MONTH, -6);
        } else {
            calendar.add(java.util.Calendar.DAY_OF_MONTH, -(dayOfWeek - java.util.Calendar.MONDAY));
        }
        
        for (int i = 0; i < 7; i++) {
            int year = calendar.get(java.util.Calendar.YEAR);
            int month = calendar.get(java.util.Calendar.MONTH) + 1;
            int day = calendar.get(java.util.Calendar.DAY_OF_MONTH);
            
            String dateStr = year + "年" + month + "月" + day + "日";
            String dayName = getDayName(calendar.get(java.util.Calendar.DAY_OF_WEEK));
            
            // 获取当天的事件
            List<Map<String, Object>> events = dbHelper.getEventsForDate(year, month, day, currentUsername);
            Map<String, Object> diary = dbHelper.getDiaryForDate(year, month, day, currentUsername);
            Map<String, Object> mood = dbHelper.getMoodForDate(year, month, day, currentUsername);
            
            if (!events.isEmpty() || diary != null || mood != null) {
                String daySummary = dayName + " (" + dateStr + "): ";
                List<String> dayEvents = new ArrayList<>();
                
                for (Map<String, Object> event : events) {
                    String scheme = (String) event.get("scheme");
                    dayEvents.add("日程: " + scheme);
                }
                
                if (diary != null) {
                    String title = (String) diary.get("title");
                    dayEvents.add("日记: " + title);
                }
                
                if (mood != null) {
                    int moodType = (Integer) mood.get("mood_type");
                    String moodText = getMoodText(moodType);
                    dayEvents.add("心情: " + moodText);
                }
                
                daySummary += String.join(", ", dayEvents);
                items.add(daySummary);
            }
            
            calendar.add(java.util.Calendar.DAY_OF_MONTH, 1);
        }
        
        displaySearchResults(items);
    }
    
    private void showMonthEvents() {
        List<String> items = new ArrayList<>();
        
        // 获取当前月份的所有事件
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.set(calendarView.getCurYear(), calendarView.getCurMonth() - 1, 1);
        
        int daysInMonth = calendar.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
        
        for (int day = 1; day <= daysInMonth; day++) {
            int year = calendarView.getCurYear();
            int month = calendarView.getCurMonth();
            
            List<Map<String, Object>> events = dbHelper.getEventsForDate(year, month, day, currentUsername);
            Map<String, Object> diary = dbHelper.getDiaryForDate(year, month, day, currentUsername);
            Map<String, Object> mood = dbHelper.getMoodForDate(year, month, day, currentUsername);
            
            if (!events.isEmpty() || diary != null || mood != null) {
                String dateStr = year + "年" + month + "月" + day + "日";
                String daySummary = dateStr + ": ";
                List<String> dayEvents = new ArrayList<>();
                
                for (Map<String, Object> event : events) {
                    String scheme = (String) event.get("scheme");
                    dayEvents.add("日程: " + scheme);
                }
                
                if (diary != null) {
                    String title = (String) diary.get("title");
                    dayEvents.add("日记: " + title);
                }
                
                if (mood != null) {
                    int moodType = (Integer) mood.get("mood_type");
                    String moodText = getMoodText(moodType);
                    dayEvents.add("心情: " + moodText);
                }
                
                daySummary += String.join(", ", dayEvents);
                items.add(daySummary);
            }
        }
        
        displaySearchResults(items);
    }
    
    private String getDayName(int dayOfWeek) {
        switch (dayOfWeek) {
            case java.util.Calendar.MONDAY: return "周一";
            case java.util.Calendar.TUESDAY: return "周二";
            case java.util.Calendar.WEDNESDAY: return "周三";
            case java.util.Calendar.THURSDAY: return "周四";
            case java.util.Calendar.FRIDAY: return "周五";
            case java.util.Calendar.SATURDAY: return "周六";
            case java.util.Calendar.SUNDAY: return "周日";
            default: return "";
        }
    }
    
    private void loadAllEvents() {
        allEvents.clear();
        // 这里可以加载所有事件数据用于搜索
        // 由于数据量可能很大，建议在实际应用中实现分页加载
    }
    
    private void performSearch() {
        if (searchKeyword.isEmpty()) {
            // 如果搜索关键词为空，显示当前视图
            switch (currentViewMode) {
                case VIEW_MODE_DAY:
                    showDayView();
                    break;
                case VIEW_MODE_WEEK:
                    showWeekView();
                    break;
                case VIEW_MODE_MONTH:
                    showMonthView();
                    break;
            }
            return;
        }
        
        List<String> searchResults = new ArrayList<>();
        
        // 根据当前视图模式进行搜索
        switch (currentViewMode) {
            case VIEW_MODE_DAY:
                searchResults = searchDayEvents();
                break;
            case VIEW_MODE_WEEK:
                searchResults = searchWeekEvents();
                break;
            case VIEW_MODE_MONTH:
                searchResults = searchMonthEvents();
                break;
        }
        
        displaySearchResults(searchResults);
    }
    
    private List<String> searchDayEvents() {
        List<String> results = new ArrayList<>();
        Calendar selectedCalendar = calendarView.getSelectedCalendar();
        
        List<Map<String, Object>> events = dbHelper.getEventsForDate(
            selectedCalendar.getYear(), selectedCalendar.getMonth(), selectedCalendar.getDay(), currentUsername);
        Map<String, Object> diary = dbHelper.getDiaryForDate(
            selectedCalendar.getYear(), selectedCalendar.getMonth(), selectedCalendar.getDay(), currentUsername);
        Map<String, Object> mood = dbHelper.getMoodForDate(
            selectedCalendar.getYear(), selectedCalendar.getMonth(), selectedCalendar.getDay(), currentUsername);
        
        for (Map<String, Object> event : events) {
            String scheme = (String) event.get("scheme");
            if (scheme.toLowerCase().contains(searchKeyword.toLowerCase())) {
                results.add("日程: " + scheme);
            }
        }
        
        if (diary != null) {
            String title = (String) diary.get("title");
            String content = (String) diary.get("content");
            if ((title != null && title.toLowerCase().contains(searchKeyword.toLowerCase())) ||
                (content != null && content.toLowerCase().contains(searchKeyword.toLowerCase()))) {
                results.add("日记: " + title + " - " + content);
            }
        }
        
        if (mood != null) {
            String note = (String) mood.get("note");
            if (note != null && note.toLowerCase().contains(searchKeyword.toLowerCase())) {
                int moodType = (Integer) mood.get("mood_type");
                String moodText = getMoodText(moodType);
                results.add("心情: " + moodText + " - " + note);
            }
        }
        
        return results;
    }
    
    private List<String> searchWeekEvents() {
        List<String> results = new ArrayList<>();
        Calendar selectedCalendar = calendarView.getSelectedCalendar();
        
        // 获取一周的事件进行搜索
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.setTimeInMillis(selectedCalendar.getTimeInMillis());
        
        int dayOfWeek = calendar.get(java.util.Calendar.DAY_OF_WEEK);
        if (dayOfWeek == java.util.Calendar.SUNDAY) {
            calendar.add(java.util.Calendar.DAY_OF_MONTH, -6);
        } else {
            calendar.add(java.util.Calendar.DAY_OF_MONTH, -(dayOfWeek - java.util.Calendar.MONDAY));
        }
        
        for (int i = 0; i < 7; i++) {
            int year = calendar.get(java.util.Calendar.YEAR);
            int month = calendar.get(java.util.Calendar.MONTH) + 1;
            int day = calendar.get(java.util.Calendar.DAY_OF_MONTH);
            
            List<Map<String, Object>> events = dbHelper.getEventsForDate(year, month, day, currentUsername);
            Map<String, Object> diary = dbHelper.getDiaryForDate(year, month, day, currentUsername);
            Map<String, Object> mood = dbHelper.getMoodForDate(year, month, day, currentUsername);
            
            for (Map<String, Object> event : events) {
                String scheme = (String) event.get("scheme");
                if (scheme.toLowerCase().contains(searchKeyword.toLowerCase())) {
                    String dayName = getDayName(calendar.get(java.util.Calendar.DAY_OF_WEEK));
                    results.add(dayName + " - 日程: " + scheme);
                }
            }
            
            if (diary != null) {
                String title = (String) diary.get("title");
                String content = (String) diary.get("content");
                if ((title != null && title.toLowerCase().contains(searchKeyword.toLowerCase())) ||
                    (content != null && content.toLowerCase().contains(searchKeyword.toLowerCase()))) {
                    String dayName = getDayName(calendar.get(java.util.Calendar.DAY_OF_WEEK));
                    results.add(dayName + " - 日记: " + title);
                }
            }
            
            if (mood != null) {
                String note = (String) mood.get("note");
                if (note != null && note.toLowerCase().contains(searchKeyword.toLowerCase())) {
                    String dayName = getDayName(calendar.get(java.util.Calendar.DAY_OF_WEEK));
                    int moodType = (Integer) mood.get("mood_type");
                    String moodText = getMoodText(moodType);
                    results.add(dayName + " - 心情: " + moodText);
                }
            }
            
            calendar.add(java.util.Calendar.DAY_OF_MONTH, 1);
        }
        
        return results;
    }
    
    private List<String> searchMonthEvents() {
        List<String> results = new ArrayList<>();
        
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.set(calendarView.getCurYear(), calendarView.getCurMonth() - 1, 1);
        int daysInMonth = calendar.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
        
        for (int day = 1; day <= daysInMonth; day++) {
            int year = calendarView.getCurYear();
            int month = calendarView.getCurMonth();
            
            List<Map<String, Object>> events = dbHelper.getEventsForDate(year, month, day, currentUsername);
            Map<String, Object> diary = dbHelper.getDiaryForDate(year, month, day, currentUsername);
            Map<String, Object> mood = dbHelper.getMoodForDate(year, month, day, currentUsername);
            
            for (Map<String, Object> event : events) {
                String scheme = (String) event.get("scheme");
                if (scheme.toLowerCase().contains(searchKeyword.toLowerCase())) {
                    results.add(year + "年" + month + "月" + day + "日 - 日程: " + scheme);
                }
            }
            
            if (diary != null) {
                String title = (String) diary.get("title");
                String content = (String) diary.get("content");
                if ((title != null && title.toLowerCase().contains(searchKeyword.toLowerCase())) ||
                    (content != null && content.toLowerCase().contains(searchKeyword.toLowerCase()))) {
                    results.add(year + "年" + month + "月" + day + "日 - 日记: " + title);
                }
            }
            
            if (mood != null) {
                String note = (String) mood.get("note");
                if (note != null && note.toLowerCase().contains(searchKeyword.toLowerCase())) {
                    int moodType = (Integer) mood.get("mood_type");
                    String moodText = getMoodText(moodType);
                    results.add(year + "年" + month + "月" + day + "日 - 心情: " + moodText);
                }
            }
        }
        
        return results;
    }
    
    private void displaySearchResults(List<String> items) {
        if (!items.isEmpty()) {
            recyclerView.setVisibility(View.VISIBLE);
            DateEventAdapter dateEventAdapter = new DateEventAdapter(items);
            recyclerView.setAdapter(dateEventAdapter);
            dateEventAdapter.setOnItemClickListener(new OnItemClickListener() {
                @Override
                public void onItemClick(@NonNull BaseQuickAdapter<?, ?> adapter, @NonNull View view, int position) {
                    String item = items.get(position);
                    handleSearchResultClick(item);
                }
            });
        } else {
            recyclerView.setVisibility(View.GONE);
            if (!searchKeyword.isEmpty()) {
                Toast.makeText(this, "未找到相关内容", Toast.LENGTH_SHORT).show();
            }
        }
    }
    
    private void handleSearchResultClick(String item) {
        // 处理搜索结果点击事件
        // 这里可以根据搜索结果跳转到相应的详情页面
        Toast.makeText(this, "点击了: " + item, Toast.LENGTH_SHORT).show();
    }

    private void showEventDetails(Calendar calendar) {
        String key = calendar.getYear() + "年" + calendar.getMonth() + "月" + calendar.getDay() + "日";
        List<String> items = new ArrayList<>();
        
        // 检查多个日程
        List<Map<String, Object>> events = dbHelper.getEventsForDate(calendar.getYear(), calendar.getMonth(), calendar.getDay(), currentUsername);
        for (Map<String, Object> event : events) {
            String scheme = (String) event.get("scheme");
            int hour = (Integer) event.get("hour");
            int minute = (Integer) event.get("minute");
            
            String eventText = "日程: " + scheme;
            if (hour > 0 || minute > 0) {
                eventText += " (" + String.format("%02d:%02d", hour, minute) + ")";
            }
            items.add(eventText);
        }
        
        // 检查日记和心情（合并显示）
        Map<String, Object> diary = dbHelper.getDiaryForDate(calendar.getYear(), calendar.getMonth(), calendar.getDay(), currentUsername);
        Map<String, Object> mood = dbHelper.getMoodForDate(calendar.getYear(), calendar.getMonth(), calendar.getDay(), currentUsername);
        
        if (diary != null || mood != null) {
            String diaryMoodText = "生活记录";
            if (diary != null && mood != null) {
                String title = (String) diary.get("title");
                int moodType = (Integer) mood.get("mood_type");
                String moodText = getMoodText(moodType);
                diaryMoodText += " (" + title + " - " + moodText + ")";
            } else if (diary != null) {
                String title = (String) diary.get("title");
                diaryMoodText += " (" + title + ")";
            } else if (mood != null) {
                int moodType = (Integer) mood.get("mood_type");
                String moodText = getMoodText(moodType);
                diaryMoodText += " (" + moodText + ")";
            }
            items.add(diaryMoodText);
        }
        
        if (!items.isEmpty()) {
                recyclerView.setVisibility(View.VISIBLE);
            DateEventAdapter dateEventAdapter = new DateEventAdapter(items);
                recyclerView.setAdapter(dateEventAdapter);
                dateEventAdapter.setOnItemClickListener(new OnItemClickListener() {
                    @Override
                    public void onItemClick(@NonNull BaseQuickAdapter<?, ?> adapter, @NonNull View view, int position) {
                    String item = items.get(position);
                    if (item.startsWith("日程: ")) {
                        // 找到对应的日程数据
                        String scheme = item.substring(4);
                        if (scheme.contains(" (")) {
                            scheme = scheme.substring(0, scheme.indexOf(" ("));
                        }
                        
                        // 查找对应的完整事件数据
                        Map<String, Object> targetEvent = null;
                        for (Map<String, Object> event : events) {
                            if (event.get("scheme").equals(scheme)) {
                                targetEvent = event;
                                break;
                            }
                        }
                        
                        Intent intent = new Intent(DateActivity.this, AddDateEventActivity.class);
                        intent.putExtra("result", scheme);
                        intent.putExtra("date", key);
                        if (targetEvent != null) {
                            intent.putExtra("hour", (Integer) targetEvent.get("hour"));
                            intent.putExtra("minute", (Integer) targetEvent.get("minute"));
                            intent.putExtra("alarm_id", (Integer) targetEvent.get("alarm_id"));
                            intent.putExtra("original_alarm_id", (Integer) targetEvent.get("alarm_id"));
                        }
                        startActivityForResult(intent, 0x001);
                    } else if (item.startsWith("生活记录")) {
                        Intent intent = new Intent(DateActivity.this, AddDiaryMoodActivity.class);
                        intent.putExtra("date", key);
                        startActivityForResult(intent, 0x006);
                    }
                    findViewById(R.id.action_menu).bringToFront();
                }
            });
        } else {
            recyclerView.setVisibility(View.GONE);
        }
    }
    
    private String getMoodText(int moodType) {
        switch (moodType) {
            case 0: return "开心";
            case 1: return "一般";
            case 2: return "难过";
            case 3: return "生气";
            default: return "未知";
        }
    }

    private void loadEvents() {
        Map<String, Calendar> schemeDates = dbHelper.getSchemeDates(currentUsername);
        calendarView.setSchemeDate(schemeDates);
    }

    private Calendar getSchemeCalendar(int year, int month, int day, String text) {
        Calendar calendar = new Calendar();
        calendar.setYear(year);
        calendar.setMonth(month);
        calendar.setDay(day);
        calendar.setSchemeColor(R.color.colorPrimary);//如果单独标记颜色、则会使用这个颜色
        calendar.setScheme(text);
        return calendar;
    }
    /**
     * 消息
     * 提醒标记
     */

    private void fab_setting(){
        String selectedDate = calendarView.getSelectedCalendar().getYear() + "年" + 
                            calendarView.getSelectedCalendar().getMonth() + "月" + 
                            calendarView.getSelectedCalendar().getDay() + "日";

        FloatingActionButton fab = (FloatingActionButton)findViewById(R.id.action_add);

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //noteManager.add();
                //关闭fab菜单
                FloatingActionsMenu menu = (FloatingActionsMenu)findViewById(R.id.action_menu);
                menu.collapse();
                Intent intent = new Intent(DateActivity.this, AddDateEventActivity.class);
                intent.putExtra("date", selectedDate);
                startActivityForResult(intent, 0x001); // REQUEST_CODE是一个整数常量
                findViewById(R.id.action_menu).bringToFront();
            }
        });
        
        // 添加长按功能来强制新建日程
        fab.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                FloatingActionsMenu menu = (FloatingActionsMenu)findViewById(R.id.action_menu);
                menu.collapse();
                Intent intent = new Intent(DateActivity.this, AddDateEventActivity.class);
                intent.putExtra("date", selectedDate);
                intent.putExtra("force_new", true); // 强制新建模式
                startActivityForResult(intent, 0x001);
                findViewById(R.id.action_menu).bringToFront();
                return true; // 返回true表示已处理长按事件
            }
        });

        FloatingActionButton fabDiaryMood = (FloatingActionButton)findViewById(R.id.action_diary);

        fabDiaryMood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FloatingActionsMenu menu = (FloatingActionsMenu)findViewById(R.id.action_menu);
                menu.collapse();
                Intent intent = new Intent(DateActivity.this, AddDiaryMoodActivity.class);
                intent.putExtra("date", selectedDate);
                startActivityForResult(intent, 0x006);
                findViewById(R.id.action_menu).bringToFront();
            }
        });
        
        // 添加长按功能来强制新建日记
        fabDiaryMood.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                FloatingActionsMenu menu = (FloatingActionsMenu)findViewById(R.id.action_menu);
                menu.collapse();
                Intent intent = new Intent(DateActivity.this, AddDiaryMoodActivity.class);
                intent.putExtra("date", selectedDate);
                intent.putExtra("force_new", true); // 强制新建模式
                startActivityForResult(intent, 0x006);
                findViewById(R.id.action_menu).bringToFront();
                return true; // 返回true表示已处理长按事件
            }
        });

        FloatingActionButton fab_quick = (FloatingActionButton)findViewById(R.id.action_today);

        fab_quick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //noteManager.add();
                //关闭fab菜单
                FloatingActionsMenu menu = (FloatingActionsMenu)findViewById(R.id.action_menu);
                menu.collapse();


                findViewById(R.id.action_menu).bringToFront();
            }
        });
    }

    private void hide_fabMenu(){
        //关闭fab菜单
        FloatingActionsMenu menu = (FloatingActionsMenu)findViewById(R.id.action_menu);
        if(menu!=null) menu.collapse();
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        boolean needsRefresh = false;

        if (resultCode == 0x001) { // ADD
            if(data != null) {
                Calendar calendar = (Calendar) data.getSerializableExtra("result");
                int hour = data.getIntExtra("hour", 0);
                int minute = data.getIntExtra("minute", 0);
                int alarmId = data.getIntExtra("alarm_id", -1);
                
                if (calendar != null) {
                    dbHelper.addEvent(calendar, hour, minute, alarmId, currentUsername);
                    
                    // 设置提醒
                    if (alarmId != -1 && (hour > 0 || minute > 0)) {
                        AlarmManagerUtil.scheduleReminder(this, alarmId, 
                            calendar.getYear(), calendar.getMonth(), calendar.getDay(), 
                            hour, minute, calendar.getScheme());
                    }
                    
                    needsRefresh = true;
                }
            }
        } else if (resultCode == 0x002) { // UPDATE
            if(data != null) {
            Calendar calendar = (Calendar) data.getSerializableExtra("result");
                String originalScheme = data.getStringExtra("original_scheme");
                int hour = data.getIntExtra("hour", 0);
                int minute = data.getIntExtra("minute", 0);
                int alarmId = data.getIntExtra("alarm_id", -1);
                
                if (calendar != null) {
                    // 取消原有提醒
                    int originalAlarmId = data.getIntExtra("original_alarm_id", -1);
                    if (originalAlarmId != -1) {
                        AlarmManagerUtil.cancelReminder(this, originalAlarmId);
                    }
                    
                    dbHelper.updateEvent(calendar, originalScheme, hour, minute, alarmId, currentUsername);
                    
                    // 设置新提醒
                    if (alarmId != -1 && (hour > 0 || minute > 0)) {
                        AlarmManagerUtil.scheduleReminder(this, alarmId, 
                            calendar.getYear(), calendar.getMonth(), calendar.getDay(), 
                            hour, minute, calendar.getScheme());
                    }
                    
                    needsRefresh = true;
                }
            }
        } else if (resultCode == 0x003) { // DELETE
             if(data != null) {
            Calendar calendar = (Calendar) data.getSerializableExtra("result");
                int alarmId = data.getIntExtra("alarm_id", -1);
                
                 if (calendar != null) {
                    // 取消提醒
                    if (alarmId != -1) {
                        AlarmManagerUtil.cancelReminder(this, alarmId);
                    }
                    
                    dbHelper.deleteEvent(calendar, currentUsername);
                    needsRefresh = true;
                }
            }
        } else if (resultCode == RESULT_OK && (requestCode == 0x006)) { // DIARY/MOOD
            needsRefresh = true;
        }

        if (needsRefresh) {
            loadEvents();
            showEventDetails(calendarView.getSelectedCalendar());
        }
    }
}
