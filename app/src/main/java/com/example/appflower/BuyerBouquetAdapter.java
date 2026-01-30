package com.example.appflower;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import org.json.JSONObject;
import java.util.List;

public class BuyerBouquetAdapter extends RecyclerView.Adapter<BuyerBouquetAdapter.ViewHolder> {

    private List<JSONObject> bouquets;
    private OnBouquetClickListener listener;

    public interface OnBouquetClickListener {
        void onBouquetClick(JSONObject bouquet);
    }

    public BuyerBouquetAdapter(List<JSONObject> bouquets, OnBouquetClickListener listener) {
        this.bouquets = bouquets;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_flower_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        JSONObject bouquet = bouquets.get(position);
        try {
            holder.tvName.setText(bouquet.getString("name"));
            holder.tvPrice.setText("₹" + bouquet.getString("price"));
            
            String imgUrl = bouquet.optString("image_url");
            if (!imgUrl.isEmpty()) {
                Glide.with(holder.itemView.getContext())
                     .load(ApiClient.getBaseUrl() + imgUrl)
                     .placeholder(R.drawable.red_rose)
                     .into(holder.imgBouquet);
            }
            
            holder.itemView.setOnClickListener(v -> listener.onBouquetClick(bouquet));
        } catch (Exception e) { e.printStackTrace(); }
    }

    @Override
    public int getItemCount() {
        return bouquets.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgBouquet;
        TextView tvName, tvPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgBouquet = itemView.findViewById(R.id.flower_img);
            tvName = itemView.findViewById(R.id.flower_name);
            tvPrice = itemView.findViewById(R.id.flower_price);
        }
    }
}
