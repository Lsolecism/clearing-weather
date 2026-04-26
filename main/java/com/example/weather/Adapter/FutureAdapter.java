package com.example.weather.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.weather.Bean.FutureBean;
import com.example.weather.R;
import com.example.weather.ui.WeatherDetailDialog;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class FutureAdapter extends RecyclerView.Adapter<FutureAdapter.MyViewHolder> {

    private List<FutureBean.DataBean> data;
    private Context context;

    public FutureAdapter(Context context, List<FutureBean.DataBean> data) {
        this.context = context;
        this.data = data;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_future, parent, false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        FutureBean.DataBean dataBean = data.get(position);
        // 将获取的时间2024-01-04转换为01/04显示
        String inputDate = dataBean.getDate();
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat outputFormat = new SimpleDateFormat("MM/dd");
        try {
            Date date = inputFormat.parse(inputDate);
            String outputDate = outputFormat.format(date);
            holder.date.setText(outputDate);
        } catch (ParseException e) {
            e.printStackTrace();
        }

        // 根据传过来的天气切换对应的图标--白天
        if (dataBean.getWea_day_img().equals("qing")) {
            holder.wea_day_img.setImageResource(R.drawable.qing);
        } else if (dataBean.getWea_day_img().equals("lei")) {
            holder.wea_day_img.setImageResource(R.drawable.lei);
        } else if (dataBean.getWea_day_img().equals("shachen")) {
            holder.wea_day_img.setImageResource(R.drawable.shachen);
        } else if (dataBean.getWea_day_img().equals("wu")) {
            holder.wea_day_img.setImageResource(R.drawable.wu);
        } else if (dataBean.getWea_day_img().equals("xiaoyu")) {
            holder.wea_day_img.setImageResource(R.drawable.xiaoyu);
        } else if (dataBean.getWea_day_img().equals("xue")) {
            holder.wea_day_img.setImageResource(R.drawable.xue);
        } else if (dataBean.getWea_day_img().equals("yin")) {
            holder.wea_day_img.setImageResource(R.drawable.yin);
        } else if (dataBean.getWea_day_img().equals("yu")) {
            holder.wea_day_img.setImageResource(R.drawable.yu);
        } else if (dataBean.getWea_day_img().equals("yujiaxue")) {
            holder.wea_day_img.setImageResource(R.drawable.yujiaxue);
        } else if (dataBean.getWea_day_img().equals("yun")) {
            holder.wea_day_img.setImageResource(R.drawable.yun);
        }

        // 根据传过来的天气切换对应的图标--夜晚
        if (dataBean.getWea_night_img().equals("qing")) {
            holder.wea_night_img.setImageResource(R.drawable.qing);
        } else if (dataBean.getWea_night_img().equals("lei")) {
            holder.wea_night_img.setImageResource(R.drawable.lei);
        } else if (dataBean.getWea_night_img().equals("shachen")) {
            holder.wea_night_img.setImageResource(R.drawable.shachen);
        } else if (dataBean.getWea_night_img().equals("wu")) {
            holder.wea_night_img.setImageResource(R.drawable.wu);
        } else if (dataBean.getWea_night_img().equals("xiaoyu")) {
            holder.wea_night_img.setImageResource(R.drawable.xiaoyu);
        } else if (dataBean.getWea_night_img().equals("xue")) {
            holder.wea_night_img.setImageResource(R.drawable.xue);
        } else if (dataBean.getWea_night_img().equals("yin")) {
            holder.wea_night_img.setImageResource(R.drawable.yin);
        } else if (dataBean.getWea_night_img().equals("yu")) {
            holder.wea_night_img.setImageResource(R.drawable.yu);
        } else if (dataBean.getWea_night_img().equals("yujiaxue")) {
            holder.wea_night_img.setImageResource(R.drawable.yujiaxue);
        } else if (dataBean.getWea_night_img().equals("yun")) {
            holder.wea_night_img.setImageResource(R.drawable.yun);
        }
        holder.week.setText(dataBean.getWeek());
        holder.tem1.setText(dataBean.getTem1() + "℃");
        holder.tem2.setText(dataBean.getTem2() + "℃");
        holder.win_speed.setText(dataBean.getWin_speed());
        holder.wea_day.setText(dataBean.getWea_day());
        holder.wea_night.setText(dataBean.getWea_night());
        
        // 添加点击事件
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                WeatherDetailDialog dialog = new WeatherDetailDialog(context, dataBean);
                dialog.show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }


    public static class MyViewHolder extends RecyclerView.ViewHolder {
        private TextView week;
        private TextView date;
        private ImageView wea_day_img, wea_night_img;
        private TextView wea_day, wea_night;
        private TextView tem1;
        private TextView tem2;
        private TextView win_speed;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            week = itemView.findViewById(R.id.week);
            date = itemView.findViewById(R.id.date);
            wea_day_img = itemView.findViewById(R.id.wea_day_img);
            wea_night_img = itemView.findViewById(R.id.wea_night_img);
            wea_day = itemView.findViewById(R.id.wea_day);
            wea_night = itemView.findViewById(R.id.wea_night);
            tem1 = itemView.findViewById(R.id.tem1);
            tem2 = itemView.findViewById(R.id.tem2);
            win_speed = itemView.findViewById(R.id.win_speed);
        }

        public void bindData(String item) {
            date.setText(item);
        }
    }
}