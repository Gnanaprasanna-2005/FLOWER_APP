package com.example.appflower;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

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
        
        // In a real app, you'd use Glide or Picasso here.
        // For now, we are using local resources.
        holder.imgFlower.setImageResource(flower.getImageResourceId());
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
