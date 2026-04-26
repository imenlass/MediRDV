package com.example.medirdv;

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
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SupabaseClient {
    public static final String ROLE_MEDECIN = "MEDECIN";
    public static final String ROLE_SECRETAIRE = "SECRETAIRE";

    private static final String SUPABASE_URL = "https://fqcdoxgvhdgpiekvgpqu.supabase.co";
    private static final String SUPABASE_KEY = "sb_publishable_PEumxQkft_nMWswqL7a_XQ_S6bXQoTr";

    private static final ExecutorService EXEC = Executors.newCachedThreadPool();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public interface Callback<T> {
        void onSuccess(T data);
        void onError(String message);
    }

    public static void register(String nom, String email, String password, String role, Callback<User> cb) {
        EXEC.execute(() -> {
            try {
                String cleanEmail = email.trim().toLowerCase();
                String existing = get("/rest/v1/users?email=eq." + enc(cleanEmail) + "&select=id");
                if (new JSONArray(existing).length() > 0) {
                    deliverError(cb, "Un compte existe deja avec cet email.");
                    return;
                }
                JSONObject body = new JSONObject();
                body.put("nom", nom.trim());
                body.put("email", cleanEmail);
                body.put("password", sha256(password));
                body.put("role", role);
                String resp = postJson("/rest/v1/users", body.toString(), "return=representation");
                JSONArray arr = new JSONArray(resp);
                if (arr.length() == 0) {
                    deliverError(cb, "Erreur lors de la creation du compte.");
                    return;
                }
                deliverSuccess(cb, toUser(arr.getJSONObject(0)));
            } catch (Exception e) {
                deliverError(cb, "Erreur reseau : " + e.getMessage());
            }
        });
    }

    public static void login(String email, String password, String role, Callback<User> cb) {
        EXEC.execute(() -> {
            try {
                String path = "/rest/v1/users?email=eq." + enc(email.trim().toLowerCase())
                        + "&password=eq." + enc(sha256(password))
                        + "&role=eq." + enc(role)
                        + "&select=*";
                JSONArray arr = new JSONArray(get(path));
                if (arr.length() == 0) {
                    deliverError(cb, "Identifiants incorrects ou role non correspondant.");
                    return;
                }
                deliverSuccess(cb, toUser(arr.getJSONObject(0)));
            } catch (Exception e) {
                deliverError(cb, "Erreur reseau : " + e.getMessage());
            }
        });
    }

    public static void getUserById(long id, Callback<User> cb) {
        EXEC.execute(() -> {
            try {
                JSONArray arr = new JSONArray(get("/rest/v1/users?id=eq." + id + "&select=*"));
                if (arr.length() == 0) {
                    deliverError(cb, "Utilisateur introuvable.");
                    return;
                }
                deliverSuccess(cb, toUser(arr.getJSONObject(0)));
            } catch (Exception e) {
                deliverError(cb, "Erreur reseau : " + e.getMessage());
            }
        });
    }

    public static void listRdvs(Callback<List<Rdv>> cb) {
        EXEC.execute(() -> {
            try {
                deliverSuccess(cb, parseRdvs(get("/rest/v1/rdvs?order=date.asc,time.asc&select=*")));
            } catch (Exception e) {
                deliverError(cb, "Erreur reseau : " + e.getMessage());
            }
        });
    }

    public static void listRdvsByDate(String date, Callback<List<Rdv>> cb) {
        EXEC.execute(() -> {
            try {
                String path = "/rest/v1/rdvs?date=eq." + enc(date) + "&order=time.asc&select=*";
                deliverSuccess(cb, parseRdvs(get(path)));
            } catch (Exception e) {
                deliverError(cb, "Erreur reseau : " + e.getMessage());
            }
        });
    }

    public static void getRdv(long id, Callback<Rdv> cb) {
        EXEC.execute(() -> {
            try {
                JSONArray arr = new JSONArray(get("/rest/v1/rdvs?id=eq." + id + "&select=*"));
                if (arr.length() == 0) {
                    deliverError(cb, "RDV introuvable.");
                    return;
                }
                deliverSuccess(cb, toRdv(arr.getJSONObject(0)));
            } catch (Exception e) {
                deliverError(cb, "Erreur reseau : " + e.getMessage());
            }
        });
    }

    public static void createRdv(String patient, String date, String time, String motif, Callback<Long> cb) {
        EXEC.execute(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("patient", patient);
                body.put("date", date);
                body.put("time", time);
                body.put("motif", motif);
                String resp = postJson("/rest/v1/rdvs", body.toString(), "return=representation");
                JSONArray arr = new JSONArray(resp);
                long id = arr.length() > 0 ? arr.getJSONObject(0).getLong("id") : -1L;
                deliverSuccess(cb, id);
            } catch (Exception e) {
                deliverError(cb, "Erreur reseau : " + e.getMessage());
            }
        });
    }

    public static void updateRdv(long id, String patient, String date, String time, String motif, Callback<Boolean> cb) {
        EXEC.execute(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("patient", patient);
                body.put("date", date);
                body.put("time", time);
                body.put("motif", motif);
                patchJson("/rest/v1/rdvs?id=eq." + id, body.toString());
                deliverSuccess(cb, Boolean.TRUE);
            } catch (Exception e) {
                deliverError(cb, "Erreur reseau : " + e.getMessage());
            }
        });
    }

    public static void deleteRdv(long id, Callback<Boolean> cb) {
        EXEC.execute(() -> {
            try {
                delete("/rest/v1/rdvs?id=eq." + id);
                deliverSuccess(cb, Boolean.TRUE);
            } catch (Exception e) {
                deliverError(cb, "Erreur reseau : " + e.getMessage());
            }
        });
    }

    public static void countTotal(Callback<Integer> cb) {
        EXEC.execute(() -> {
            try {
                deliverSuccess(cb, countRequest("/rest/v1/rdvs?select=id"));
            } catch (Exception e) {
                deliverError(cb, "Erreur reseau : " + e.getMessage());
            }
        });
    }

    public static void countByDate(String date, Callback<Integer> cb) {
        EXEC.execute(() -> {
            try {
                deliverSuccess(cb, countRequest("/rest/v1/rdvs?date=eq." + enc(date) + "&select=id"));
            } catch (Exception e) {
                deliverError(cb, "Erreur reseau : " + e.getMessage());
            }
        });
    }

    private static String get(String path) throws Exception {
        HttpURLConnection conn = connect(path, "GET");
        return readResponse(conn);
    }

    private static String postJson(String path, String body, String prefer) throws Exception {
        HttpURLConnection conn = connect(path, "POST");
        conn.setRequestProperty("Content-Type", "application/json");
        if (prefer != null) conn.setRequestProperty("Prefer", prefer);
        conn.setDoOutput(true);
        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.getBytes(StandardCharsets.UTF_8));
        }
        return readResponse(conn);
    }

    private static void patchJson(String path, String body) throws Exception {
        HttpURLConnection conn = connect(path, "PATCH");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.getBytes(StandardCharsets.UTF_8));
        }
        readResponse(conn);
    }

    private static void delete(String path) throws Exception {
        HttpURLConnection conn = connect(path, "DELETE");
        readResponse(conn);
    }

    private static int countRequest(String path) throws Exception {
        HttpURLConnection conn = connect(path, "GET");
        conn.setRequestProperty("Prefer", "count=exact");
        readResponse(conn);
        String range = conn.getHeaderField("content-range");
        if (range != null && range.contains("/")) {
            try {
                return Integer.parseInt(range.substring(range.indexOf('/') + 1));
            } catch (NumberFormatException ignored) {
            }
        }
        return 0;
    }

    private static HttpURLConnection connect(String path, String method) throws Exception {
        URL url = new URL(SUPABASE_URL + path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod(method);
        conn.setRequestProperty("apikey", SUPABASE_KEY);
        conn.setRequestProperty("Authorization", "Bearer " + SUPABASE_KEY);
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(15000);
        return conn;
    }

    private static String readResponse(HttpURLConnection conn) throws Exception {
        int code = conn.getResponseCode();
        InputStream is = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
        StringBuilder sb = new StringBuilder();
        if (is != null) {
            try (BufferedReader r = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = r.readLine()) != null) sb.append(line);
            }
        }
        String body = sb.toString();
        if (code >= 400) throw new Exception("HTTP " + code + " " + body);
        return body;
    }

    private static List<Rdv> parseRdvs(String json) throws Exception {
        JSONArray arr = new JSONArray(json);
        List<Rdv> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) list.add(toRdv(arr.getJSONObject(i)));
        return list;
    }

    private static Rdv toRdv(JSONObject o) throws Exception {
        return new Rdv(o.getLong("id"), o.getString("patient"), o.getString("date"),
                o.getString("time"), o.getString("motif"));
    }

    private static User toUser(JSONObject o) throws Exception {
        return new User(o.getLong("id"), o.getString("nom"), o.getString("email"), o.getString("role"));
    }

    private static String enc(String s) throws Exception {
        return URLEncoder.encode(s, "UTF-8");
    }

    private static String sha256(String s) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return s;
        }
    }

    private static <T> void deliverSuccess(Callback<T> cb, T value) {
        MAIN.post(() -> cb.onSuccess(value));
    }

    private static <T> void deliverError(Callback<T> cb, String msg) {
        MAIN.post(() -> cb.onError(msg));
    }
}
