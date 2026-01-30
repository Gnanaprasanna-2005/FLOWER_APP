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

public class ShopAdapter extends RecyclerView.Adapter<ShopAdapter.ViewHolder> {

    private List<JSONObject> shops;
    private OnShopClickListener listener;

    public interface OnShopClickListener {
        void onShopClick(JSONObject shop);
    }

    public ShopAdapter(List<JSONObject> shops, OnShopClickListener listener) {
        this.shops = shops;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_shop, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        JSONObject shop = shops.get(position);
        try {
            holder.tvName.setText(shop.getString("shop_name"));
            holder.tvAddress.setText(shop.getString("address"));
            
            String imgPath = shop.optString("proof_image");
            if (!imgPath.isEmpty()) {
                Glide.with(holder.itemView.getContext())
                     .load(ApiClient.getBaseUrl() + imgPath)
                     .placeholder(R.drawable.logo)
                     .into(holder.imgShop);
            }
            
            holder.itemView.setOnClickListener(v -> listener.onShopClick(shop));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return shops.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgShop;
        TextView tvName, tvAddress;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgShop = itemView.findViewById(R.id.img_shop);
            tvName = itemView.findViewById(R.id.tv_shop_name);
            tvAddress = itemView.findViewById(R.id.tv_shop_address);
        }
    }
}
