package llm;

import com.google.gson.*;
import okhttp3.*;

import java.io.IOException;
import java.time.Duration;

/**
 * Fully corrected Ollama client for local models.
 * Works with: http://localhost:11434/api/generate
 */
public class OllamaClient implements LLMClient {

    private final String url;
    private final String model;
    private final OkHttpClient client;
    private final Gson gson = new Gson();

    /**
     * @param url Ollama endpoint → http://localhost:11434/api/generate
     * @param model EXACT model name from "ollama list", e.g., "phi3:latest"
     */
    public OllamaClient(String url, String model) {
        this.url = url;
        this.model = model;

        this.client = new OkHttpClient.Builder()
                .connectTimeout(Duration.ofSeconds(30))
                .readTimeout(Duration.ofSeconds(180))     // 🔥 important
                .callTimeout(Duration.ofSeconds(180))
                .build();
    }

    @Override
    public String ask(String prompt) throws Exception {
        JsonObject req = new JsonObject();
        req.addProperty("model", model);
        req.addProperty("prompt", prompt);

        // 🔥 REQUIRED for stable response
        req.addProperty("stream", false);

        RequestBody body = RequestBody.create(
                req.toString(),
                MediaType.get("application/json")
        );

        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .build();

        System.out.println("\n➡ Sending prompt to Ollama model: " + model);

        try (Response response = client.newCall(request).execute()) {

            if (!response.isSuccessful()) {
                String err = response.body() != null ? response.body().string() : "<no body>";
                throw new IOException("❌ Ollama request failed: " + response.code() + " - " + err);
            }

            String respText = response.body() != null
                    ? response.body().string()
                    : "";

            // -------- RESPONSE PARSING ----------
            // Ollama ALWAYS returns JSON like:
            // { "model": ..., "created_at": ..., "response": "text-here", ... }
            try {
                JsonElement je = JsonParser.parseString(respText);

                if (je.isJsonObject()) {
                    JsonObject jo = je.getAsJsonObject();

                    if (jo.has("response")) {
                        return jo.get("response").getAsString();
                    }
                    // Rare, fallback cases
                    if (jo.has("message")) return jo.get("message").getAsString();
                    if (jo.has("text")) return jo.get("text").getAsString();
                }

            } catch (Exception e) {
                System.out.println("⚠ JSON parse fallback: " + e.getMessage());
            }

            // fallback: return raw JSON
            return respText;
        }
    }
}
