package com.gemini.postman.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.yaml.snakeyaml.Yaml;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Iterator;
import java.util.Map;

import static com.gemini.postman.utils.CommonFunctions.writeToSerenityConf;

public class SwaggerToRestAssured {

    public static String directory = "src/test/resources/";

    public static void readSwaggerYaml(String fileName) {
        JsonNode jsonSpec = parseYamlToJson(directory + "swaggerYaml/" + fileName);

        if (jsonSpec != null) {
            parseSwaggerSpec(jsonSpec);
        } else {
            System.out.println("Failed to parse Swagger YAML specification from the file.");
        }
    }

    private static JsonNode parseYamlToJson(String filePath) {
        try {
            Yaml yaml = new Yaml();
            String yamlString = Files.readString(Paths.get(filePath));
            ObjectMapper objectMapper = new ObjectMapper();
            Object yamlObject = yaml.load(yamlString);
            String jsonString = objectMapper.writeValueAsString(yamlObject);
            return objectMapper.readTree(jsonString);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    private static void parseSwaggerSpec(JsonNode jsonSpec) {
        GenerateFeatureFile.addText("Feature: Automation for " + jsonSpec.path("info").path("title").asText() + " Postman Suite\n");
        JsonNode serversNode = jsonSpec.path("servers");
        String serverUrl = serversNode.get(0).get("url").asText();
        String environment = serverUrl.split("//")[1].split(":")[0];
        writeToSerenityConf(environment, "url", serverUrl);
        JsonNode pathsNode = jsonSpec.path("paths");
        Iterator<String> pathNames = pathsNode.fieldNames();
        while (pathNames.hasNext()) {
            String path = pathNames.next();
            JsonNode pathNode = pathsNode.path(path);
            processPathNode(environment,path,pathNode);
        }
        GenerateFeatureFile.print(jsonSpec.path("info").path("title").asText());
    }

    private static void processPathNode(String env, String path, JsonNode pathNode) {
        Iterator<String> methodNames = pathNode.fieldNames();
        while (methodNames.hasNext()) {
            String methodName = methodNames.next();
            JsonNode methodNode = pathNode.path(methodName);
            String scenarioPrefix = methodNode.path("summary").asText();
            String methodSummaryPath = methodNode.path("summary").asText().replace(" ", "_") + "_path";
            writeToSerenityConf(env, methodSummaryPath + "_base_path", path);
            processRequestBody(methodNode);
            processResponses(scenarioPrefix, methodSummaryPath,methodNode, methodName);
        }
    }

    private static void processSchemaProperties(JsonNode schemaNode, ObjectNode bodyNode) {
        JsonNode propertiesNode = schemaNode.path("properties");
        Iterator<Map.Entry<String, JsonNode>> propertiesIterator = propertiesNode.fields();

        while (propertiesIterator.hasNext()) {
            Map.Entry<String, JsonNode> propertyEntry = propertiesIterator.next();
            String propertyName = propertyEntry.getKey();
            JsonNode propertyNode = propertyEntry.getValue();
            processPropertyType(propertyNode, propertyName, bodyNode);
        }
    }

    private static void processPropertyType(JsonNode propertyNode, String propertyName, ObjectNode bodyNode) {
        if (propertyNode.has("type")) {
            String propertyType = propertyNode.get("type").asText();
            if ("integer".equalsIgnoreCase(propertyType)) {
                bodyNode.put(propertyName, 0);
            } else if ("string".equalsIgnoreCase(propertyType)) {
                if (propertyNode.has("example")) {
                    bodyNode.put(propertyName, propertyNode.get("example").asText());
                } else {
                    bodyNode.put(propertyName, "string");
                }
            } else if ("array".equalsIgnoreCase(propertyType)) {
                // Example array with a single element
                bodyNode.putArray(propertyName).add("string");
            } else if ("object".equalsIgnoreCase(propertyType)) {
                ObjectNode nestedNode = bodyNode.putObject(propertyName);
                processSchemaProperties(propertyNode, nestedNode);
            }
        }
    }
    private static void processRequestBody(JsonNode methodNode) {
        JsonNode requestBodyNode = methodNode.path("requestBody");
        JsonNode responseBodyNode = methodNode.path("responses");
        if (!requestBodyNode.isMissingNode()) {
            JsonNode contentNode = requestBodyNode.path("content");
            Iterator<String> contentTypes = contentNode.fieldNames();
            while (contentTypes.hasNext()) {
                String contentType = contentTypes.next();
                GenerateFeatureFile.addText("\t  And user sets headers as:\n");
                if (contentType.equalsIgnoreCase("application/json")) {
                    GenerateFeatureFile.addText("\t  | Content-Type |" + contentType + "|\n");
                }
                JsonNode contentTypeNode = contentNode.path(contentType);
                JsonNode schemaRef = contentTypeNode.path("schema").path("oneOf");
                for(int i=0;i<schemaRef.size();i++)
                {
                    System.out.println(schemaRef.get(i).get("$ref"));
                    processSchema(schemaRef.get(i).get("$ref").asText());
                }
            }
        }
        if(!requestBodyNode.isMissingNode()){
            System.out.println("No request body----"+methodNode);
            JsonNode responseNode = methodNode.path("responses");
            Iterator<String> contentTypes = responseNode.fieldNames();
            while (contentTypes.hasNext()) {
                String contentType = contentTypes.next();
                JsonNode contentTypeNode = responseNode.path(contentType);
                JsonNode contentNode = contentTypeNode.path("content");
                Iterator<String> respContentTypes = contentNode.fieldNames();
                while (respContentTypes.hasNext()) {
                    String respContentType = respContentTypes.next();
                    GenerateFeatureFile.addText("\t  And user verifies response headers as:\n");
                    if (contentType.equalsIgnoreCase("application/json")) {
                        GenerateFeatureFile.addText("\t  | Content-Type |" + respContentType + "|\n");
                    }
                    JsonNode respContentTypeNode = contentNode.path(respContentType);
                    if(respContentTypeNode.asText().contains("schema")){
                        JsonNode schemaRef = respContentTypeNode.get("schema");
                        System.out.println(schemaRef.get("$ref"));
                        processSchema(true, schemaRef.get("$ref").asText());
                    }
                }
            }
        }
    }

    private static void processSchema(String schemaRef) {
        String[] parts = schemaRef.split("/");
        String schemaName = parts[parts.length - 1];
        JsonNode jsonSpec = parseYamlToJson(directory + "swaggerYaml/openAPI.yaml");
        JsonNode componentsNode = jsonSpec.path("components");
        JsonNode schemaNodes = componentsNode.path("schemas");
        Iterator<Map.Entry<String, JsonNode>> schemaIterator = schemaNodes.fields();
        while (schemaIterator.hasNext()) {
            Map.Entry<String, JsonNode> schemaEntry = schemaIterator.next();
            String name = schemaEntry.getKey();
            if (name.equalsIgnoreCase(schemaName)) {
                JsonNode schemaNode = schemaEntry.getValue();
                processSchemaProperties(schemaNode, schemaName);
            }
        }
    }

    private static void processSchema(Boolean fromResp,String schemaRef) {
        String[] parts = schemaRef.split("/");
        String schemaName = parts[parts.length - 1];
        JsonNode jsonSpec = parseYamlToJson(directory + "swaggerYaml/openAPI.yaml");
        JsonNode componentsNode = jsonSpec.path("components");
        JsonNode schemaNodes = componentsNode.path("schemas");
        Iterator<Map.Entry<String, JsonNode>> schemaIterator = schemaNodes.fields();
        while (schemaIterator.hasNext()) {
            Map.Entry<String, JsonNode> schemaEntry = schemaIterator.next();
            String name = schemaEntry.getKey();
            if (name.equalsIgnoreCase(schemaName)) {
                JsonNode schemaNode = schemaEntry.getValue();
                processSchemaProperties(true,schemaNode, schemaName);
            }
        }
    }

    private static void processSchemaProperties(JsonNode schemaNode, String schemaName) {
        JsonNode propertiesNode = schemaNode.path("properties");
        ObjectNode bodyNode = new ObjectMapper().createObjectNode();
        processPropertiesRecursive(propertiesNode, bodyNode);
        writeToJsonFile(schemaName, bodyNode);
    }

    private static void processSchemaProperties(Boolean fromResp, JsonNode schemaNode, String schemaName) {
        JsonNode propertiesNode = schemaNode.path("properties");
        ObjectNode bodyNode = new ObjectMapper().createObjectNode();
        processPropertiesRecursive(true,propertiesNode, bodyNode);
        writeToJsonFile("payloadResp.json",schemaName, bodyNode);
    }
    private static void processPropertiesRecursive(JsonNode propertiesNode, ObjectNode bodyNode) {
        Iterator<Map.Entry<String, JsonNode>> propertiesIterator = propertiesNode.fields();
        while (propertiesIterator.hasNext()) {
            Map.Entry<String, JsonNode> propertyEntry = propertiesIterator.next();
            String propertyName = propertyEntry.getKey();
            JsonNode propertyNode = propertyEntry.getValue();
            processPropertyType(propertyNode, propertyName, bodyNode);
            if ("object".equalsIgnoreCase(propertyNode.path("type").asText())) {
                ObjectNode nestedNode = new ObjectMapper().createObjectNode();
                processPropertiesRecursive(propertyNode.path("properties"), nestedNode);
                bodyNode.set(propertyName, nestedNode);
            }
        }
    }

    private static void processPropertiesRecursive(Boolean fromResp, JsonNode propertiesNode, ObjectNode bodyNode) {
        Iterator<Map.Entry<String, JsonNode>> propertiesIterator = propertiesNode.fields();
        while (propertiesIterator.hasNext()) {
            Map.Entry<String, JsonNode> propertyEntry = propertiesIterator.next();
            String propertyName = propertyEntry.getKey();
            JsonNode propertyNode = propertyEntry.getValue();
            processPropertyType(propertyNode, propertyName, bodyNode);
            if ("object".equalsIgnoreCase(propertyNode.path("type").asText())) {
                ObjectNode nestedNode = new ObjectMapper().createObjectNode();
                processPropertiesRecursive(propertyNode.path("properties"), nestedNode);
                bodyNode.set(propertyName, nestedNode);
            }
        }
    }

    private static void writeToJsonFile(String schemaName, ObjectNode bodyNode) {
        try {
            JsonObject existingJson;
            try (FileReader fileReader = new FileReader(directory + "payload/payload.json")) {
                existingJson = new JsonParser().parse(fileReader).getAsJsonObject();
            } catch (IOException e) {
                existingJson = new JsonObject();
            }
            existingJson.add(schemaName, new JsonParser().parse(bodyNode.toPrettyString()));
            try (FileWriter writer = new FileWriter(directory + "payload/payload.json")) {
                writer.write(existingJson.toString());
            } catch (IOException e) {
                e.printStackTrace();
            }
            GenerateFeatureFile.addText("\t  And user sets request body for \"" + schemaName + "\"\n");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void writeToJsonFile(String fileName,String schemaName, ObjectNode bodyNode) {
        try {
            JsonObject existingJson;
            try (FileReader fileReader = new FileReader(directory + "payload/"+fileName)) {
                existingJson = new JsonParser().parse(fileReader).getAsJsonObject();
            } catch (IOException e) {
                existingJson = new JsonObject();
            }
            existingJson.add(schemaName, new JsonParser().parse(bodyNode.toPrettyString()));
            try (FileWriter writer = new FileWriter(directory + "payload/"+fileName)) {
                writer.write(existingJson.toString());
            } catch (IOException e) {
                e.printStackTrace();
            }
            GenerateFeatureFile.addText("\t  And user sets request body for \"" + schemaName + "\"\n");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void processResponses(String scenarioPrefix, String methodSummaryPath,JsonNode methodNode, String methodName) {
        JsonNode responsesNode = methodNode.path("responses");
        Iterator<String> responseCodes = responsesNode.fieldNames();
        while (responseCodes.hasNext()) {
            String responseCode = responseCodes.next();
            JsonNode responseNode = responsesNode.path(responseCode);
            GenerateFeatureFile.addText("\n\tScenario: " + scenarioPrefix + " - " + responseCode + "\n");
            GenerateFeatureFile.addText("\t  Given user sets \"url\" as base uri\n");
            GenerateFeatureFile.addText("\t  And user sets \"" + methodSummaryPath + "_base_path\" as base path\n");
            GenerateFeatureFile.addText("\t  When user hits \"" + methodName + "\" request\n");
            GenerateFeatureFile.addText("\t  Then user verifies " + responseCode + " is the response code\n");
            GenerateFeatureFile.addText("\t  And user verifies \"" + responseNode.path("description").asText() + "\" is the response message\n");
        }
    }

}
