package com.cibertec.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;

@Service
public class WhatsAppService {

    private static final String VONAGE_SANDBOX_URL = "https://messages-sandbox.nexmo.com/v1/messages";

    private final HttpClient httpClient;
    private final String apiKey;
    private final String apiSecret;
    private final String fromNumber;
    private final String toNumber;

    public WhatsAppService(
            @Value("${vonage.api.key}") String apiKey,
            @Value("${vonage.api.secret}") String apiSecret,
            @Value("${vonage.whatsapp.from}") String fromNumber,
            @Value("${vonage.whatsapp.to}") String toNumber) {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.apiKey = apiKey;
        this.apiSecret = apiSecret;
        this.fromNumber = fromNumber;
        this.toNumber = toNumber;
    }

    public boolean enviarMensaje(String mensaje) {
        if (apiSecret == null || apiSecret.isBlank()) {
            System.err.println("[WhatsAppService] Falta configurar VONAGE_API_SECRET.");
            return false;
        }

        try {
            String credenciales = apiKey + ":" + apiSecret;
            String authHeader = "Basic " + Base64.getEncoder()
                    .encodeToString(credenciales.getBytes(StandardCharsets.UTF_8));

            String jsonBody = """
                    {
                      "from": "%s",
                      "to": "%s",
                      "message_type": "text",
                      "text": "%s",
                      "channel": "whatsapp"
                    }
                    """.formatted(
                    escaparJson(fromNumber),
                    escaparJson(toNumber),
                    escaparJson(mensaje)
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(VONAGE_SANDBOX_URL))
                    .timeout(Duration.ofSeconds(15))
                    .header("Authorization", authHeader)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                System.out.println("[WhatsAppService] Alerta enviada OK: " + response.body());
                return true;
            } else {
                System.err.println("[WhatsAppService] Error HTTP " + response.statusCode() + ": " + response.body());
                return false;
            }
        } catch (Exception e) {
            System.err.println("[WhatsAppService] Excepcion enviando WhatsApp: " + e.getMessage());
            return false;
        }
    }

    private String escaparJson(String texto) {
        if (texto == null) {
            return "";
        }
        return texto
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "");
    }
}
