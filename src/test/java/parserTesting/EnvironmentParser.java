package parserTesting;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.File;
import java.io.IOException;

public class EnvironmentParser {
    static DataHandler dataHandler = new DataHandler("src/test/java/parserTesting/save.txt");

    public static void main(String[] args) {
        run();
    }
    public static void run() {
        try {
            // Load JSON file
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(new File("C:\\Users\\manas.gupta\\OneDrive - Gemini Solutions\\Documents\\POC\\PostmanToRestAssuredConvertor\\PostmanToRestAssuredConvertor\\src\\test\\resources\\postman_environments\\Test Environment.json"));

            // Extract environment values
            JsonNode environmentNode = rootNode.get("values");
            if (environmentNode != null && environmentNode.isArray() && environmentNode.size() >= 3) {
                String baseURL = environmentNode.get(0).path("value").asText();
                String path = environmentNode.get(2).path("value").asText();

                // Extract protocol and domain from baseURL
                String[] parts = baseURL.split("://");
                if (parts.length == 2) {
                    String protocol = parts[0];
                    String domain = parts[1];

                    System.out.println("Protocol: " + protocol);
                    System.out.println("Domain: " + domain);
                    System.out.println("Path: " + path);

                    // Create environment JSON object
                    JsonNode environmentObject = mapper.createObjectNode();
                    ((ObjectNode) environmentObject).put("Protocol", protocol);
                    ((ObjectNode) environmentObject).put("Domain", domain);
                    ((ObjectNode) environmentObject).put("Path", path);

                    // Store environment JSON object in file
                    dataHandler.addToFile("Environment", environmentObject.toString());
                } else {
                    System.err.println("Invalid baseURL format: " + baseURL);
                }
            } else {
                System.err.println("Invalid JSON structure or missing values array for environment.");
            }

            // Extract other data and store it in a separate JSON object
            // Add your code here to extract and store other data
        } catch (IOException e) {
            System.err.println("Error reading JSON file: " + e.getMessage());
            e.printStackTrace();
        }
    }
}