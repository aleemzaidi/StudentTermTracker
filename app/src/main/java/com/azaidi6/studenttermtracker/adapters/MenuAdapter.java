package com.azaidi6.studenttermtracker.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.azaidi6.studenttermtracker.R;

import java.util.List;

public class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.MenuViewHolder> {

    List<String> menuItems;
    private Context context;
    private OnMenuItemClickListener onMenuItemClickListener;

    public interface OnMenuItemClickListener {
        void onMenuItemClicked(String menuItem);
    }

    public MenuAdapter(List<String> menuItems, Context context, OnMenuItemClickListener onMenuItemClickListener) {
        this.menuItems = menuItems;
        this.context = context;
        this.onMenuItemClickListener = onMenuItemClickListener;
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.menu_item, parent, false);
        return new MenuViewHolder(view, context);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        String menuItem = menuItems.get(position);
        holder.menuItemTitle.setText(menuItem);
        switch(menuItem) {
            case "Terms": holder.menuIcon.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_menu_term));
                break;
            case "Courses": holder.menuIcon.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_menu_course));
                break;
            case "Assessments": holder.menuIcon.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_menu_assessment));
                break;
            case "Instructors": holder.menuIcon.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_menu_user));
                break;
            default: holder.menuIcon.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.baseline_image_24));
        }
    }

    @Override
    public int getItemCount() {
        return menuItems.size();
    }

    public class MenuViewHolder extends RecyclerView.ViewHolder {
        private TextView menuItemTitle;
        private ImageView menuIcon;

        public MenuViewHolder(@NonNull View itemView, Context context) {
            super(itemView);
            menuItemTitle = itemView.findViewById(R.id.textMenuItemTitle);
            menuIcon = itemView.findViewById(R.id.menuIcon);
            itemView.setOnClickListener(v -> {
                onMenuItemClickListener.onMenuItemClicked(menuItemTitle.getText().toString());
            });

        }
    }
}
