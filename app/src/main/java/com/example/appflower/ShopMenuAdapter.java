package com.example.appflower;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class ShopMenuAdapter extends RecyclerView.Adapter<ShopMenuAdapter.ViewHolder> {

    private List<MenuItem> menuList;
    private Context context;

    public static class MenuItem {
        String id, name, price, imageUrl, description, sellerId;
        public MenuItem(String id, String name, String price, String imageUrl, String description, String sellerId) {
            this.id = id; this.name = name; this.price = price; 
            this.imageUrl = imageUrl; this.description = description; this.sellerId = sellerId;
        }
    }

    public ShopMenuAdapter(List<MenuItem> menuList, Context context) {
        this.menuList = menuList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_menu_product, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MenuItem item = menuList.get(position);
        holder.title.setText(item.name);
        holder.price.setText("₹" + item.price);
        
        Glide.with(context)
            .load(item.imageUrl)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .centerCrop()
            .into(holder.image);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ProductDetailsActivity.class);
            intent.putExtra("product_id", item.id);
            intent.putExtra("flower_name", item.name);
            intent.putExtra("flower_price", "₹" + item.price);
            intent.putExtra("flower_description", item.description);
            intent.putExtra("flower_image_url", item.imageUrl);
            intent.putExtra("bouquet_id", item.id);
            intent.putExtra("seller_id", item.sellerId);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return menuList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView title, price;
        ViewHolder(View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.product_image);
            title = itemView.findViewById(R.id.product_title);
            price = itemView.findViewById(R.id.product_price);
        }
    }
}
