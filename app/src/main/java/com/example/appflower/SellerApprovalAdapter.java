package com.example.appflower;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import org.json.JSONObject;
import java.util.List;

public class SellerApprovalAdapter extends RecyclerView.Adapter<SellerApprovalAdapter.ViewHolder> {

    private List<JSONObject> sellers;
    private OnApproveClickListener listener;

    public interface OnApproveClickListener {
        void onApproveClick(JSONObject seller);
    }

    public SellerApprovalAdapter(List<JSONObject> sellers, OnApproveClickListener listener) {
        this.sellers = sellers;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_seller_approval, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        JSONObject seller = sellers.get(position);
        try {
            String shopName = seller.getString("shop_name");
            String ownerName = seller.getString("owner_name");
            int isApproved = seller.getInt("is_approved");
            String proofImage = seller.getString("proof_image");

            holder.tvShopName.setText(shopName);
            holder.tvOwnerName.setText("Owner: " + ownerName);
            
            if (isApproved == 1) {
                holder.tvStatus.setText("Approved");
                holder.tvStatus.setTextColor(0xFF4CAF50); // Green
                holder.btnApprove.setVisibility(View.GONE);
            } else {
                holder.tvStatus.setText("Pending");
                holder.tvStatus.setTextColor(0xFFA57C82); // Pinkish Gray
                holder.btnApprove.setVisibility(View.VISIBLE);
            }

            // Load proof image
            if (proofImage != null && !proofImage.isEmpty()) {
                String fullUrl = ApiClient.getBaseUrl() + proofImage;
                Glide.with(holder.itemView.getContext()).load(fullUrl).into(holder.imgProof);
                
                holder.imgProof.setOnClickListener(v -> {
                    android.app.Dialog dialog = new android.app.Dialog(holder.itemView.getContext(), android.R.style.Theme_Black_NoTitleBar_Fullscreen);
                    ImageView iv = new ImageView(holder.itemView.getContext());
                    Glide.with(holder.itemView.getContext()).load(fullUrl).into(iv);
                    dialog.setContentView(iv);
                    dialog.show();
                    iv.setOnClickListener(v1 -> dialog.dismiss());
                });
            }

            holder.btnApprove.setOnClickListener(v -> listener.onApproveClick(seller));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return sellers.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProof;
        TextView tvShopName, tvOwnerName, tvStatus;
        Button btnApprove;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProof = itemView.findViewById(R.id.img_seller_proof);
            tvShopName = itemView.findViewById(R.id.tv_shop_name);
            tvOwnerName = itemView.findViewById(R.id.tv_owner_name);
            tvStatus = itemView.findViewById(R.id.tv_status);
            btnApprove = itemView.findViewById(R.id.btn_approve);
        }
    }
}
