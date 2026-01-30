package com.example.appflower;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class SellerBouquetAdapter extends RecyclerView.Adapter<SellerBouquetAdapter.ViewHolder> {

    private List<BouquetManager.SellerBouquet> bouquets;
    private OnBouquetClickListener listener;

    public interface OnBouquetClickListener {
        void onBouquetClick(BouquetManager.SellerBouquet bouquet);
    }

    public SellerBouquetAdapter(List<BouquetManager.SellerBouquet> bouquets, OnBouquetClickListener listener) {
        this.bouquets = bouquets;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_seller_bouquet, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BouquetManager.SellerBouquet bouquet = bouquets.get(position);
        holder.tvName.setText(bouquet.getName());
        holder.tvPrice.setText(bouquet.getPrice());
        holder.tvCategory.setText(bouquet.getCategory());

        if (bouquet.getResId() != 0) {
            Glide.with(holder.itemView.getContext()).load(bouquet.getResId()).into(holder.imgBouquet);
        } else if (bouquet.getImageUri() != null) {
            Glide.with(holder.itemView.getContext()).load(bouquet.getImageUri()).into(holder.imgBouquet);
        } else {
            // Default image if no data
            holder.imgBouquet.setImageResource(R.drawable.red_rose);
        }

        holder.itemView.setOnClickListener(v -> listener.onBouquetClick(bouquet));
    }

    @Override
    public int getItemCount() {
        return bouquets.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgBouquet;
        TextView tvName, tvPrice, tvCategory;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgBouquet = itemView.findViewById(R.id.img_bouquet);
            tvName = itemView.findViewById(R.id.tv_name);
            tvPrice = itemView.findViewById(R.id.tv_price);
            tvCategory = itemView.findViewById(R.id.tv_category);
        }
    }
}
