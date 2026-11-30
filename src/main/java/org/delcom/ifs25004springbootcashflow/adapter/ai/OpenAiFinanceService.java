package org.delcom.ifs25004springbootcashflow.adapter.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.delcom.ifs25004springbootcashflow.domain.Generated;
import org.delcom.ifs25004springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25004springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25004springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25004springbootcashflow.domain.repository.IFinanceAiService;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/** Adapter HTTP ke API OpenAI-compatible (POST {endpoint}/chat/completions). */
public class OpenAiFinanceService implements IFinanceAiService {
    /** Abstraksi transport HTTP agar bisa diganti saat pengujian. */
    @FunctionalInterface
    public interface Transport {
        String post(String url, String apiKey, String body) throws IOException, InterruptedException;
    }

    static final String SYSTEM_PROMPT = "Anda adalah asisten pencatat keuangan. Ubah teks pengguna menjadi "
            + "transaksi keuangan. Balas HANYA dengan JSON array tanpa teks lain, setiap elemen berbentuk "
            + "{\"description\": string, \"amount\": bilangan bulat positif dalam rupiah, "
            + "\"type\": \"INCOME\" atau \"EXPENSE\"}.";

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final String endpoint;
    private final String apiKey;
    private final String model;
    private final Transport transport;

    public OpenAiFinanceService(String endpoint, String apiKey, String model) {
        this(endpoint, apiKey, model, httpTransport());
    }

    public OpenAiFinanceService(String endpoint, String apiKey, String model, Transport transport) {
        this.endpoint = endpoint;
        this.apiKey = apiKey;
        this.model = model;
        this.transport = transport;
    }

    @Override
    public List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException {
        if (isBlank(endpoint) || isBlank(apiKey) || isBlank(model)) {
            throw new DomainException("Konfigurasi AI belum lengkap (OPENAI_ENDPOINT / OPENAI_KEY / OPENAI_MODEL)");
        }
        String url = endpoint.replaceAll("/+$", "") + "/chat/completions";
        try {
            String response = transport.post(url, apiKey, buildBody(prompt));
            return parseTransactions(extractContent(response));
        } catch (IOException e) {
            throw new DomainException("Gagal menghubungi layanan AI: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DomainException("Permintaan AI dibatalkan");
        }
    }

    String buildBody(String prompt) {
        ObjectNode root = MAPPER.createObjectNode();
        root.put("model", model);
        root.put("temperature", 0.2);
        ArrayNode messages = root.putArray("messages");
        messages.addObject().put("role", "system").put("content", SYSTEM_PROMPT);
        messages.addObject().put("role", "user").put("content", prompt);
        return root.toString();
    }

    static String extractContent(String response) throws DomainException {
        try {
            return MAPPER.readTree(response).path("choices").path(0).path("message").path("content").asText("");
        } catch (JsonProcessingException e) {
            throw new DomainException("Respons AI bukan JSON yang valid");
        }
    }

    /** Parse teks balasan (boleh berisi ```json ... ```) menjadi daftar transaksi; elemen tidak valid dilewati. */
    static List<AiGeneratedTransaction> parseTransactions(String content) throws DomainException {
        int start = content.indexOf('[');
        int end = content.lastIndexOf(']');
        if (start < 0 || end < start) {
            throw new DomainException("Respons AI tidak berisi daftar transaksi");
        }
        JsonNode array;
        try {
            array = MAPPER.readTree(content.substring(start, end + 1));
        } catch (JsonProcessingException e) {
            throw new DomainException("Format JSON dari AI tidak valid");
        }
        List<AiGeneratedTransaction> result = new ArrayList<>();
        for (JsonNode node : array) {
            String description = node.path("description").asText("").trim();
            long amount = Math.abs(node.path("amount").asLong(0));
            TransactionType type = parseType(node.path("type").asText(""));
            if (!description.isEmpty() && amount > 0 && type != null) {
                result.add(new AiGeneratedTransaction(description, amount, type));
            }
        }
        if (result.isEmpty()) {
            throw new DomainException("AI tidak menghasilkan transaksi yang valid");
        }
        return result;
    }

    private static TransactionType parseType(String raw) {
        for (TransactionType t : TransactionType.values()) {
            if (t.name().equalsIgnoreCase(raw.trim()) || t.label().equalsIgnoreCase(raw.trim())) {
                return t;
            }
        }
        return null;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    @Generated
    private static Transport httpTransport() {
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();
        return (url, key, body) -> {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(90))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + key)
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new IOException("HTTP " + response.statusCode());
            }
            return response.body();
        };
    }
}
