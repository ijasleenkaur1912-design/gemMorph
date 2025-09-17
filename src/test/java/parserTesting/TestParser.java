package parserTesting;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * TestParser class processes Postman collection and environment files.
 * It reads the JSON files, extracts request information, and writes
 * the processed data to a new JSON file.
 */
public class TestParser {

    /**
     * The main method which starts the execution of the program.
     *
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        runToParseEnvAndCollection("Sample API automation.json","Test Environment.json");
    }

    /**
     * Reads the Postman collection and environment files,
     * processes the requests, and writes the output to a new JSON file.
     */
    public static void runToParseEnvAndCollection(String file,String envFile) {
        String collectionFilePath = "src/test/resources/postman/"+file;
        String environmentFilePath = "src/test/resources/postman_environments/"+envFile;

        // Alternative file paths for testing
        // String collectionFilePath = "src/test/resources/postman/demo.json";
        // String environmentFilePath = "src/test/resources/postman_environments/Test Environment.json";

        JsonObject postmanCollection = readJsonFromFile(collectionFilePath);

        if (postmanCollection != null) {
            JsonArray requestDataArray = new JsonArray();
            JsonObject environment = readJsonFromFile(environmentFilePath);

            processRequests(postmanCollection.getAsJsonArray("item"), environment, requestDataArray);

            writeJsonToFile(requestDataArray, "src/test/java/parserTesting/TempOutput.json");
        }
    }

    /**
     * Reads a JSON file and returns it as a JsonObject.
     *
     * @param filePath The path to the JSON file.
     * @return The parsed JsonObject or null if an error occurs.
     */
    private static JsonObject readJsonFromFile(String filePath) {
        try (FileReader reader = new FileReader(filePath)) {
            return new Gson().fromJson(reader, JsonObject.class);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Writes a JsonArray to a specified file.
     *
     * @param data The JsonArray to write.
     * @param filePath The path to the file.
     */
    private static void writeJsonToFile(JsonArray data, String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            new Gson().toJson(data, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Processes requests in a Postman collection, extracts necessary information,
     * and adds it to the requestDataArray.
     *
     * @param items The JsonArray of requests.
     * @param environment The environment variables.
     * @param requestDataArray The array to which processed request data is added.
     */
    private static void processRequests(JsonArray items, JsonObject environment, JsonArray requestDataArray) {
        for (JsonElement itemElement : items) {
            JsonObject item = itemElement.getAsJsonObject();
            if (item.has("request")) {
                JsonObject requestObject = item.getAsJsonObject("request");
                JsonObject requestData = new JsonObject();

                // Extract name of the request
                String requestName = item.get("name").getAsString();
                requestData.addProperty("name", requestName);

                // Extract request method
                String requestMethod = requestObject.get("method").getAsString();
                requestData.addProperty("method", requestMethod);

                // Process URL
                JsonObject urlObject = requestObject.getAsJsonObject("url");
                if (urlObject != null && urlObject.has("raw")) {
                    String rawUrl = urlObject.get("raw").getAsString();
                    JsonObject processedUrl = processUrl(rawUrl, environment);
                    if (processedUrl != null) {
                        requestData.addProperty("protocol", processedUrl.get("protocol").getAsString());
                        requestData.addProperty("domain", processedUrl.get("domain").getAsString());
                        requestData.addProperty("path", processedUrl.get("path").getAsString());
                    } else {
                        System.err.println("Error processing URL: " + rawUrl);
                    }
                } else {
                    System.err.println("URL not found for request: " + requestName);
                }

                // Extract and add body if present
                JsonObject requestBody = requestObject.getAsJsonObject("body");
                if (requestBody != null && requestBody.has("raw")) {
                    String rawBody = requestBody.get("raw").getAsString();
                    requestData.addProperty("body", rawBody);
                }

                requestDataArray.add(requestData);
            }
            if (item.has("item")) {
                JsonArray nestedItems = item.getAsJsonArray("item");
                processRequests(nestedItems, environment, requestDataArray);
            }
        }
    }

    /**
     * Processes a URL by replacing environment variables and extracting protocol, domain, and path.
     *
     * @param url The URL to process.
     * @param environment The environment variables.
     * @return A JsonObject containing the protocol, domain, and path of the URL.
     */
    private static JsonObject processUrl(String url, JsonObject environment) {
        try {
            for (JsonElement valueElement : environment.getAsJsonArray("values")) {
                JsonObject valueObject = valueElement.getAsJsonObject();
                String key = valueObject.get("key").getAsString();
                String value = valueObject.get("value").getAsString();
                url = url.replace("{{" + key + "}}", value);
            }

            String[] urlParts = url.split("://");
            if (urlParts.length == 2) {
                String[] domainAndPath = urlParts[1].split("/", 2);
                String protocol = urlParts[0];
                String domain = domainAndPath[0];
                String path = "/" + domainAndPath[1];

                JsonObject urlObject = new JsonObject();
                urlObject.addProperty("protocol", protocol);
                urlObject.addProperty("domain", domain);
                urlObject.addProperty("path", path);

                return urlObject;
            } else {
                System.err.println("Invalid URL format: " + url);
            }
        } catch (Exception e) {
            System.err.println("Error processing URL: " + e.getMessage());
        }

        return null;
    }
}