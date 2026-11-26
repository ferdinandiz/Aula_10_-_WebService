package com.fer.aula10_webservice.rede;

import android.os.Handler;
import android.os.Looper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class ApiClient {
    public static final String BASE_URL = "https://ferdinandizdoom.com/";

    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler handler = new Handler(Looper.getMainLooper());

    public interface Callback {
        void onSuccess(String resposta);
        void onError(String mensagem);
    }

    private ApiClient() { }

    public static void get(String arquivoPhp, Map<String, String> parametros, Callback callback) {
        executor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                StringBuilder endereco = new StringBuilder(BASE_URL).append(arquivoPhp);
                if (parametros != null && !parametros.isEmpty()) {
                    endereco.append('?');
                    boolean primeiro = true;
                    for (Map.Entry<String, String> item : parametros.entrySet()) {
                        if (!primeiro) endereco.append('&');
                        primeiro = false;
                        endereco.append(URLEncoder.encode(item.getKey(), "UTF-8"));
                        endereco.append('=');
                        endereco.append(URLEncoder.encode(item.getValue(), "UTF-8"));
                    }
                }

                URL url = new URL(endereco.toString());
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                conn.setRequestProperty("Accept", "application/json, text/plain");
                int codigo = conn.getResponseCode();

                InputStream stream = codigo >= 200 && codigo < 300
                        ? conn.getInputStream() : conn.getErrorStream();
                String resposta = lerTexto(stream);
                if (codigo < 200 || codigo >= 300) {
                    throw new IOException("HTTP " + codigo + " — " + resposta);
                }
                handler.post(() -> callback.onSuccess(resposta.trim()));
            } catch (Exception erro) {
                String mensagem = erro.getMessage() == null ? erro.toString() : erro.getMessage();
                handler.post(() -> callback.onError(mensagem));
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    private static String lerTexto(InputStream stream) throws IOException {
        if (stream == null) return "";
        StringBuilder texto = new StringBuilder();
        try (BufferedReader leitor = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) texto.append(linha).append('\n');
        }
        return texto.toString();
    }
}
