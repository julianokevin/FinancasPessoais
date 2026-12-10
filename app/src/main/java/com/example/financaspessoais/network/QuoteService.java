package com.example.financaspessoais.network;

import android.os.Handler;
import android.os.Looper;

import com.example.financaspessoais.model.Quote;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Busca cotações de moedas na API pública AwesomeAPI (economia.awesomeapi.com.br).
 * A requisição roda em uma thread de segundo plano e o resultado volta para a thread principal.
 */
public class QuoteService {

    public interface Callback {
        void onSuccess(List<Quote> quotes);

        void onError(String message);
    }

    private static final String API_URL =
            "https://economia.awesomeapi.com.br/json/last/USD-BRL,EUR-BRL,GBP-BRL,BTC-BRL";
    private static final String[] KEYS = {"USDBRL", "EURBRL", "GBPBRL", "BTCBRL"};
    private static final int TIMEOUT_MS = 10_000;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public void fetchQuotes(Callback callback) {
        executor.execute(() -> {
            try {
                String json = download(API_URL);
                List<Quote> quotes = parse(json);
                mainHandler.post(() -> callback.onSuccess(quotes));
            } catch (UnknownHostException e) {
                postError(callback, "Sem conexão com a internet.");
            } catch (SocketTimeoutException e) {
                postError(callback, "O servidor demorou para responder. Tente novamente.");
            } catch (HttpException e) {
                postError(callback, e.getMessage());
            } catch (IOException e) {
                postError(callback, "Falha de comunicação com o servidor.");
            } catch (JSONException | NumberFormatException e) {
                postError(callback, "A resposta do servidor veio em um formato inesperado.");
            }
        });
    }

    public void shutdown() {
        executor.shutdownNow();
    }

    private void postError(Callback callback, String message) {
        mainHandler.post(() -> callback.onError(message));
    }

    private String download(String address) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        try {
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");

            int code = connection.getResponseCode();
            if (code == 429) {
                throw new HttpException("Limite de consultas da API atingido. Aguarde um pouco e tente de novo.");
            }
            if (code != HttpURLConnection.HTTP_OK) {
                throw new HttpException("O servidor retornou erro " + code + ".");
            }

            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }
            return sb.toString();
        } finally {
            connection.disconnect();
        }
    }

    private List<Quote> parse(String json) throws JSONException {
        JSONObject root = new JSONObject(json);
        List<Quote> quotes = new ArrayList<>();
        for (String key : KEYS) {
            if (!root.has(key)) continue;
            JSONObject o = root.getJSONObject(key);
            quotes.add(new Quote(
                    o.getString("code"),
                    o.optString("name", o.getString("code")),
                    Double.parseDouble(o.getString("bid")),
                    Double.parseDouble(o.optString("pctChange", "0")),
                    Double.parseDouble(o.optString("high", "0")),
                    Double.parseDouble(o.optString("low", "0")),
                    o.optString("create_date", "")));
        }
        if (quotes.isEmpty()) {
            throw new JSONException("Nenhuma cotação encontrada");
        }
        return quotes;
    }

    /** Erro HTTP com mensagem amigável para o usuário. */
    private static class HttpException extends IOException {
        HttpException(String message) {
            super(message);
        }
    }
}
