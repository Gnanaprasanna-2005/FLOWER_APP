package com.example.appflower;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import org.json.JSONObject;

public class AIRequestTrackingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_request_tracking);

        ImageView backBtn = findViewById(R.id.back_btn);
        ImageView requestImg = findViewById(R.id.request_image);
        TextView statusText = findViewById(R.id.request_status_text);
        TextView sellerName = findViewById(R.id.seller_name);
        
        View dotReview = findViewById(R.id.dot_review);
        View lineReview = findViewById(R.id.line_review);
        View dotQuote = findViewById(R.id.dot_quote);
        TextView textQuote = findViewById(R.id.text_quote);
        View acceptBtn = findViewById(R.id.accept_btn);

        View dotPreparing = findViewById(R.id.dot_preparing);
        View dotDelivered = findViewById(R.id.dot_delivered);

        if (backBtn != null) backBtn.setOnClickListener(v -> finish());

        // Get data from intent
        String dataStr = getIntent().getStringExtra("request_data");
        try {
            JSONObject request = new JSONObject(dataStr);
            String status = request.getString("status");
            String imgUrl = request.getString("image_url");
            String seller = request.optString("seller_name", "a florist");
            String quotedPrice = request.optString("quoted_price", "");

            Glide.with(this).load(imgUrl).into(requestImg);
            statusText.setText("Status: " + status);
            sellerName.setText("Florist: " + seller);

            if (status.equals("Quoted")) {
                // All steps up to Quoted are Done (Green)
                markStepDone(dotReview, lineReview);
                markStepDone(dotQuote, null);
                
                textQuote.setText("Florist has quoted ₹" + quotedPrice);
                textQuote.setTextColor(android.graphics.Color.parseColor("#333333"));
                ((TextView) findViewById(R.id.title_quote)).setTextColor(android.graphics.Color.parseColor("#333333"));
                
                acceptBtn.setVisibility(View.VISIBLE);
                acceptBtn.setOnClickListener(v -> handleAccept(request));
            } else if (status.equals("Accepted") || status.equals("Paid")) {
                markStepDone(dotReview, lineReview);
                markStepDone(dotQuote, findViewById(R.id.line_quote));
                markStepDone(dotQuote, null);
                statusText.setText("Status: Paid & Confirmed");
                acceptBtn.setVisibility(View.GONE);
            } else if (status.equals("Preparing")) {
                markStepDone(dotReview, lineReview);
                markStepDone(dotQuote, findViewById(R.id.line_quote));
                markStepDone(dotPreparing, findViewById(R.id.line_preparing));
                markStepDone(dotPreparing, null);
                statusText.setText("Status: Handcrafting your bouquet");
            } else if (status.equals("Shipped") || status.equals("Delivered")) {
                markStepDone(dotReview, lineReview);
                markStepDone(dotQuote, findViewById(R.id.line_quote));
                markStepDone(dotPreparing, findViewById(R.id.line_preparing));
                markStepDone(dotDelivered, null);
                statusText.setText("Status: Out for Delivery");
            } else {
                // Pending state: Florist is reviewing
                dotReview.setBackgroundResource(R.drawable.status_dot_green);
                android.view.animation.Animation pulse = android.view.animation.AnimationUtils.loadAnimation(this, R.anim.pulse);
                dotReview.startAnimation(pulse);
                dotQuote.setBackgroundResource(R.drawable.status_dot_grey);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void markStepDone(View dot, View line) {
        if (dot != null) dot.setBackgroundResource(R.drawable.status_dot_green);
        if (line != null) line.setBackgroundColor(android.graphics.Color.parseColor("#4CAF50"));
    }

    private void handleAccept(JSONObject request) {
        try {
            String requestId = request.getString("id");
            JSONObject postData = new JSONObject();
            postData.put("request_id", requestId);
            postData.put("action", "Accepted");

            ApiClient.post("buyer/handle_ai_quotation.php", postData, new ApiClient.ApiCallback() {
                @Override
                public void onSuccess(String response) {
                    runOnUiThread(() -> {
                        try {
                            android.content.Intent intent = new android.content.Intent(AIRequestTrackingActivity.this, DeliveryDetailsActivity.class);
                            intent.putExtra("custom_bouquet_id", requestId);
                            intent.putExtra("total_price", request.getString("quoted_price"));
                            intent.putExtra("seller_id", request.getString("seller_id"));
                            startActivity(intent);
                            finish();
                        } catch (Exception e) {}
                    });
                }
                @Override
                public void onError(String error) {}
            });
        } catch (Exception e) {}
    }
}
