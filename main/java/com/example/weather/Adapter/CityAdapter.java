package com.example.weather.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.weather.Bean.NowBean;
import com.example.weather.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class CityAdapter extends ArrayAdapter<String> {
    private LayoutInflater inflater;
    private String city;

    public CityAdapter(Context context, ArrayList<String> data) {
        super(context, R.layout.item_city, data);
        inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        final ViewHolder holder;
        if (convertView == null) {  // 如果convertView为空，新建holder
            convertView = inflater.inflate(R.layout.item_city, parent, false);
            holder = new ViewHolder();
            holder.tvCity = convertView.findViewById(R.id.tv_city);
            holder.tvTem = convertView.findViewById(R.id.tv_tem);
            convertView.setTag(holder);  // 将holder存储在convertView中
        } else {
            holder = (ViewHolder) convertView.getTag();  // 否则，获取convertView中存储的holder
        }

        // 判断选中城市信息是否存在，并去掉结尾的"市"或"区"
        String cityName = getItem(position);
        if (cityName != null && (cityName.endsWith("市") || cityName.endsWith("区"))) {
            cityName = cityName.substring(0, cityName.length() - 1);
        } else if (city != null && (city.endsWith("市") || city.endsWith("区"))) {
            city = city.substring(0, city.length() - 1);
        }
        holder.tvCity.setText(cityName);

        // 发起网络请求获取天气信息
        RequestQueue queue = Volley.newRequestQueue(getContext());
        String api = "http://v1.yiketianqi.com/api?version=v62&appid=15773444&appsecret=FwDAA3vC&city=";
        String url = api + cityName;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            JSONObject weatherData = response;
                            NowBean nowBean = new NowBean();
                            String temString = weatherData.getString("tem");
                            double temDouble = Double.parseDouble(temString);
                            nowBean.setTem(String.valueOf((int) temDouble) + "℃");
                            holder.tvTem.setText(nowBean.getTem());
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
            }
        });

        queue.add(request);  // 将请求添加到队列中
        return convertView;
    }

    static class ViewHolder {
        TextView tvCity, tvTem;
    }
}