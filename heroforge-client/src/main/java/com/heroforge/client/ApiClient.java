package com.heroforge.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Client HTTP générique de l'API HeroForge (java.net.http + Jackson).
 * Les réponses d'erreur du serveur ({@code {statut, message}}) deviennent des {@link ApiException}.
 */
public class ApiClient {

    public static final String URL_PAR_DEFAUT = "http://localhost:8080/api";

    private final String baseUrl;
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();
    private final ObjectMapper json = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    /** URL lue dans -Dheroforge.api, puis HEROFORGE_API, sinon localhost:8080. */
    public static ApiClient depuisConfiguration() {
        String url = System.getProperty("heroforge.api");
        if (url == null || url.isBlank()) {
            url = System.getenv("HEROFORGE_API");
        }
        return new ApiClient(url == null || url.isBlank() ? URL_PAR_DEFAUT : url);
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public <T> T get(String chemin, Class<T> type) {
        return lire(envoyer("GET", chemin, null), type);
    }

    public <T> T get(String chemin, TypeReference<T> type) {
        return lire(envoyer("GET", chemin, null), type);
    }

    public <T> T post(String chemin, Object corps, Class<T> type) {
        return lire(envoyer("POST", chemin, corps), type);
    }

    public <T> T post(String chemin, Object corps, TypeReference<T> type) {
        return lire(envoyer("POST", chemin, corps), type);
    }

    public <T> T put(String chemin, Object corps, Class<T> type) {
        return lire(envoyer("PUT", chemin, corps), type);
    }

    public <T> T patch(String chemin, Object corps, Class<T> type) {
        return lire(envoyer("PATCH", chemin, corps), type);
    }

    public <T> T delete(String chemin, Class<T> type) {
        return lire(envoyer("DELETE", chemin, null), type);
    }

    public void delete(String chemin) {
        envoyer("DELETE", chemin, null);
    }

    public static String encoder(String valeur) {
        return URLEncoder.encode(valeur, StandardCharsets.UTF_8);
    }

    // ----- Implémentation ---------------------------------------------------------------

    private String envoyer(String methode, String chemin, Object corps) {
        try {
            HttpRequest.BodyPublisher publisher = corps == null
                    ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(corps), StandardCharsets.UTF_8);
            HttpRequest requete = HttpRequest.newBuilder(URI.create(baseUrl + chemin))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .header("Accept", "application/json")
                    .method(methode, publisher)
                    .build();
            HttpResponse<String> reponse = http.send(requete, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (reponse.statusCode() >= 400) {
                throw new ApiException(reponse.statusCode(), messageErreur(reponse));
            }
            return reponse.body();
        } catch (IOException e) {
            throw new ApiException(0, "Serveur injoignable (" + baseUrl + "). "
                    + "Vérifiez que le back-end est démarré.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(0, "Requête interrompue");
        }
    }

    private String messageErreur(HttpResponse<String> reponse) {
        try {
            JsonNode n = json.readTree(reponse.body());
            if (n != null && n.hasNonNull("message")) {
                return n.get("message").asText();
            }
        } catch (IOException | RuntimeException ignore) {
            // corps non JSON : message générique ci-dessous
        }
        return "Erreur HTTP " + reponse.statusCode();
    }

    private <T> T lire(String corps, Class<T> type) {
        if (type == Void.class || corps == null || corps.isBlank()) {
            return null;
        }
        try {
            return json.readValue(corps, type);
        } catch (IOException e) {
            throw new ApiException(0, "Réponse du serveur illisible : " + e.getMessage());
        }
    }

    private <T> T lire(String corps, TypeReference<T> type) {
        if (corps == null || corps.isBlank()) {
            return null;
        }
        try {
            return json.readValue(corps, type);
        } catch (IOException e) {
            throw new ApiException(0, "Réponse du serveur illisible : " + e.getMessage());
        }
    }
}
