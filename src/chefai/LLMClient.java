package chefai;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class LLMClient {
    private final String baseUrl;
    private final String apiKey;
    private final String model;
    private final double temperature;
    private final int maxTokens;
    private final int timeoutSeconds;
    private final HttpClient httpClient;
    private final Gson gson;

    public LLMClient() {
        this.baseUrl = ConfigLoader.getProperty("llm.baseUrl", "http://127.0.0.1:1337/v1");
        this.apiKey = ConfigLoader.getProperty("llm.apiKey", "chave-local");
        this.model = ConfigLoader.getProperty("llm.model", "qwen2.5-7b-instruct");
        this.temperature = ConfigLoader.getDoubleProperty("llm.temperature", 0.3);
        this.maxTokens = ConfigLoader.getIntProperty("llm.maxTokens", 400);
        this.timeoutSeconds = ConfigLoader.getIntProperty("llm.timeoutSeconds", 300);

        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
        this.gson = new Gson();
    }

    public String chat(String systemPrompt, String userPrompt) throws LLMException {
        String endpoint = baseUrl.endsWith("/") ? baseUrl + "chat/completions" : baseUrl + "/chat/completions";

        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("model", model);
        requestBody.addProperty("temperature", temperature);
        requestBody.addProperty("max_tokens", maxTokens);

        JsonArray messages = new JsonArray();

        JsonObject sysMsg = new JsonObject();
        sysMsg.addProperty("role", "system");
        sysMsg.addProperty("content", systemPrompt);
        messages.add(sysMsg);

        JsonObject userMsg = new JsonObject();
        userMsg.addProperty("role", "user");
        userMsg.addProperty("content", userPrompt);
        messages.add(userMsg);

        requestBody.add("messages", messages);

        JsonObject responseFormat = new JsonObject();
        responseFormat.addProperty("type", "json_object");
        requestBody.add("response_format", responseFormat);

        String jsonPayload = gson.toJson(requestBody);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload, StandardCharsets.UTF_8))
                .build();

        try {
            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
            );

            if (response.statusCode() != 200) {
                throw new LLMException("Erro na API do LLM. Código HTTP: " + response.statusCode()
                        + " - Resposta: " + response.body());
            }

            JsonObject responseJson = gson.fromJson(response.body(), JsonObject.class);
            JsonArray choices = responseJson.getAsJsonArray("choices");
            if (choices == null || choices.size() == 0) {
                throw new LLMException("Resposta do LLM veio sem escolhas (choices vazia).");
            }

            return choices.get(0).getAsJsonObject()
                    .getAsJsonObject("message")
                    .get("content").getAsString();

        } catch (java.net.ConnectException e) {
            throw new LLMException("Não foi possível conectar ao servidor local do LLM (" + baseUrl + ").\n"
                    + "Verifique se o Jan, LM Studio ou outro Model Server está rodando e com o servidor local ativo.", e);
        } catch (java.net.http.HttpTimeoutException e) {
            throw new LLMException("Timeout ao aguardar resposta do LLM (" + timeoutSeconds + "s).\n"
                    + "Considere aumentar 'llm.timeoutSeconds' ou reduzir 'llm.maxTokens' em config.properties.", e);
        } catch (IOException | InterruptedException e) {
            throw new LLMException("Erro de comunicação com o LLM: " + e.getMessage(), e);
        } catch (JsonSyntaxException e) {
            throw new LLMException("Erro ao processar o retorno JSON do LLM: " + e.getMessage(), e);
        }
    }
}