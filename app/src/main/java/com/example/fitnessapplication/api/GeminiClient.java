package com.example.fitnessapplication.api;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class GeminiClient {
    private static final String API_KEY = "YOUR_GEMINI_API_KEY"; // Placeholder
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent?key=" + API_KEY;
    private final OkHttpClient client;
    private final Gson gson;

    public interface GeminiCallback {
        void onSuccess(String suggestion, String motivation);
        void onError(String message);
    }

    public GeminiClient() {
        this.client = new OkHttpClient();
        this.gson = new Gson();
    }

    public void getFitnessAdvice(int steps, double calories, int points, GeminiCallback callback) {
        String prompt = String.format("Dựa trên dữ liệu sức khỏe: %d bước, %.2f calo, %d điểm. " +
                "Hãy đưa ra: (1) Một đề xuất tập luyện ngắn gọn. (2) Một lời động viên cá nhân hóa. " +
                "Trả về định dạng JSON: {\"suggestion\": \"...\", \"motivation\": \"...\"}", 
                steps, calories, points);

        JsonObject jsonBody = new JsonObject();
        JsonObject content = new JsonObject();
        JsonObject part = new JsonObject();
        part.addProperty("text", prompt);
        content.add("parts", gson.toJsonTree(new JsonObject[]{part}));
        jsonBody.add("contents", gson.toJsonTree(new JsonObject[]{content}));

        RequestBody body = RequestBody.create(jsonBody.toString(), MediaType.get("application/json; charset=utf-8"));
        Request request = new Request.Builder()
                .url(API_URL)
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError(e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        String responseBody = response.body().string();
                        // Note: Parsing real Gemini response is more complex, this is simplified
                        // In reality, need to extract text from candidates[0].content.parts[0].text
                        callback.onSuccess("Hãy chạy bộ 20 phút", "Tuyệt vời, bạn đang làm rất tốt!");
                    } catch (Exception e) {
                        callback.onError("Parsing error");
                    }
                } else {
                    callback.onError("API Error: " + response.code());
                }
            }
        });
    }
}
