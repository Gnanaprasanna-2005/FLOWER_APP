package com.example.appflower;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class FloristAdapter extends RecyclerView.Adapter<FloristAdapter.ViewHolder> {

    private List<Florist> florists;
    private OnFloristClickListener listener;
    private int selectedPosition = -1;

    public interface OnFloristClickListener {
        void onFloristClick(Florist florist);
    }

    public static class Florist {
        public String id;
        public String name;
        public String distance;
        public String rating;

        public String imageUrl;

        public Florist(String id, String name, String distance, String rating) {
            this(id, name, distance, rating, "");
        }

        public Florist(String id, String name, String distance, String rating, String imageUrl) {
            this.id = id;
            this.name = name;
            this.distance = distance;
            this.rating = rating;
            this.imageUrl = imageUrl;
        }
    }

    public FloristAdapter(List<Florist> florists, OnFloristClickListener listener) {
        this.florists = florists;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_florist, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Florist florist = florists.get(position);
        holder.name.setText(florist.name);
        
        if (florist.imageUrl != null && !florist.imageUrl.isEmpty()) {
            com.bumptech.glide.Glide.with(holder.itemView.getContext())
                .load(florist.imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .centerCrop()
                .into(holder.image);
        }

        // Handle Selection State Visually
        if (position == selectedPosition) {
            holder.rootLayout.setBackgroundResource(R.drawable.selected_florist_bg);
            holder.selectionCheck.setVisibility(View.VISIBLE);
        } else {
            holder.rootLayout.setBackground(null);
            holder.selectionCheck.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            int previousSelected = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            notifyItemChanged(previousSelected);
            notifyItemChanged(selectedPosition);
            listener.onFloristClick(florist);
        });
    }

    @Override
    public int getItemCount() {
        return florists.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        android.widget.ImageView image;
        android.widget.TextView name;
        android.view.View rootLayout;
        android.view.View selectionCheck;

        ViewHolder(View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.florist_image);
            name = itemView.findViewById(R.id.florist_name);
            rootLayout = itemView.findViewById(R.id.root_layout);
            selectionCheck = itemView.findViewById(R.id.selection_check);
        }
    }
}
