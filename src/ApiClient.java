import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;

// Simple API implementation that returns formatted Json responses
// To better use the API and better expand it in the future I downloaded the Collection made with Postman
// and I use it to search for the correct request and fill the parameters in using the Jackson Databind library
// for easier Json reading
public class ApiClient implements MusicRequestables {

    private final JsonNode collection;
    private final HttpClient client;
    private final Map<String, String> variables = new HashMap<>();
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    // Exception handled in Main
    public ApiClient() throws Exception {
        // Load the Json reader and store the collection, create the client
        ObjectMapper mapper = new ObjectMapper();
        collection = mapper.readTree(new File("data/SpotifyAPI.postman_collection.json"));
        client = HttpClient.newHttpClient();

        // Load default variables (like baseURL)
        if (collection.has("variable")) {
            for (JsonNode var : collection.get("variable")) {
                variables.put(var.get("key").asText(), var.get("value").asText());
            }
        }
    }

    private String sendRequest(String requestName, Map<String, String> dynamicVars) {
        // Find matching item by name (like GetHealth or PostArtist)
        JsonNode requestItem = null;
        for (JsonNode item : collection.get("item")) {
            if (item.get("name").asText().equalsIgnoreCase(requestName)) {
                requestItem = item;
                break;
            }
        }
        if (requestItem == null)
            throw new RuntimeException("Request not found: " + requestName);

        /*
            Single request formatted like this

            "name": "DeleteArtist",
            "request": {
                "method": "DELETE",
                "header": [],
                "body": {
                    "mode": "raw",
                    "raw": ""
                },
                "url": {
                    "raw": "{{baseURL}}/api/artisti/{{id}}",
                    "host": [
                        "{{baseURL}}"
                    ],
                    "path": [
                        "api",
                        "artisti",
                        "{{id}}"
                    ]
                }
         */

        JsonNode req = requestItem.get("request");
        String method = req.get("method").asText();
        String url = req.get("url").get("raw").asText();
        String body = req.path("body").path("raw").asText(""); // Path è null-safe

        // Combine static and dynamic variables (baseUrl and id for example)
        Map<String, String> allVars = new HashMap<>(variables);
        if (dynamicVars != null) allVars.putAll(dynamicVars);

        // Match and replace {{variables}} in URL and body
        for (Map.Entry<String, String> e : allVars.entrySet()) {
            String token = "{{" + e.getKey() + "}}";
            url = url.replace(token, e.getValue());
            body = body.replace(token, e.getValue());
        }

        // Build HTTP request
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url));

        switch (method) {
            case "GET" -> builder.GET();
            case "POST" -> builder.POST(HttpRequest.BodyPublishers.ofString(body));  // BodyHandlers was for responses, this one is for requests
            case "PUT" -> builder.PUT(HttpRequest.BodyPublishers.ofString(body));
            case "DELETE" -> builder.DELETE();
            default -> throw new IllegalArgumentException("Unsupported method: " + method);
        }

        HttpRequest request = builder.build();

        // Response handling (copied from Chi_Vuol_Essere_Maturato)
        HttpResponse<String> response = null;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        }
        catch(IOException | InterruptedException e){
            throw new RuntimeException("Request failed with error message: " + e.getMessage(), e);
        }
        if(response == null){
            throw new RuntimeException("No response from API.");
        }

        return beautify(response.body());
    }

    @Override
    public String getHealth() {
        return sendRequest("getHealth", null);
    }

    @Override
    public String getArtists() {
        return sendRequest("getArtists", null);
    }

    @Override
    public String getArtist(int id) {
        return sendRequest("getArtist", Map.of("id", String.valueOf(id)));
    }

    @Override
    public String getSongs() {
        return sendRequest("getSongs", null);
    }

    @Override
    public String getSong(int id) {
        return sendRequest("getSong", Map.of("id", String.valueOf(id)));
    }

    @Override
    public String getSongsFromArtist(int id) {
        return sendRequest("getSongsFromArtist", Map.of("id", String.valueOf(id)));
    }

    @Override
    public String postArtist(MusicArtist artist) {
        Map<String, String> vars = Map.of(
                "nomeArtista", "\"" + artist.getNome() + "\"",
                "nomePaese", "\"" + artist.getPaese() + "\"",
                "nomeGenere", "\"" + artist.getGenere() + "\""
        );
        return sendRequest("postArtist", vars);
    }

    @Override
    public String putArtist(MusicArtist newArtist, int id) {
        Map<String, String> vars = Map.of(
                "id", String.valueOf(id),
                "nomeArtista", "\"" + newArtist.getNome() + "\"",
                "nomePaese", "\"" + newArtist.getPaese() + "\"",
                "nomeGenere", "\"" + newArtist.getGenere() + "\""
        );
        return sendRequest("putArtist", vars);
    }

    @Override
    public String deleteArtist(int id) {
        return sendRequest("deleteArtist", Map.of("id", String.valueOf(id)));
    }

    public String beautify(String rawJson) {
        JsonElement jsonElement = JsonParser.parseString(rawJson);
        return gson.toJson(jsonElement);
    }
}