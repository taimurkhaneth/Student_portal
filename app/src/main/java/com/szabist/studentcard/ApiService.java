package com.szabist.studentcard;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Dedicated REST API service layer (separated from UI) using HttpURLConnection and JSON.
 * Connects to JSONPlaceholder public testing API for GET, POST, PUT, PATCH, and DELETE operations.
 */
public class ApiService {

    public static final String BASE_URL = "https://jsonplaceholder.typicode.com";
    private static final int TIMEOUT_MS = 10000;

    public interface ApiCallback<T> {
        void onSuccess(T result, int statusCode);
        void onError(String message, int statusCode);
    }

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public void getNotices(ApiCallback<List<ApiNotice>> callback) {
        executor.execute(() -> {
            try {
                HttpResult res = executeRequest("GET", BASE_URL + "/posts?_limit=8", null);
                if (res.code >= 200 && res.code < 300) {
                    JSONArray array = new JSONArray(res.body);
                    List<ApiNotice> notices = new ArrayList<>();
                    for (int i = 0; i < array.length(); i++) {
                        JSONObject obj = array.getJSONObject(i);
                        notices.add(parseNotice(obj));
                    }
                    postSuccess(callback, notices, res.code);
                } else {
                    postError(callback, "HTTP Error " + res.code, res.code);
                }
            } catch (Exception e) {
                postError(callback, "Network error: " + e.getMessage(), -1);
            }
        });
    }

    public void createNotice(String title, String body, ApiCallback<ApiNotice> callback) {
        executor.execute(() -> {
            try {
                JSONObject payload = new JSONObject();
                payload.put("title", title);
                payload.put("body", body);
                payload.put("userId", 1);

                HttpResult res = executeRequest("POST", BASE_URL + "/posts", payload.toString());
                if (res.code >= 200 && res.code < 300) {
                    JSONObject obj = new JSONObject(res.body);
                    postSuccess(callback, parseNotice(obj), res.code);
                } else {
                    postError(callback, "Create failed (HTTP " + res.code + ")", res.code);
                }
            } catch (Exception e) {
                postError(callback, "Network error: " + e.getMessage(), -1);
            }
        });
    }

    public void updateNoticePut(long id, String title, String body, ApiCallback<ApiNotice> callback) {
        executor.execute(() -> {
            try {
                JSONObject payload = new JSONObject();
                payload.put("id", id);
                payload.put("title", title);
                payload.put("body", body);
                payload.put("userId", 1);

                HttpResult res = executeRequest("PUT", BASE_URL + "/posts/" + id, payload.toString());
                if (res.code >= 200 && res.code < 300) {
                    JSONObject obj = new JSONObject(res.body);
                    postSuccess(callback, parseNotice(obj), res.code);
                } else {
                    postError(callback, "Update failed (HTTP " + res.code + ")", res.code);
                }
            } catch (Exception e) {
                postError(callback, "Network error: " + e.getMessage(), -1);
            }
        });
    }

    public void patchNoticeTitle(long id, String title, ApiCallback<ApiNotice> callback) {
        executor.execute(() -> {
            try {
                JSONObject payload = new JSONObject();
                payload.put("title", title);

                HttpResult res = executeRequest("PATCH", BASE_URL + "/posts/" + id, payload.toString());
                if (res.code >= 200 && res.code < 300) {
                    JSONObject obj = new JSONObject(res.body);
                    postSuccess(callback, parseNotice(obj), res.code);
                } else {
                    postError(callback, "Patch failed (HTTP " + res.code + ")", res.code);
                }
            } catch (Exception e) {
                postError(callback, "Network error: " + e.getMessage(), -1);
            }
        });
    }

    public void deleteNotice(long id, ApiCallback<Boolean> callback) {
        executor.execute(() -> {
            try {
                HttpResult res = executeRequest("DELETE", BASE_URL + "/posts/" + id, null);
                if (res.code >= 200 && res.code < 300) {
                    postSuccess(callback, true, res.code);
                } else {
                    postError(callback, "Delete failed (HTTP " + res.code + ")", res.code);
                }
            } catch (Exception e) {
                postError(callback, "Network error: " + e.getMessage(), -1);
            }
        });
    }

    // Synchronous methods for background SyncManager
    public List<ApiNotice> fetchNoticesSync(int limit) throws Exception {
        HttpResult res = executeRequest("GET", BASE_URL + "/posts?_limit=" + limit, null);
        if (res.code < 200 || res.code >= 300) {
            throw new IllegalStateException("Cloud fetch failed with HTTP " + res.code);
        }
        JSONArray array = new JSONArray(res.body);
        List<ApiNotice> notices = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            notices.add(parseNotice(array.getJSONObject(i)));
        }
        return notices;
    }

    public long pushCreateSync(String title, String content) throws Exception {
        JSONObject payload = new JSONObject();
        payload.put("title", title);
        payload.put("body", content);
        payload.put("userId", 1);
        HttpResult res = executeRequest("POST", BASE_URL + "/posts", payload.toString());
        if (res.code < 200 || res.code >= 300) {
            throw new IllegalStateException("Cloud create failed with HTTP " + res.code);
        }
        JSONObject obj = new JSONObject(res.body);
        return obj.optLong("id", System.currentTimeMillis() % 10000);
    }

    public void pushUpdateSync(long remoteId, String title, String content) throws Exception {
        long targetId = remoteId > 0 ? remoteId : 1;
        JSONObject payload = new JSONObject();
        payload.put("id", targetId);
        payload.put("title", title);
        payload.put("body", content);
        payload.put("userId", 1);
        HttpResult res = executeRequest("PUT", BASE_URL + "/posts/" + targetId, payload.toString());
        if (res.code < 200 || res.code >= 300) {
            throw new IllegalStateException("Cloud update failed with HTTP " + res.code);
        }
    }

    public void pushDeleteSync(long remoteId) throws Exception {
        long targetId = remoteId > 0 ? remoteId : 1;
        HttpResult res = executeRequest("DELETE", BASE_URL + "/posts/" + targetId, null);
        if (res.code < 200 || res.code >= 300) {
            throw new IllegalStateException("Cloud delete failed with HTTP " + res.code);
        }
    }

    private ApiNotice parseNotice(JSONObject obj) {
        return new ApiNotice(
                obj.optLong("id", 0),
                obj.optInt("userId", 1),
                obj.optString("title", "Untitled"),
                obj.optString("body", "")
        );
    }

    private HttpResult executeRequest(String method, String urlString, String jsonBody) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        try {
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            if ("PATCH".equals(method)) {
                conn.setRequestMethod("POST");
                conn.setRequestProperty("X-HTTP-Method-Override", "PATCH");
            } else {
                conn.setRequestMethod(method);
            }
            conn.setRequestProperty("Accept", "application/json");

            if (jsonBody != null) {
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setDoOutput(true);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
                }
            }

            int code = conn.getResponseCode();
            InputStream stream = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
            StringBuilder sb = new StringBuilder();
            if (stream != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                }
            }
            return new HttpResult(code, sb.toString());
        } finally {
            conn.disconnect();
        }
    }

    private <T> void postSuccess(ApiCallback<T> callback, T result, int code) {
        mainHandler.post(() -> callback.onSuccess(result, code));
    }

    private <T> void postError(ApiCallback<T> callback, String message, int code) {
        mainHandler.post(() -> callback.onError(message, code));
    }

    private static class HttpResult {
        final int code;
        final String body;

        HttpResult(int code, String body) {
            this.code = code;
            this.body = body;
        }
    }
}
