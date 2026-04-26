package com.example.weather.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.weather.Adapter.CityAdapter;
import com.example.weather.Data.CityHelper;
import com.example.weather.R;

import java.util.ArrayList;

public class CityActivity extends AppCompatActivity {

    private View view2;
    private ImageView imgBack;
    private TextView textView25;
    private ListView lv;
    private ImageView imgAdd;
    private CityHelper cityHelper;
    private ArrayAdapter<String> adapter;
    private SharedPreferences sharedPreferences;
    private String currentUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_city);
        initView();
        back();
        add();
        delete();
        toDetails();
    }

    // 刷新适配器
    private void refreshListView() {
        // 清空适配器中的数据
        adapter.clear();
        // 获取数据库中的全部数据
        Cursor cursor = cityHelper.getAllData(currentUsername);
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String city = cursor.getString(1);
                // 添加到适配器中显示
                adapter.add(city);
            } while (cursor.moveToNext());
        }
        cursor.close();

        // 如果适配器中没有数据，显示提示信息
        if (adapter.getCount() == 0) {
            Toast.makeText(getApplicationContext(), "目前没有数据", Toast.LENGTH_SHORT).show();
        }

        // 通知适配器数据变化，刷新列表视图
        adapter.notifyDataSetChanged();
    }

    // 添加城市
    private void add() {
        imgAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 创建对话框
                AlertDialog.Builder builder = new AlertDialog.Builder(CityActivity.this);
                builder.setTitle("添加城市");

                // 创建输入框
                final EditText etCity = new EditText(CityActivity.this);
                etCity.setHint("请输入城市名称");
                builder.setView(etCity);

                // 设置确定按钮
                builder.setPositiveButton("确定", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String cityName = etCity.getText().toString();
                        // 判断是否输入内容
                        if (cityName.isEmpty()) {
                            Toast.makeText(getApplicationContext(), "请输入城市", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // 判断是否重复
                        boolean isDuplicate = cityHelper.checkDuplicate(cityName, currentUsername);
                        if (isDuplicate) {
                            Toast.makeText(getApplicationContext(), "该城市已存在", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // 插入数据
                        boolean result = cityHelper.insertData(cityName, currentUsername);
                        if (result) {
                            Toast.makeText(getApplicationContext(), "添加成功！", Toast.LENGTH_SHORT).show();
                            // 清空输入的内容
                            etCity.setText("");
                            dialog.dismiss(); // 关闭对话框
                            refreshListView();
                        } else {
                            Toast.makeText(getApplicationContext(), "添加失败", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

                // 在这里处理取消按钮的点击事件
                builder.setNegativeButton("取消", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss(); // 关闭对话框
                    }
                });

                // 显示对话框
                builder.show();
            }
        });
    }

    // 长按列表项进行城市删除
    private void delete() {
        lv.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                final String selectedCity = adapter.getItem(position);

                // 构建对话框
                AlertDialog.Builder builder = new AlertDialog.Builder(CityActivity.this);
                builder.setMessage("确定要删除选择的城市吗？")
                        .setPositiveButton("确定", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
                                // 用户确认删除，执行相应操作
                                cityHelper.deleteData(selectedCity, currentUsername);
                                Toast.makeText(CityActivity.this, "删除成功！", Toast.LENGTH_SHORT).show();
                                // 刷新列表视图
                                refreshListView();
                            }
                        })
                        .setNegativeButton("取消", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
                                // 用户取消删除，关闭对话框
                                dialog.dismiss();
                            }
                        });

                // 创建并显示对话框
                AlertDialog dialog = builder.create();
                dialog.show();

                // 返回 true 表示长按事件已处理，不会触发点击事件
                return true;
            }
        });
    }

    // 点击城市名称跳转天气页面
    private void toDetails() {
        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String selectedCity = adapter.getItem(position);
                // 创建Intent来跳转到MainActivity
                Intent intent = new Intent(CityActivity.this, MainActivity.class);
                // 使用putExtra方法将选中的城市信息传递给MainActivity
                intent.putExtra("selected_city", selectedCity);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }
        });

    }

    //返回主页
    private void back() {
        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    // 获取控件
    private void initView() {
        view2 = findViewById(R.id.view2);
        imgBack = findViewById(R.id.img_back);
        textView25 = findViewById(R.id.textView25);
        lv = findViewById(R.id.lv);
        imgAdd = findViewById(R.id.img_add);
        cityHelper = new CityHelper(this);
        
        // 初始化SharedPreferences和当前用户名
        sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        currentUsername = sharedPreferences.getString("current_username", "");
        
        // 初始化适配器
        adapter = new CityAdapter(this, new ArrayList<String>());
        lv.setDivider(new ColorDrawable(Color.TRANSPARENT));
        lv.setDividerHeight(0);
        lv.setAdapter(adapter);
        refreshListView();//显示数据
    }
}