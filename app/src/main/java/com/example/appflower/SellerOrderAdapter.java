package com.example.appflower;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONObject;
import java.util.List;

public class SellerOrderAdapter extends RecyclerView.Adapter<SellerOrderAdapter.ViewHolder> {

    private List<JSONObject> orders;
    private OnOrderActionListener listener;

    public interface OnOrderActionListener {
        void onAction(JSONObject order, String action); // action: "Accepted", "Rejected", "Packed", "Delivered"
    }

    public SellerOrderAdapter(List<JSONObject> orders, OnOrderActionListener listener) {
        this.orders = orders;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_seller_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        JSONObject order = orders.get(position);
        try {
            String status = order.getString("status");
            holder.tvName.setText(order.getString("bouquet_name"));
            holder.tvBuyer.setText("Buyer: " + order.getString("buyer_name"));
            holder.tvPrice.setText("₹" + order.getString("total_price"));
            holder.tvTime.setText("#ORD-" + order.getString("id"));
            holder.tvStatus.setText(status);

            // Logic for buttons based on status
            holder.btnReject.setVisibility(View.GONE);
            if (status.equals("Pending")) {
                holder.btnAction.setText("Accept");
                holder.btnReject.setVisibility(View.VISIBLE);
            } else if (status.equals("Accepted")) {
                holder.btnAction.setText("Pack");
            } else if (status.equals("Packed")) {
                holder.btnAction.setText("Assign Delivery");
            } else if (status.equals("On the way")) {
                holder.btnAction.setText("Mark Delivered");
            } else {
                holder.btnAction.setVisibility(View.GONE);
            }

            holder.btnAction.setOnClickListener(v -> {
                String nextAction = "";
                if (status.equals("Pending")) nextAction = "Accepted";
                else if (status.equals("Accepted")) nextAction = "Packed";
                else if (status.equals("Packed")) nextAction = "On the way";
                else if (status.equals("On the way")) nextAction = "Delivered";
                listener.onAction(order, nextAction);
            });

            holder.btnReject.setOnClickListener(v -> listener.onAction(order, "Rejected"));

        } catch (Exception e) { e.printStackTrace(); }
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvBuyer, tvPrice, tvStatus, tvTime;
        Button btnAction, btnReject;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_item_name);
            tvBuyer = itemView.findViewById(R.id.tv_customer_name);
            tvPrice = itemView.findViewById(R.id.tv_price);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvTime = itemView.findViewById(R.id.tv_time);
            btnAction = itemView.findViewById(R.id.btn_action);
            btnReject = itemView.findViewById(R.id.btn_reject);
        }
    }
}
