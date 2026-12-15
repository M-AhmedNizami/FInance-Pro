package com.mycompany.finance_management_system;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class ApiClient {

    public static String API_KEY = "Put_API_Here"; // go to aistudio fetch ur api and make sure to check the model
    private static final String MODEL = "gemini-3.5-flash-lite";
    private static final String ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/" + MODEL + ":generateContent";

    private static String esc(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': break;
                case '\t': sb.append("\\t"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String extractText(String rawJson) {
        String key = "\"text\"";
        int idx = rawJson.indexOf(key);
        if (idx == -1) return rawJson;
        int colon = rawJson.indexOf(":", idx + key.length());
        int start = rawJson.indexOf("\"", colon + 1);
        if (start == -1) return rawJson;
        StringBuilder out = new StringBuilder();
        boolean escaped = false;
        for (int i = start + 1; i < rawJson.length(); i++) {
            char c = rawJson.charAt(i);
            if (escaped) {
                switch (c) {
                    case 'n': out.append('\n'); break;
                    case 't': out.append('\t'); break;
                    case '"': out.append('"'); break;
                    case '\\': out.append('\\'); break;
                    default: out.append(c);
                }
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else if (c == '"') {
                break;
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    private static String ask(String prompt) throws Exception {
        if (API_KEY == null || API_KEY.isBlank()) {
            throw new Exception("API_KEY khali hai");
        }
        URL url = new URL(ENDPOINT + "?key=" + API_KEY.trim());
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setConnectTimeout(8000);
        con.setReadTimeout(40000);
        con.setRequestMethod("POST");
        con.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        con.setDoOutput(true);

        String body = "{\"contents\":[{\"parts\":[{\"text\":\"" + esc(prompt) + "\"}]}]}";
        try (OutputStream os = con.getOutputStream()) {
            os.write(body.getBytes(StandardCharsets.UTF_8));
        }

        int code = con.getResponseCode();
        InputStream is = code >= 400 ? con.getErrorStream() : con.getInputStream();
        String resp = is == null ? "" : new String(is.readAllBytes(), StandardCharsets.UTF_8);
        if (code >= 400) throw new Exception(resp);
        return extractText(resp);
    }

    public static String chat(String message, String name, double balance, double expense,
                              double budget, Map<String, Double> categories) throws Exception {
        return chat(message, name, balance, expense, budget, categories, "");
    }

    public static String chat(String message, String name, double balance, double expense,
                              double budget, Map<String, Double> categories, String extra) throws Exception {
        String prompt = "Finance assistant. User: " + name
                + ", Balance: " + balance + ", Expense: " + expense + ", Budget: " + budget
                + ", Categories: " + (categories == null ? "{}" : categories.toString())
                + (extra != null && !extra.isBlank() ? ", Extra: " + extra : "")
                + "\nQuestion: " + message;
        return ask(prompt);
    }

    public static String invest(double monthly, double years, int risk, double[] expenses)
            throws Exception {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < expenses.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(expenses[i]);
        }
        sb.append("]");
        String prompt = "Investment plan. Monthly: " + monthly + ", Years: " + years
                + ", Risk: " + risk + ", Expenses: " + sb;
        return ask(prompt);
    }
}