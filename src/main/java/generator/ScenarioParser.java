package generator;

import com.google.gson.*;
import com.google.gson.stream.JsonReader;
import model.GeneratedArtifacts;
import model.PageObject;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

public class ScenarioParser {

    private static final Gson gson = new Gson();

    /**
     * Parse multiple generated artifacts from raw LLM output.
     * Handles malformed JSON gracefully using lenient parsing and cleanup.
     */
    public static List<GeneratedArtifacts> parseMultiple(String raw) {
        if (raw == null) throw new IllegalArgumentException("raw model output is null");

        String jsonCandidate = raw.trim();

        // Extract first {...} block if extra text exists
        if (!jsonCandidate.startsWith("{") && !jsonCandidate.startsWith("[")) {
            int start = jsonCandidate.indexOf('{');
            int end = jsonCandidate.lastIndexOf('}');
            if (start >= 0 && end > start) {
                jsonCandidate = jsonCandidate.substring(start, end + 1);
            }
        }

        List<GeneratedArtifacts> results = new ArrayList<>();
        JsonElement je;

        try {
            // Lenient parsing to allow unterminated arrays or unescaped characters
            JsonReader reader = new JsonReader(new StringReader(jsonCandidate));
            reader.setLenient(true);
            je = JsonParser.parseReader(reader);
        } catch (JsonSyntaxException e) {
            System.err.println("Malformed JSON detected. Attempting basic cleanup...");
            je = safeParse(jsonCandidate);
            if (je == null) {
                System.err.println("Unable to parse LLM output. Raw response:\n" + jsonCandidate);
                return results; // Return empty list instead of crashing
            }
        }

        if (je.isJsonObject()) {
            results.add(parseSingle(je.getAsJsonObject()));
        } else if (je.isJsonArray()) {
            for (JsonElement elem : je.getAsJsonArray()) {
                if (elem.isJsonObject()) {
                    results.add(parseSingle(elem.getAsJsonObject()));
                }
            }
        } else {
            System.err.println("Unexpected JSON format. Returning empty results.");
        }

        return results;
    }

    /**
     * Parse a single GeneratedArtifacts object from JsonObject.
     */
    private static GeneratedArtifacts parseSingle(JsonObject jo) {
        GeneratedArtifacts ga = new GeneratedArtifacts();

        ga.setFeature(safeGetString(jo, "feature"));
        ga.setStepDefinitions(safeGetStepDefinitions(jo));

        List<PageObject> pos = new ArrayList<>();
        if (jo.has("pageObjects") && jo.get("pageObjects").isJsonArray()) {
            for (JsonElement pe : jo.getAsJsonArray("pageObjects")) {
                try {
                    JsonObject pobj = pe.getAsJsonObject();
                    PageObject po = new PageObject();
                    po.setName(safeGetString(pobj, "name"));
                    po.setCode(safeGetString(pobj, "code"));
                    pos.add(po);
                } catch (Exception e) {
                    System.err.println("Failed to parse a pageObject: " + e.getMessage());
                }
            }
        }
        ga.setPageObjects(pos);

        return ga;
    }

    /**
     * Safely get a string field from a JsonObject, with basic cleanup.
     */
    private static String safeGetString(JsonObject jo, String key) {
        try {
            JsonElement elem = jo.get(key);
            if (elem == null) return "";
            if (elem.isJsonPrimitive()) return elem.getAsString();
            // If array/object, convert to JSON string
            return elem.toString().replace("\\n", "\n").replace("\\\"", "\"");
        } catch (Exception e) {
            System.err.println("Failed to parse field '" + key + "': " + e.getMessage());
            return "";
        }
    }

    /**
     * Safely parse stepDefinitions array or string.
     */
    private static String safeGetStepDefinitions(JsonObject jo) {
        try {
            JsonElement elem = jo.get("stepDefinitions");
            if (elem == null) return "";

            // If it's an array, join elements safely
            if (elem.isJsonArray()) {
                StringBuilder sb = new StringBuilder();
                for (JsonElement step : elem.getAsJsonArray()) {
                    try {
                        sb.append(step.getAsString()).append("\n");
                    } catch (Exception ex) {
                        System.err.println("Malformed step definition: " + step.toString());
                    }
                }
                return sb.toString().trim();
            }

            // If it's a string
            return elem.getAsString();
        } catch (Exception e) {
            System.err.println("Failed to parse stepDefinitions: " + e.getMessage());
            return "";
        }
    }

    /**
     * Basic fallback parsing for badly broken JSON.
     */
    private static JsonElement safeParse(String raw) {
        try {
            int start = raw.indexOf('{');
            int end = raw.lastIndexOf('}');
            if (start >= 0 && end > start) {
                JsonReader reader = new JsonReader(new StringReader(raw.substring(start, end + 1)));
                reader.setLenient(true);
                return JsonParser.parseReader(reader);
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
