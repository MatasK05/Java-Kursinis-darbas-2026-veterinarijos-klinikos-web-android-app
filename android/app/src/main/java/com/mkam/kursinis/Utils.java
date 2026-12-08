package com.mkam.kursinis;

import android.app.Activity;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class Utils {
    //10.0.2.2 is the computer where the emulator runs
    public static final String HOME_URL = "http://10.0.2.2:8080/api/";
    public static final String LOGIN_URL = HOME_URL + "auth/login";
    public static final String LOGOUT_URL = HOME_URL + "auth/logout";
    public static final String REGISTER_URL = HOME_URL + "auth/register";
    public static final String PETS_URL = HOME_URL + "pets";
    public static final String SERVICES_URL = HOME_URL + "services/";
    public static final String RESERVATIONS_URL = HOME_URL + "reservations";
    public static final String COMPANIES_URL = HOME_URL + "companies/";
    public static final String COMMENTS_URL = HOME_URL + "comments/";
    public static final String MESSAGES_URL = HOME_URL + "messages/";
    public static final String PHOTOS_URL = HOME_URL + "photos/";
    public static final String SCHEDULE_URL = HOME_URL + "schedule";

    public static final Gson GSON = new Gson();
    private static final Executor EXECUTOR = Executors.newFixedThreadPool(2);
    private static final Handler HANDLER = new Handler(Looper.getMainLooper());

    public interface Callback {
        void onSuccess(String response);
    }

    public interface BytesCallback {
        void onSuccess(byte[] data);
    }

    //request runs in the background, the answer comes back to the screen thread
    public static void request(Activity activity, String url, String body, String method, Callback callback) {
        EXECUTOR.execute(() -> {
            try {
                String response = sendRequest(url, body, method);
                HANDLER.post(() -> {
                    if (!activity.isFinishing()) callback.onSuccess(response);
                });
            } catch (IOException e) {
                HANDLER.post(() -> showError(activity, e));
            }
        });
    }

    public static void requestBytes(Activity activity, String url, BytesCallback callback) {
        EXECUTOR.execute(() -> {
            try {
                HttpURLConnection connection = open(url, "GET");
                int code = connection.getResponseCode();
                if (code != HttpURLConnection.HTTP_OK) throw new ApiException(code, "Nepavyko atsisiųsti nuotraukos.");
                byte[] data = readBytes(connection.getInputStream());
                HANDLER.post(() -> callback.onSuccess(data));
            } catch (IOException e) {
                HANDLER.post(() -> showError(activity, e));
            }
        });
    }

    //server forgets the token, the answer is not needed
    public static void logout() {
        SessionUser user = SessionManager.getInstance().getCurrentUser();
        SessionManager.getInstance().logout();
        if (user == null) return;
        EXECUTOR.execute(() -> {
            try {
                HttpURLConnection connection = open(LOGOUT_URL, "POST", user.getToken());
                connection.getResponseCode();
            } catch (IOException ignored) {
                //after a server restart old tokens are gone anyway
            }
        });
    }

    public static String sendRequest(String requestUrl, String requestBody, String requestMethod) throws IOException {
        HttpURLConnection connection = open(requestUrl, requestMethod);
        //body only for POST and PUT
        if (requestBody != null) {
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            OutputStream outputStream = connection.getOutputStream();
            outputStream.write(requestBody.getBytes(StandardCharsets.UTF_8));
            outputStream.close();
        }
        int code = connection.getResponseCode();
        if (code == HttpURLConnection.HTTP_NO_CONTENT) return "";
        if (code >= 200 && code < 300) return new String(readBytes(connection.getInputStream()), StandardCharsets.UTF_8);
        throw new ApiException(code, errorMessage(connection, code));
    }

    private static HttpURLConnection open(String requestUrl, String requestMethod) throws IOException {
        SessionUser user = SessionManager.getInstance().getCurrentUser();
        return open(requestUrl, requestMethod, user == null ? null : user.getToken());
    }

    private static HttpURLConnection open(String requestUrl, String requestMethod, String token) throws IOException {
        URL url = new URL(requestUrl);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod(requestMethod);
        connection.setReadTimeout(15000);
        connection.setConnectTimeout(15000);
        connection.setRequestProperty("Accept", "application/json");
        if (token != null) connection.setRequestProperty("Authorization", token);
        return connection;
    }

    //server sends {"status":400,"message":"..."}
    private static String errorMessage(HttpURLConnection connection, int code) {
        try {
            InputStream errorStream = connection.getErrorStream();
            if (errorStream == null) return "Serverio klaida (" + code + ").";
            JsonObject json = GSON.fromJson(new String(readBytes(errorStream), StandardCharsets.UTF_8), JsonObject.class);
            if (json != null && json.has("message")) return json.get("message").getAsString();
        } catch (Exception ignored) {
            //not json, use the code
        }
        return "Serverio klaida (" + code + ").";
    }

    private static byte[] readBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = inputStream.read(buffer)) != -1) {
            result.write(buffer, 0, read);
        }
        inputStream.close();
        return result.toByteArray();
    }

    private static void showError(Activity activity, IOException e) {
        if (activity.isFinishing()) return;
        if (!(e instanceof ApiException)) {
            toast(activity, "Nepavyko prisijungti prie serverio. Patikrinkite, ar paleistas backend.");
            return;
        }
        toast(activity, e.getMessage());
        //token is not valid anymore, go to login
        if (((ApiException) e).getCode() == 401 && SessionManager.getInstance().isLoggedIn()) {
            SessionManager.getInstance().logout();
            Intent intent = new Intent(activity, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            activity.startActivity(intent);
        }
    }

    public static void toast(Activity activity, String message) {
        Toast.makeText(activity, message, Toast.LENGTH_LONG).show();
    }

    //2027-01-04T08:00:00 -> 2027-01-04 08:00
    public static String date(String isoDateTime) {
        if (isoDateTime == null) return "—";
        String text = isoDateTime.replace('T', ' ');
        return text.length() > 16 ? text.substring(0, 16) : text;
    }

    public static String time(String isoTime) {
        if (isoTime == null) return "—";
        return isoTime.length() > 5 ? isoTime.substring(0, 5) : isoTime;
    }
}
