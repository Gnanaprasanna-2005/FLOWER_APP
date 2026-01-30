package com.example.appflower;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import com.bumptech.glide.Glide;

public class FlowersAdapter extends RecyclerView.Adapter<FlowersAdapter.FlowerViewHolder> {

    private List<Flower> flowerList;

    public FlowersAdapter(List<Flower> flowerList) {
        this.flowerList = flowerList;
    }

    @NonNull
    @Override
    public FlowerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_flower, parent, false);
        return new FlowerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FlowerViewHolder holder, int position) {
        Flower flower = flowerList.get(position);
        holder.tvName.setText(flower.getName());
        holder.tvPrice.setText(flower.getPrice());
        holder.tvRating.setText(String.valueOf(flower.getRating()));
        
        // Use Glide to load image from URL or Resource
        if (flower.getResId() != 0) {
            Glide.with(holder.itemView.getContext())
                    .load(flower.getResId())
                    .into(holder.imgFlower);
        } else if (flower.getImageUrl() != null && !flower.getImageUrl().isEmpty()) {
            String fullUrl = ApiClient.getBaseUrl() + flower.getImageUrl();
            Glide.with(holder.itemView.getContext())
                    .load(fullUrl)
                    .into(holder.imgFlower);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), ProductDetailsActivity.class);
            intent.putExtra("flower_name", flower.getName());
            intent.putExtra("flower_price", flower.getPrice());
            intent.putExtra("flower_image_url", flower.getImageUrl());
            intent.putExtra("flower_res_id", flower.getResId());
            intent.putExtra("flower_description", flower.getDescription());
            intent.putExtra("flower_rating", flower.getRating());
            intent.putExtra("seller_id", flower.getSellerId());
            intent.putExtra("bouquet_id", flower.getId());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return flowerList.size();
    }

    public static class FlowerViewHolder extends RecyclerView.ViewHolder {
        ImageView imgFlower;
        TextView tvName, tvPrice, tvRating;

        public FlowerViewHolder(@NonNull View itemView) {
            super(itemView);
            imgFlower = itemView.findViewById(R.id.img_flower);
            tvName = itemView.findViewById(R.id.tv_flower_name);
            tvPrice = itemView.findViewById(R.id.tv_flower_price);
            tvRating = itemView.findViewById(R.id.tv_flower_rating);
        }
    }
}
