package com.example.appflower;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;

import org.json.JSONObject;

public class AIProcessingActivity extends AppCompatActivity {
    private int progressStatus = 0;
    private final Handler handler = new Handler();
    private boolean isApiCallComplete = false;
    private String generatedImageUrl = "";
    private String generatedDescription = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_processing);

        ProgressBar progressBar = findViewById(R.id.determinateBar);
        TextView progressText = findViewById(R.id.progress_text);
        ImageView processingImage = findViewById(R.id.bouquet_image);

        final String occasion = getIntent().getStringExtra("occasion");
        final String flowers = getIntent().getStringExtra("flowers");
        final String color = getIntent().getStringExtra("color");
        
        final String userPrompt = (occasion != null ? occasion : "") + " " + (flowers != null ? flowers : "");

        // 1. Fetch Image from our local PHP backend using HF Stable Diffusion
        new FetchUnifiedImageTask(occasion, flowers, color).execute();

        // 2. Fetch Description
        new FetchAIDescriptionTask(userPrompt).execute();

        // 3. Progress logic
        new Thread(() -> {
            while (progressStatus < 100) {
                if (progressStatus < 95) {
                    progressStatus += 1;
                } else if (isApiCallComplete) {
                    progressStatus = 100;
                }

                handler.post(() -> {
                    if (progressBar != null) progressBar.setProgress(progressStatus);
                    if (progressText != null) progressText.setText(progressStatus + "%");
                });
                
                try { Thread.sleep(70); } catch (Exception e) {}
                if (progressStatus >= 100) break;
            }
            
            handler.post(() -> {
                Intent intent = new Intent(AIProcessingActivity.this, AIBouquetResultActivity.class);
                intent.putExtra("image_url", generatedImageUrl);
                intent.putExtra("description", generatedDescription);
                intent.putExtra("original_prompt", userPrompt);
                startActivity(intent);
                finish();
            });
        }).start();
    }

    private class FetchUnifiedImageTask extends AsyncTask<Void, Void, String> {
        private String occasion, flowers, color;

        public FetchUnifiedImageTask(String occasion, String flowers, String color) {
            this.occasion = occasion;
            this.flowers = flowers;
            this.color = color;
            Log.d("AI_DEBUG", "Starting HF Stable Diffusion task for: " + occasion);
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                JSONObject postData = new JSONObject();
                postData.put("occasion", occasion);
                postData.put("flowers", flowers);
                postData.put("color", color);
                
                String response = ApiClient.syncPost("ai/generate_image.php", postData);
                if (response != null) {
                    JSONObject json = new JSONObject(response);
                    return json.optString("image_url", "https://loremflickr.com/1024/1024/bouquet,flower");
                }
            } catch (Exception e) {
                Log.e("AI_DEBUG", "HF fetch failed", e);
            }
            return "https://loremflickr.com/1024/1024/bouquet,flower";
        }

        @Override
        protected void onPostExecute(String result) {
            generatedImageUrl = result;
            ImageView processingImage = findViewById(R.id.bouquet_image);
            if (processingImage != null) {
                Glide.with(AIProcessingActivity.this)
                    .load(generatedImageUrl)
                    .placeholder(R.drawable.flower)
                    .error(R.drawable.orchidsflower)
                    .circleCrop()
                    .into(processingImage);
            }
        }
    }

    private class FetchAIDescriptionTask extends AsyncTask<Void, Void, String> {
        private String userPrompt;

        public FetchAIDescriptionTask(String userPrompt) {
            this.userPrompt = userPrompt;
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                JSONObject postData = new JSONObject();
                postData.put("prompt", userPrompt);
                
                String response = ApiClient.syncPost("ai/generate_bouquet.php", postData);
                if (response != null) {
                    JSONObject json = new JSONObject(response);
                    if (json.has("data")) {
                        JSONObject data = json.getJSONObject("data");
                        return data.optString("description", "A stunning " + userPrompt + " bouquet.");
                    }
                }
            } catch (Exception e) {
                Log.e("AI_DEBUG", "AI Description fetch failed", e);
            }
            return "A Masterpiece bouquet accurately crafted for your special occasion.";
        }

        @Override
        protected void onPostExecute(String result) {
            generatedDescription = result;
            isApiCallComplete = true; 
            Log.d("AI_DEBUG", "AI response received from backend.");
        }
    }
}
