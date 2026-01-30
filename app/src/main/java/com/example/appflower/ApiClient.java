package com.example.appflower;

import android.os.AsyncTask;
import android.util.Log;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class ApiClient {
    // Using Local IP for Physical Mobile Device on Port 80 (XAMPP Default)
    private static final String BASE_URL = "http://192.168.137.29/flower_app_backend/";

    public static String getBaseUrl() {
        return BASE_URL;
    }

    public interface ApiCallback {
        void onSuccess(String response);
        void onError(String error);
    }

    /**
     * Sends a POST request to the specified endpoint
     */
    public static void post(String endpoint, JSONObject postData, ApiCallback callback) {
        new NetworkTask("POST", endpoint, postData, callback).execute();
    }

    /**
     * Sends a GET request to the specified endpoint
     */
    public static void get(String endpoint, ApiCallback callback) {
        new NetworkTask("GET", endpoint, null, callback).execute();
    }

    /**
     * Sends a Multipart POST request (for image upload)
     */
    public static void postMultipart(String endpoint, java.util.Map<String, String> params, String fieldName, android.net.Uri fileUri, android.content.Context context, ApiCallback callback) {
        new MultipartTask(endpoint, params, fieldName, fileUri, context, callback).execute();
    }

    private static class MultipartTask extends AsyncTask<Void, Void, String> {
        private String endpoint;
        private java.util.Map<String, String> params;
        private String fieldName;
        private android.net.Uri fileUri;
        private android.content.Context context;
        private ApiCallback callback;
        private String errorMsg;

        public MultipartTask(String endpoint, java.util.Map<String, String> params, String fieldName, android.net.Uri fileUri, android.content.Context context, ApiCallback callback) {
            this.endpoint = endpoint;
            this.params = params;
            this.fieldName = fieldName;
            this.fileUri = fileUri;
            this.context = context;
            this.callback = callback;
        }

        @Override
        protected String doInBackground(Void... voids) {
            HttpURLConnection conn = null;
            java.io.DataOutputStream dos = null;
            String lineEnd = "\r\n";
            String twoHyphens = "--";
            String boundary = "*****";
            int bytesRead, bytesAvailable, bufferSize;
            byte[] buffer;
            int maxBufferSize = 1 * 1024 * 1024;

            try {
                URL url = new URL(BASE_URL + endpoint);
                conn = (HttpURLConnection) url.openConnection();
                conn.setDoInput(true);
                conn.setDoOutput(true);
                conn.setUseCaches(false);
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Connection", "Keep-Alive");
                conn.setRequestProperty("ENCTYPE", "multipart/form-data");
                conn.setRequestProperty("Content-Type", "multipart/form-data;boundary=" + boundary);

                dos = new java.io.DataOutputStream(conn.getOutputStream());

                // Write text parameters
                for (java.util.Map.Entry<String, String> entry : params.entrySet()) {
                    dos.writeBytes(twoHyphens + boundary + lineEnd);
                    dos.writeBytes("Content-Disposition: form-data; name=\"" + entry.getKey() + "\"" + lineEnd);
                    dos.writeBytes(lineEnd);
                    dos.writeBytes(entry.getValue() + lineEnd);
                }

                // Write file data
                if (fileUri != null) {
                    dos.writeBytes(twoHyphens + boundary + lineEnd);
                    dos.writeBytes("Content-Disposition: form-data; name=\"" + fieldName + "\"; filename=\"file.jpg\"" + lineEnd);
                    dos.writeBytes(lineEnd);

                    java.io.InputStream fileInputStream = context.getContentResolver().openInputStream(fileUri);
                    bytesAvailable = fileInputStream.available();
                    bufferSize = Math.min(bytesAvailable, maxBufferSize);
                    buffer = new byte[bufferSize];

                    bytesRead = fileInputStream.read(buffer, 0, bufferSize);
                    while (bytesRead > 0) {
                        dos.write(buffer, 0, bufferSize);
                        bytesAvailable = fileInputStream.available();
                        bufferSize = Math.min(bytesAvailable, maxBufferSize);
                        bytesRead = fileInputStream.read(buffer, 0, bufferSize);
                    }
                    fileInputStream.close();
                    dos.writeBytes(lineEnd);
                }

                dos.writeBytes(twoHyphens + boundary + twoHyphens + lineEnd);
                
                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = in.readLine()) != null) {
                        sb.append(line);
                    }
                    in.close();
                    return sb.toString();
                } else {
                    errorMsg = "Server Error: " + responseCode;
                    return null;
                }

            } catch (Exception e) {
                errorMsg = "Exception: " + e.getMessage();
                Log.e("API_CLIENT", "Error", e);
                return null;
            } finally {
                if (conn != null) conn.disconnect();
                try { if (dos != null) dos.close(); } catch (Exception e) {}
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result != null) {
                callback.onSuccess(result);
            } else {
                callback.onError(errorMsg);
            }
        }
    }

    private static class NetworkTask extends AsyncTask<Void, Void, String> {
        private String method;
        private String endpoint;
        private JSONObject postData;
        private ApiCallback callback;
        private String errorMsg;

        public NetworkTask(String method, String endpoint, JSONObject postData, ApiCallback callback) {
            this.method = method;
            this.endpoint = endpoint;
            this.postData = postData;
            this.callback = callback;
        }

        @Override
        protected String doInBackground(Void... voids) {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(BASE_URL + endpoint);
                conn = (HttpURLConnection) url.openConnection();
                conn.setReadTimeout(15000);
                conn.setConnectTimeout(15000);
                conn.setRequestMethod(method);
                conn.setDoInput(true);

                if (method.equals("POST")) {
                    conn.setDoOutput(true);
                    conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                    
                    if (postData != null) {
                        OutputStream os = conn.getOutputStream();
                        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, StandardCharsets.UTF_8));
                        Log.d("API_CLIENT", "Sending POST data: " + postData.toString());
                        writer.write(postData.toString());
                        writer.flush();
                        writer.close();
                        os.close();
                    }
                }

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = in.readLine()) != null) {
                        sb.append(line);
                    }
                    in.close();
                    return sb.toString();
                } else {
                    errorMsg = "Server Error: " + responseCode;
                    return null;
                }
            } catch (Exception e) {
                errorMsg = "Exception: " + e.getMessage();
                Log.e("API_CLIENT", "Error", e);
                return null;
            } finally {
                if (conn != null) conn.disconnect();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result != null) {
                callback.onSuccess(result);
            } else {
                callback.onError(errorMsg);
            }
        }
    }

    /**
     * Sends a synchronous POST request.
     * Should only be called from background threads.
     */
    public static String syncPost(String endpoint, JSONObject postData) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(BASE_URL + endpoint);
            conn = (HttpURLConnection) url.openConnection();
            conn.setReadTimeout(15000);
            conn.setConnectTimeout(15000);
            conn.setRequestMethod("POST");
            conn.setDoInput(true);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            
            if (postData != null) {
                OutputStream os = conn.getOutputStream();
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, StandardCharsets.UTF_8));
                writer.write(postData.toString());
                writer.flush();
                writer.close();
                os.close();
            }

            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    sb.append(line);
                }
                in.close();
                return sb.toString();
            }
        } catch (Exception e) {
            Log.e("API_CLIENT", "Sync POST Error", e);
        } finally {
            if (conn != null) conn.disconnect();
        }
        return null;
    }
}
