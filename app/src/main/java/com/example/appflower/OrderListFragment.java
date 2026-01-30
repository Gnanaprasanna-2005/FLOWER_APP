package com.example.appflower;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class OrderListFragment extends Fragment {

    private String status;

    public static OrderListFragment newInstance(String status) {
        OrderListFragment fragment = new OrderListFragment();
        Bundle args = new Bundle();
        args.putString("status", status);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            status = getArguments().getString("status");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_order_list, container, false);
        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        
        List<SellerOrder> orders = getMockOrders(status);
        recyclerView.setAdapter(new OrderAdapter(orders));
        
        return view;
    }

    private List<SellerOrder> getMockOrders(String status) {
        List<SellerOrder> allOrders = new ArrayList<>();
        allOrders.add(new SellerOrder("Alice", "Spring Delight Bouquet", "₹1299", "New", "2m ago", R.drawable.red_rose));
        allOrders.add(new SellerOrder("John", "Tulip Sunrise x2", "₹2499", "New", "15m ago", R.drawable.rose));
        allOrders.add(new SellerOrder("Mike", "Rose Elegance", "₹999", "Prep", "1h ago", R.drawable.red_rose));
        allOrders.add(new SellerOrder("Sarah", "Lily Serenity", "₹1199", "Prep", "2h ago", R.drawable.flower));
        allOrders.add(new SellerOrder("Emily Stone", "Wildflower Mix", "₹1899", "Done", "Yesterday", R.drawable.seasonal));
        allOrders.add(new SellerOrder("David", "Carnation Grace", "₹799", "Done", "2 days ago", R.drawable.red_rose));

        if (status.equals("All")) return allOrders;
        
        List<SellerOrder> filtered = new ArrayList<>();
        for (SellerOrder order : allOrders) {
            if (order.status.equalsIgnoreCase(status)) {
                filtered.add(order);
            }
        }
        return filtered;
    }

    static class SellerOrder {
        String customerName, itemName, price, status, time;
        int resId;

        SellerOrder(String customerName, String itemName, String price, String status, String time, int resId) {
            this.customerName = customerName;
            this.itemName = itemName;
            this.price = price;
            this.status = status;
            this.time = time;
            this.resId = resId;
        }
    }

    static class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {
        List<SellerOrder> orders;

        OrderAdapter(List<SellerOrder> orders) { this.orders = orders; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_seller_order, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            SellerOrder order = orders.get(position);
            holder.name.setText(order.customerName);
            holder.item.setText(order.itemName);
            holder.price.setText(order.price);
            holder.time.setText(order.time);
            holder.status.setText(order.status);
            holder.img.setImageResource(order.resId);

            if (order.status.equals("Done")) {
                holder.status.setBackgroundResource(R.drawable.rounded_button_pink);
                holder.status.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFE8F5E9));
                holder.status.setTextColor(0xFF4CAF50);
                holder.status.setText("Delivered");
            } else {
                holder.status.setBackgroundResource(R.drawable.rounded_button_pink);
                holder.status.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFFDF0FF));
                holder.status.setTextColor(0xFFE91E63);
            }
        }

        @Override
        public int getItemCount() { return orders.size(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView name, item, price, time, status;
            ImageView img;
            ViewHolder(View v) {
                super(v);
                name = v.findViewById(R.id.tv_customer_name);
                item = v.findViewById(R.id.tv_item_name);
                price = v.findViewById(R.id.tv_price);
                time = v.findViewById(R.id.tv_time);
                status = v.findViewById(R.id.tv_status);
                img = v.findViewById(R.id.img_order);
            }
        }
    }
}
