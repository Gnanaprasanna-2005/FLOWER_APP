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

public class SellerAIRequestAdapter extends RecyclerView.Adapter<SellerAIRequestAdapter.ViewHolder> {

    private List<JSONObject> requests;
    private OnRequestClickListener listener;

    public interface OnRequestClickListener {
        void onRequestClick(JSONObject request);
    }

    public SellerAIRequestAdapter(List<JSONObject> requests, OnRequestClickListener listener) {
        this.requests = requests;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // We can reuse a simple card or create item_seller_ai_request.xml
        // For speed, let's use a simple layout with image and text
        View view = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        JSONObject request = requests.get(position);
        try {
            String buyerName = request.getString("buyer_name");
            String description = request.getString("description");
            String imageUrl = request.getString("image_url");

            holder.text1.setText("Request from " + buyerName);
            holder.text2.setText(description);
            
            holder.itemView.setOnClickListener(v -> listener.onRequestClick(request));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView text1, text2;
        ViewHolder(View itemView) {
            super(itemView);
            text1 = itemView.findViewById(android.R.id.text1);
            text2 = itemView.findViewById(android.R.id.text2);
        }
    }
}
