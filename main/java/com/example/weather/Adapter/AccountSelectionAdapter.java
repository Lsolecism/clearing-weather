package com.example.weather.Adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.weather.Data.DatabaseHelper;
import com.example.weather.R;

import java.io.File;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class AccountSelectionAdapter extends RecyclerView.Adapter<AccountSelectionAdapter.ViewHolder> {
    
    private Context context;
    private List<DatabaseHelper.UserInfo> userList;
    private String currentUsername;
    private OnAccountClickListener listener;
    
    public interface OnAccountClickListener {
        void onAccountClick(DatabaseHelper.UserInfo userInfo);
    }
    
    public AccountSelectionAdapter(Context context, List<DatabaseHelper.UserInfo> userList, String currentUsername, OnAccountClickListener listener) {
        this.context = context;
        this.userList = userList;
        this.currentUsername = currentUsername;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_account_selection, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DatabaseHelper.UserInfo userInfo = userList.get(position);
        
        // 设置用户名
        holder.tvUsername.setText(userInfo.getUsername());
        
        // 设置邮箱
        String email = userInfo.getEmail();
        if (email != null && !email.isEmpty()) {
            holder.tvEmail.setText(email);
        } else {
            holder.tvEmail.setText("未设置邮箱");
        }
        
        // 设置头像
        loadUserAvatar(holder.ivAvatar, userInfo.getUsername(), userInfo.getAvatarPath());
        
        // 显示当前用户标识
        if (userInfo.getUsername().equals(currentUsername)) {
            holder.ivCurrentIndicator.setVisibility(View.VISIBLE);
        } else {
            holder.ivCurrentIndicator.setVisibility(View.GONE);
        }
        
        // 设置点击事件
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAccountClick(userInfo);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return userList.size();
    }
    
    private void loadUserAvatar(CircleImageView imageView, String username, String avatarPath) {
        try {
            if (avatarPath != null && !avatarPath.isEmpty()) {
                File avatarFile = new File(avatarPath);
                if (avatarFile.exists()) {
                    Bitmap bitmap = BitmapFactory.decodeFile(avatarPath);
                    if (bitmap != null) {
                        imageView.setImageBitmap(bitmap);
                        return;
                    }
                }
            }
            
            // 尝试用用户名查找头像文件
            File avatarDir = new File(context.getFilesDir(), "avatars");
            File avatarFile = new File(avatarDir, username + "_avatar.jpg");
            if (avatarFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(avatarFile.getAbsolutePath());
                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap);
                    return;
                }
            }
            
            // 使用默认头像
            imageView.setImageResource(R.drawable.default_avatar);
        } catch (Exception e) {
            e.printStackTrace();
            imageView.setImageResource(R.drawable.default_avatar);
        }
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        CircleImageView ivAvatar;
        TextView tvUsername;
        TextView tvEmail;
        ImageView ivCurrentIndicator;
        
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivAvatar = itemView.findViewById(R.id.iv_account_avatar);
            tvUsername = itemView.findViewById(R.id.tv_account_username);
            tvEmail = itemView.findViewById(R.id.tv_account_email);
            ivCurrentIndicator = itemView.findViewById(R.id.iv_current_indicator);
        }
    }
} 