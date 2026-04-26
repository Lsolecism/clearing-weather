package com.example.weather.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.weather.Bean.NowBean;
import com.example.weather.R;
import com.example.weather.ui.WeatherDetailDialog;

import java.util.List;

public class NowAdapter extends RecyclerView.Adapter<NowAdapter.ViewHolder> {
    private List<NowBean.HoursBean> hourlyDataList;
    private Context context;

    public NowAdapter(Context context, List<NowBean.HoursBean> hourlyDataList) {
        this.context = context;
        this.hourlyDataList = hourlyDataList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_now, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NowBean.HoursBean hoursBean = hourlyDataList.get(position);
        // 时间
        holder.hours.setText(hoursBean.getHours());

        // 根据传过来的天气切换对应的图标
        if (hoursBean.getWea_img().equals("qing")) {
            holder.weaImg.setImageResource(R.drawable.qing);
        } else if (hoursBean.getWea_img().equals("lei")) {
            holder.weaImg.setImageResource(R.drawable.lei);
        } else if (hoursBean.getWea_img().equals("shachen")) {
            holder.weaImg.setImageResource(R.drawable.shachen);
        } else if (hoursBean.getWea_img().equals("wu")) {
            holder.weaImg.setImageResource(R.drawable.wu);
        } else if (hoursBean.getWea_img().equals("xiaoyu")) {
            holder.weaImg.setImageResource(R.drawable.xiaoyu);
        } else if (hoursBean.getWea_img().equals("xue")) {
            holder.weaImg.setImageResource(R.drawable.xue);
        } else if (hoursBean.getWea_img().equals("yin")) {
            holder.weaImg.setImageResource(R.drawable.yin);
        } else if (hoursBean.getWea_img().equals("yu")) {
            holder.weaImg.setImageResource(R.drawable.yu);
        } else if (hoursBean.getWea_img().equals("yujiaxue")) {
            holder.weaImg.setImageResource(R.drawable.yujiaxue);
        } else if (hoursBean.getWea_img().equals("yun")) {
            holder.weaImg.setImageResource(R.drawable.yun);
        }

        // 设置天气文字
        holder.wea.setText(hoursBean.getWea());
        // 设置温度,并且判断是否为整数，否则转换为整数
        String temString = hoursBean.getTem();
        try {
            int temInt = Integer.parseInt(temString);
            holder.tem.setText(temInt + "°C");
        } catch (NumberFormatException e) {
            double temDouble = Double.parseDouble(temString);
            holder.tem.setText((int) temDouble + "°C");
        }

        // 设置风
        holder.win.setText(hoursBean.getWin());
        holder.winSpeed.setText(hoursBean.getWin_speed());
        
        // 添加点击事件
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                WeatherDetailDialog dialog = new WeatherDetailDialog(context, hoursBean);
                dialog.show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return hourlyDataList.size();
    }

    // 获取控件
    public static class ViewHolder extends RecyclerView.ViewHolder {
        private TextView hours;
        private ImageView weaImg;
        private TextView wea;
        private TextView tem;
        private TextView win;
        private TextView winSpeed;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            hours = itemView.findViewById(R.id.hours);
            weaImg = itemView.findViewById(R.id.wea_img);
            wea = itemView.findViewById(R.id.wea);
            tem = itemView.findViewById(R.id.tem);
            win = itemView.findViewById(R.id.win);
            winSpeed = itemView.findViewById(R.id.win_speed);
        }
    }
}