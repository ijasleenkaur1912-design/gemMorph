package com.gemini.postman.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.gemini.postman.runner.Run;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.apache.commons.io.IOUtils;
import org.json.JSONObject;
import org.yaml.snakeyaml.Yaml;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

import static com.gemini.postman.utils.CommonFunctions.writeToSerenityConf;

public class SwaggerConverter extends GenericFunctions{

    public static String directory = "src/test/resources/";
    public static Map<String,Object> payloads= new HashMap<>();
    public static boolean hasToken = false;
    public static String nameOfFile ="";
    public static boolean hasSecToken = false;

    public static InputStream inputStream = Run.class.getClassLoader().getResourceAsStream("config.properties");

    public static void readSwaggerYaml(String fileName) {
        nameOfFile = fileName;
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
        JsonNode serversNode = null;
        if(jsonSpec.has("servers")) {
            serversNode = jsonSpec.path("servers");
        }
        else if(jsonSpec.has("host"))
        {
            serversNode = jsonSpec.path("host");
        }
        storeBaseURI(serversNode);
        if(jsonSpec.has("tags"))
        {
            for(int i=0;i<jsonSpec.get("tags").size();i++)
            {
                GenerateFeatureFile.featureFileContent=new StringBuilder();
                parserForResource(jsonSpec, jsonSpec.get("tags").get(i).get("name").asText());
            }
        }
    }

    private static void storeBaseURI(JsonNode serversNode)
    {
        String serverUrl = "";
        if(serversNode.has("url"))
        {
            serverUrl = serversNode.get(0).get("url").asText();
        }
        else if(serversNode.isTextual())
        {
            serverUrl = serversNode.asText();
            if(!serverUrl.contains("https"))
            {
                serverUrl = "https://" + serverUrl;
            }
        }
        writeToSerenityConf(System.getProperty("environment"), "base_uri", serverUrl);
    }

    private static void parserForResource(JsonNode jsonSpec, String tagName) {
        JsonNode pathsNode = jsonSpec.path("paths");
        Iterator<String> pathNames = pathsNode.fieldNames();
        while (pathNames.hasNext()) {
            String path = pathNames.next();
            JsonNode pathNode = pathsNode.path(path);
            Iterator<String> methodNames = pathNode.fieldNames();
                while (methodNames.hasNext()) {
                        String methodName = methodNames.next();
                        JsonNode methodNode = pathNode.path(methodName);
                    if(tagName.equalsIgnoreCase(methodNode.get("tags").get(0).asText())) {
                        if (methodNode.has("parameters")) {
                            JsonNode tokenParam = methodNode.get("parameters");
                            for (int i = 0; i < tokenParam.size(); i++) {
                                if (tokenParam.get(i).get("name").asText().equalsIgnoreCase("token")) {
                                    hasToken = true;
                                    break;
                                }
                                else if(jsonSpec.has("securityDefinitions"))
                                {
                                    hasSecToken = true;
                                    break;
                                }
                            }
                        }

                        writeToSerenityConf(System.getProperty("environment"), methodNode.get("operationId").asText() + "_base_path", path);
                        createFeatureFile(jsonSpec, methodNode, methodName, GenerateFeatureFile.featureFileContent);
                    }
            }
        }
    }

    private static void createFeatureFile(JsonNode jsonSpec,JsonNode methodNode,String methodName,StringBuilder featureFile)
    {
        if(featureFile.toString().contains(methodNode.get("tags").get(0).asText()))
        {
            parserForResponse(jsonSpec, methodNode, methodName);
   //         GenerateFeatureFile.print(methodNode.path("tags").get(0).asText());
        }
        else {
            if (hasToken) {
                GenerateFeatureFile.addText("@" + methodNode.path("tags").get(0).asText().replace(" ", "") + "\n");
                GenerateFeatureFile.addText("Feature: Automation for " + methodNode.path("tags").get(0).asText() + "\n");
                GenerateFeatureFile.addText("\n    Background: User Authentication\n");
                GenerateFeatureFile.addText("      Given the user is authenticated\n");
            }
            else if(hasSecToken)
            {
                Properties properties = new Properties();
                try {
                    properties.load(inputStream);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                GenerateFeatureFile.addText("@" + methodNode.get("tags").get(0).asText().replace(" ", "") + "\n");
                GenerateFeatureFile.addText("Feature: Automation for " + methodNode.get("tags").get(0).asText() + "\n");
                GenerateFeatureFile.addText("\n    Background: User Authentication\n");
                GenerateFeatureFile.addText("\t    Given user sets \"" + properties.getProperty("authUrl") + "\" as base url\n");
                GenerateFeatureFile.addText("\t    And user sets request body for " + "\"auth\"" + "\n");
                GenerateFeatureFile.addText("\t    When user hits \"" + properties.getProperty("authMethod") + "\" request\n");
                GenerateFeatureFile.addText("\t    Then user saves the value of \"" + properties.getProperty("tokenPath")+"\" as \"Authorization\" variable\n");
            }
            else {
                GenerateFeatureFile.addText("@" + methodNode.path("tags").get(0).asText().replace(" ", "") + "\n");
                GenerateFeatureFile.addText("Feature: Automation for " + methodNode.path("tags").get(0).asText() + "\n");
            }
            parserForResponse(jsonSpec, methodNode, methodName);
    //        GenerateFeatureFile.print(methodNode.path("tags").get(0).asText());
        }
        GenerateFeatureFile.print(methodNode.path("tags").get(0).asText());
    }

    private static void parserForResponse(JsonNode jsonSpec, JsonNode methodNode, String methodName) {
        JsonNode responsesNode = methodNode.path("responses");
        Iterator<Map.Entry<String, JsonNode>> responsesIterator = responsesNode.fields();
        while (responsesIterator.hasNext()) {
            Map.Entry<String, JsonNode> responseEntry = responsesIterator.next();
            String responseCode = responseEntry.getKey();
            JsonNode responseDetails = responseEntry.getValue();
            if(!methodNode.has("requestBody")) {
                if (responseCode.equalsIgnoreCase("400")) {
                    GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response " + responseCode + "\n");
                    GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
                    GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");

                    GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
                    GenerateFeatureFile.addText("\t    Then user verifies " + responseCode + " is the response code\n");
                    GenerateFeatureFile.addText("\t    And user verifies \"" + responseDetails.path("description").asText() + "\" is the response message\n");
                }
                else if (responseCode.equalsIgnoreCase("415")) {
                    GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response " + responseCode + "\n");
                    GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
                    GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");
                    GenerateFeatureFile.addText("\t    And user sets headers as:\n");
                    GenerateFeatureFile.addText("\t      | Content-Type | video/x-msvideo |\n");
                    GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
                    GenerateFeatureFile.addText("\t    Then user verifies " + responseCode + " is the response code\n");
                    GenerateFeatureFile.addText("\t    And user verifies \"" + responseDetails.path("description").asText() + "\" is the response message\n");
                }
            }
            if(methodNode.has("parameters"))
            {
                if(methodNode.get("parameters").get(0).get("in").asText().equalsIgnoreCase("body"))
                {
                    parserForBody(jsonSpec, methodNode);
                    if(responseCode.equalsIgnoreCase("200") || responseCode.equalsIgnoreCase("201"))
                    {
                        generatePositiveRequestBodyScenarios(methodNode,payloads,methodName,responseCode);
                    }
                    else if(responseEntry.getValue().has("description")) {
                        String[] parts = methodNode.get("parameters").get(0).get("schema").get("$ref").asText().split("/");
                        String schemaName = parts[parts.length - 1];
                        if (responseEntry.getValue().get("description").asText().equalsIgnoreCase("Unauthorized")) {
                            GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response " + responseCode + "\n");
                            GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
                            GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");
                            GenerateFeatureFile.addText("\t    And user sets headers as:\n");
                            GenerateFeatureFile.addText("\t      | Authorization | abcd |\n");
                            parserForParameters(methodNode.get("parameters"));
                            GenerateFeatureFile.addText("\t    And user sets request body for " + "\"" + schemaName + "\"" + "\n");
                            GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
                            GenerateFeatureFile.addText("\t    Then user verifies " + responseCode + " is the response code\n");
                            GenerateFeatureFile.addText("\t    And user verifies \"" + responseDetails.path("description").asText() + "\" is the response message\n");
                        } else if (responseEntry.getValue().get("description").asText().equalsIgnoreCase("Forbidden")) {
                            GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response " + responseCode + "\n");
                            GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
                            GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");
                            parserForParameters(methodNode.get("parameters"));
                            GenerateFeatureFile.addText("\t    And user sets request body for " + "\"" + schemaName + "\"" + "\n");
                            if(hasSecToken)
                            {
                                GenerateFeatureFile.addText("\t    And user sets headers as:\n");
                                GenerateFeatureFile.addText("\t      | Authorization | \"Authorization\" |\n");
                            }
                            GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
                            GenerateFeatureFile.addText("\t    Then user verifies " + responseCode + " is the response code\n");
                            GenerateFeatureFile.addText("\t    And user verifies \"" + responseDetails.path("description").asText() + "\" is the response message\n");
                        }
                        else if(responseEntry.getValue().get("description").asText().equalsIgnoreCase("Not Found")) {
                            generateNegativeRequestBodyScenarios(methodNode, payloads, methodName, responseCode);
                        }
                    }
                }
                else
                {
                    if(responseCode.equalsIgnoreCase("200") || responseCode.equalsIgnoreCase("201") || responseCode.equalsIgnoreCase("204")) {
                        GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response " + responseCode + "\n");
                        GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
                        GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");
                        parserForParameters(methodNode.get("parameters"));
                        GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
                        GenerateFeatureFile.addText("\t    Then user verifies " + responseCode + " is the response code\n");
                        GenerateFeatureFile.addText("\t    And user verifies \"" + responseDetails.path("description").asText() + "\" is the response message\n");
                    }
                    else if(responseEntry.getValue().has("description"))
                    {
                        if(responseEntry.getValue().get("description").asText().equalsIgnoreCase("Unauthorized"))
                        {
                            GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response " + responseCode + "\n");
                            GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
                            GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");
                            GenerateFeatureFile.addText("\t    And user sets headers as:\n");
                            GenerateFeatureFile.addText("\t      | Authorization | abcd |\n");
                            parserForParameters(methodNode.get("parameters"));
                            GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
                            GenerateFeatureFile.addText("\t    Then user verifies " + responseCode + " is the response code\n");
                            GenerateFeatureFile.addText("\t    And user verifies \"" + responseDetails.path("description").asText() + "\" is the response message\n");
                        }
                        else if(responseEntry.getValue().get("description").asText().equalsIgnoreCase("Forbidden"))
                        {
                            GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response " + responseCode + "\n");
                            GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
                            GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");
                            parserForParameters(methodNode.get("parameters"));
                            GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
                            GenerateFeatureFile.addText("\t    Then user verifies " + responseCode + " is the response code\n");
                            GenerateFeatureFile.addText("\t    And user verifies \"" + responseDetails.path("description").asText() + "\" is the response message\n");
                        }
                        else if(responseEntry.getValue().get("description").asText().equalsIgnoreCase("Not Found"))
                        {
                            generateNegativeScenarios(methodNode,methodName);
                        }
                    }
                }
            }
                else {
                    if(methodNode.has("requestBody")) {
                        parserForRequest(jsonSpec, methodNode);
                        generateScenarios(methodNode, payloads, methodName);
                    }
                    else {
                        if (responseCode.equalsIgnoreCase("200") || responseCode.equalsIgnoreCase("201")) {
                            GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response " + responseCode + "\n");
                            GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
                            GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");
                            GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
                            GenerateFeatureFile.addText("\t    Then user verifies " + responseCode + " is the response code\n");
                            GenerateFeatureFile.addText("\t    And user verifies \"" + responseDetails.path("description").asText() + "\" is the response message\n");
                        } else if (responseEntry.getValue().has("description")) {
                            if (responseEntry.getValue().get("description").asText().equalsIgnoreCase("Unauthorized")) {
                                GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response " + responseCode + "\n");
                                GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
                                GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");
                                GenerateFeatureFile.addText("\t    And user sets headers as:\n");
                                GenerateFeatureFile.addText("\t      | Authorization | abcd |\n");
                                GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
                                GenerateFeatureFile.addText("\t    Then user verifies " + responseCode + " is the response code\n");
                                GenerateFeatureFile.addText("\t    And user verifies \"" + responseDetails.path("description").asText() + "\" is the response message\n");
                            } else if (responseEntry.getValue().get("description").asText().equalsIgnoreCase("Forbidden")) {
                                GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response " + responseCode + "\n");
                                GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
                                GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");
                                GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
                                GenerateFeatureFile.addText("\t    Then user verifies " + responseCode + " is the response code\n");
                                GenerateFeatureFile.addText("\t    And user verifies \"" + responseDetails.path("description").asText() + "\" is the response message\n");
                            } else if (responseEntry.getValue().get("description").asText().equalsIgnoreCase("Not Found")) {
                                GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response " + responseCode + "\n");
                                GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
                                GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");
                                GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
                                GenerateFeatureFile.addText("\t    Then user verifies " + responseCode + " is the response code\n");
                                GenerateFeatureFile.addText("\t    And user verifies \"" + responseDetails.path("description").asText() + "\" is the response message\n");
                            }
                        }
                    }
            }
        }
    }

    private static void generatePositiveRequestBodyScenarios(JsonNode methodNode, Map<String, Object> payloads,String methodName,String responseCode) {
        Properties properties = new Properties();
        InputStream inputStream = Run.class.getClassLoader().getResourceAsStream("config.properties");
        try {
            properties.load(inputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


        JsonNode requestBodyNode = methodNode.path("parameters");
        if (!requestBodyNode.isMissingNode()) {
            if (requestBodyNode.isArray()) {
                for (int i = 0; i < requestBodyNode.size(); i++) {
                    if (requestBodyNode.get(i).has("schema")) {
                        JsonNode schemaRef = requestBodyNode.get(i).get("schema");
                        if (schemaRef.size() > 0) {
                            String[] parts = schemaRef.get("$ref").asText().split("/");
                            String schemaName = parts[parts.length - 1];
                            for (Map.Entry<String, Object> entry : payloads.entrySet()) {
                                String key = entry.getKey();
                                if (key.equalsIgnoreCase(schemaName)) {
                                    generatePositive(methodNode, key, methodName,responseCode);
                                }
                            }
                        }
                    }
                }
            }
        }
        System.out.println(payloads.size());
    }


    private static void generateNegativeRequestBodyScenarios(JsonNode methodNode, Map<String, Object> payloads,String methodName,String responseCode) {
        Properties properties = new Properties();
        InputStream inputStream = Run.class.getClassLoader().getResourceAsStream("config.properties");
        try {
            properties.load(inputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        JsonNode requestBodyNode = methodNode.path("parameters");
        if (!requestBodyNode.isMissingNode()) {
            if (requestBodyNode.isArray()) {
                for (int i = 0; i < requestBodyNode.size(); i++) {
                    if (requestBodyNode.get(i).has("schema")) {
                        JsonNode schemaRef = requestBodyNode.get(i).get("schema");
                        if (schemaRef.size() > 0) {
                            String[] parts = schemaRef.get("$ref").asText().split("/");
                            String schemaName = parts[parts.length - 1];

                            for (Map.Entry<String, Object> entry : payloads.entrySet()) {
                                String key = entry.getKey();
                                if(properties.getProperty("mandatory").equalsIgnoreCase("true")) {
                                    if (key.contains(schemaName) && key.contains("key_removed_")) {
                                        generateNegative(methodNode, key, methodName,responseCode);
                                    }
                                }
                                if(properties.getProperty("boundaryValue").equalsIgnoreCase("true")) {
                                    if (key.contains(schemaName) && key.contains("positive_corner_case")) {
                                        generatePositive(methodNode, key, methodName);
                                    }
                                    if (key.contains(schemaName) && key.contains("negative_corner_case")) {
                                        generateNegative(methodNode, key, methodName,responseCode);
                                    }
                                }
                                if(properties.getProperty("type").equalsIgnoreCase("true")) {
                                    if (key.contains(schemaName) && key.contains("changed")) {
                                        generateNegative(methodNode, key, methodName,responseCode);
                                    }
                                }
                                if(properties.getProperty("format").equalsIgnoreCase("email")) {
                                    if (key.contains(schemaName) && key.contains("_as_email")) {
                                        generateNegative(methodNode, key, methodName,responseCode);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        System.out.println(payloads.size());
    }

    private static void generateRequestBodyScenarios(JsonNode methodNode, Map<String, Object> payloads,String methodName) {
        Properties properties = new Properties();
        InputStream inputStream = Run.class.getClassLoader().getResourceAsStream("config.properties");
        try {
            properties.load(inputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


        JsonNode requestBodyNode = methodNode.path("parameters");
        if (!requestBodyNode.isMissingNode()) {
            if (requestBodyNode.isArray()) {
                for (int i = 0; i < requestBodyNode.size(); i++) {
                    if (requestBodyNode.get(i).has("schema")) {
                        JsonNode schemaRef = requestBodyNode.get(i).get("schema");
                        if (schemaRef.size() > 0) {
                            String[] parts = schemaRef.get("$ref").asText().split("/");
                            String schemaName = parts[parts.length - 1];
                            for (Map.Entry<String, Object> entry : payloads.entrySet()) {
                                String key = entry.getKey();
                                if (key.equalsIgnoreCase(schemaName)) {
                                    generatePositive(methodNode, key, methodName);
                                }
                            }

                            for (Map.Entry<String, Object> entry : payloads.entrySet()) {
                                String key = entry.getKey();
                                if(properties.getProperty("mandatory").equalsIgnoreCase("true")) {
                                    if (key.contains(schemaName) && key.contains("key_removed_")) {
                                        generateNegative(methodNode, key, methodName);
                                    }
                                }
                                if(properties.getProperty("boundaryValue").equalsIgnoreCase("true")) {
                                    if (key.contains(schemaName) && key.contains("positive_corner_case")) {
                                        generatePositive(methodNode, key, methodName);
                                    }
                                    if (key.contains(schemaName) && key.contains("negative_corner_case")) {
                                        generateNegative(methodNode, key, methodName);
                                    }
                                }
                                if(properties.getProperty("type").equalsIgnoreCase("true")) {
                                    if (key.contains(schemaName) && key.contains("changed")) {
                                        generateNegative(methodNode, key, methodName);
                                    }
                                }
                                if(properties.getProperty("format").equalsIgnoreCase("email")) {
                                    if (key.contains(schemaName) && key.contains("_as_email")) {
                                        generateNegative(methodNode, key, methodName);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        System.out.println(payloads.size());
    }


    private static void generateScenarios(JsonNode methodNode, Map<String, Object> payloads,String methodName) {
        Properties properties = new Properties();
        InputStream inputStream = Run.class.getClassLoader().getResourceAsStream("config.properties");
        try {
            properties.load(inputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        JsonNode requestBodyNode = methodNode.path("requestBody");
        if (!requestBodyNode.isMissingNode()) {
            JsonNode contentNode = requestBodyNode.path("content");
            Iterator<String> contentTypes = contentNode.fieldNames();
            while (contentTypes.hasNext()) {
                String contentType = contentTypes.next();
                JsonNode contentTypeNode = contentNode.path(contentType);
                if (contentTypeNode.path("schema").has("oneOf")) {
                    JsonNode schemaRef = contentTypeNode.path("schema").path("oneOf");
                    if (schemaRef.size() > 0) {
                        for (int i = 0; i < schemaRef.size(); i++) {
                            String[] parts = schemaRef.get(i).get("$ref").asText().split("/");
                            String schemaName = parts[parts.length - 1];
                            for (Map.Entry<String, Object> entry : payloads.entrySet()) {
                                String key = entry.getKey();
                                if (key.equalsIgnoreCase(schemaName)) {
                                    generatePositive(methodNode, key, methodName);
                                }
                            }

                            for (Map.Entry<String, Object> entry : payloads.entrySet()) {
                                String key = entry.getKey();
                                if(properties.getProperty("mandatory").equalsIgnoreCase("true")) {
                                    if (key.contains(schemaName) && key.contains("key_removed_")) {
                                        generateNegative(methodNode, key, methodName);
                                    }
                                }
                                if(properties.getProperty("boundaryValue").equalsIgnoreCase("true")) {
                                    if (key.contains(schemaName) && key.contains("positive_corner_case")) {
                                        generatePositive(methodNode, key, methodName);
                                    }
                                    if (key.contains(schemaName) && key.contains("negative_corner_case")) {
                                        generateNegative(methodNode, key, methodName);
                                    }
                                }
                                if(properties.getProperty("type").equalsIgnoreCase("true")) {
                                    if (key.contains(schemaName) && key.contains("changed")) {
                                        generateNegative(methodNode, key, methodName);
                                    }
                                }
                                if(properties.getProperty("format").equalsIgnoreCase("email")) {
                                 if (key.contains(schemaName) && key.contains("_as_email")) {
                                        generateNegative(methodNode, key, methodName);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        System.out.println(payloads.size());
    }

    private static void generatePositive(JsonNode methodNode, String schemaName,String methodName,String responseCode) {
        System.out.println("positive"+schemaName);

        GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response "+responseCode+" for "+schemaName+"\n");
        GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
        GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");
        GenerateFeatureFile.addText("\t    And user sets request body for " + "\"" + schemaName + "\"" + "\n");
        GenerateFeatureFile.addText("\t    And user sets headers as:\n");
        GenerateFeatureFile.addText("\t      | Content-Type | application/json |\n");

        if (methodNode.has("parameters")) {
            parserForParameters(methodNode.get("parameters"));
        }

        GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
        GenerateFeatureFile.addText("\t    Then user verifies "+responseCode+" is the response code\n");
        //    GenerateFeatureFile.addText("\t    And user verifies \"" + responseDetails.path("description").asText() + "\" is the response message\n");
    }

    private static void generatefor401(JsonNode methodNode, String schemaName,String methodName,String responseCode) {
        System.out.println("positive"+schemaName);

        GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response "+responseCode+" for "+schemaName+"\n");
        GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
        GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");
        GenerateFeatureFile.addText("\t    And user sets request body for " + "\"" + schemaName + "\"" + "\n");
        GenerateFeatureFile.addText("\t    And user sets headers as:\n");
        GenerateFeatureFile.addText("\t      | Content-Type | application/json |\n");

        if (methodNode.has("parameters")) {
            parserForParameters(methodNode.get("parameters"));
        }

        GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
        GenerateFeatureFile.addText("\t    Then user verifies "+responseCode+" is the response code\n");
        //    GenerateFeatureFile.addText("\t    And user verifies \"" + responseDetails.path("description").asText() + "\" is the response message\n");
    }
    private static void generatefor403(JsonNode methodNode, String schemaName,String methodName,String responseCode) {
        System.out.println("positive"+schemaName);

        GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response "+responseCode+" for "+schemaName+"\n");
        GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
        GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");
        GenerateFeatureFile.addText("\t    And user sets request body for " + "\"" + schemaName + "\"" + "\n");
        GenerateFeatureFile.addText("\t    And user sets headers as:\n");
        GenerateFeatureFile.addText("\t      | Content-Type | application/json |\n");

        if (methodNode.has("parameters")) {
            parserForParameters(methodNode.get("parameters"));
        }

        GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
        GenerateFeatureFile.addText("\t    Then user verifies "+responseCode+" is the response code\n");
        //    GenerateFeatureFile.addText("\t    And user verifies \"" + responseDetails.path("description").asText() + "\" is the response message\n");
    }

    private static void generatePositive(JsonNode methodNode, String schemaName,String methodName) {
        System.out.println("positive"+schemaName);

        GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response 201 for "+schemaName+"\n");
        GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
        GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");
        GenerateFeatureFile.addText("\t    And user sets request body for " + "\"" + schemaName + "\"" + "\n");
        GenerateFeatureFile.addText("\t    And user sets headers as:\n");
        GenerateFeatureFile.addText("\t      | Content-Type | application/json |\n");

        if (methodNode.has("parameters")) {
            parserForParameters(methodNode.get("parameters"));
        }

           GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
        GenerateFeatureFile.addText("\t    Then user verifies 201 is the response code\n");
        //    GenerateFeatureFile.addText("\t    And user verifies \"" + responseDetails.path("description").asText() + "\" is the response message\n");
    }

    private static void generateNegative(JsonNode methodNode, String schemaName,String methodName) {
        System.out.println("negative"+schemaName);

        GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response 400 for "+schemaName+"\n");
        GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
        GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");
        GenerateFeatureFile.addText("\t    And user sets request body for " + "\"" + schemaName + "\"" + "\n");
        GenerateFeatureFile.addText("\t    And user sets headers as:\n");
        GenerateFeatureFile.addText("\t      | Content-Type | application/json |\n");

        if (methodNode.has("parameters")) {
            parserForParameters(methodNode.get("parameters"));
        }

        GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
        GenerateFeatureFile.addText("\t    Then user verifies 400 is the response code\n");
        //    GenerateFeatureFile.addText("\t    And user verifies \"" + responseDetails.path("description").asText() + "\" is the response message\n");

    }

    private static void generateNegativeScenarios(JsonNode methodNode, String methodName)
    {
        for(int i=0;i<methodNode.get("parameters").size();i++)
        {
            if(methodNode.get("parameters").get(i).has("required"))
            {
                GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response 400 for required "+methodNode.get("parameters").get(i).get("name").asText()+"\n");
                GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
                GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");
                if(methodNode.get("parameters").size()>1)
                {
                    if(methodNode.get("parameters").isArray())
                    {
                        List<Object> parameters = new ArrayList();
                        for(int j=0;j<methodNode.get("parameters").size();j++)
                        {
                            if(!(i==j))
                            {
                                parameters.add(methodNode.get("parameters").get(j));
                            }
                        }
                        ObjectMapper objectMapper = new ObjectMapper();
                        JsonNode jsonNode = objectMapper.valueToTree(parameters);
                        parserForParameters(jsonNode);
                    }
                }
                GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
                GenerateFeatureFile.addText("\t    Then user verifies 400 is the response code\n");
            }
            if(methodNode.get("parameters").get(i).has("type")) {
                parserParameters(methodNode, methodNode.get("parameters").get(i),methodName);
            }

        }
    }

    private static void generateNegative(JsonNode methodNode, String schemaName,String methodName,String responseCode) {
        System.out.println("negative"+schemaName);

        GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response 404 for "+methodNode.get("parameters").get(0).get("name").asText()+schemaName+"\n");
        GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
        GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");
        GenerateFeatureFile.addText("\t    And user sets request body for " + "\"" + schemaName + "\"" + "\n");
        GenerateFeatureFile.addText("\t    And user sets headers as:\n");
        GenerateFeatureFile.addText("\t      | Content-Type | application/json |\n");

        if (methodNode.has("parameters")) {
            parserForParameters(methodNode.get("parameters"));
        }

        GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
        GenerateFeatureFile.addText("\t    Then user verifies "+responseCode+" is the response code\n");
        //    GenerateFeatureFile.addText("\t    And user verifies \"" + responseDetails.path("description").asText() + "\" is the response message\n");

    }

    private static void generateNegativeForParameters(JsonNode methodNode, String schemaName,String methodName,String responseCode) {
        System.out.println("negative"+schemaName);

        GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response 400 for "+schemaName+"\n");
        GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
        GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");

        if (methodNode.has("parameters")) {
            parserForParameters(methodNode.get("parameters"));
        }

        GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
        GenerateFeatureFile.addText("\t    Then user verifies "+responseCode+" is the response code\n");
        //    GenerateFeatureFile.addText("\t    And user verifies \"" + responseDetails.path("description").asText() + "\" is the response message\n");

    }



    private static void parserForParameters(JsonNode parameterNode) {
        Integer num=0;
        if (parameterNode.size() > 0) {
            for (int i = 0; i < parameterNode.size(); i++) {
                if (parameterNode.get(i).has("in")) {
                    if (parameterNode.get(i).get("in").asText().equalsIgnoreCase("query")) {
                        num++;
                        if (parameterNode.get(i).has("example")) {
                            String paramName = parameterNode.get(i).get("name").asText().replaceAll("^\"|\"$", ""); // Remove surrounding quotes
                            String paramValue = parameterNode.get(i).get("example").asText().replaceAll("^\"|\"$", ""); // Remove surrounding quotes

                            GenerateFeatureFile.addText("\t   When user sets following query parameters: \n");
                            GenerateFeatureFile.addText("\t   |" + paramName + " | " + paramValue + " |\n");
                        } else {
                            System.out.println("parameter name->" + parameterNode.get(i).get("name"));
                   //         System.out.println("parameter value->" + parameterNode.get(i).get("schema").get("type"));
                            if(num<=1) {
                                GenerateFeatureFile.addText("\t    When user sets following query parameters: \n");
                            }
                            GenerateFeatureFile.addText("\t       |" + parameterNode.get(i).get("name") + " |  "+ parameterNode.get(i).get("name") +" |\n");
                        }
                    } else if (parameterNode.get(i).get("in").asText().equalsIgnoreCase("header")) {
                        if (parameterNode.get(i).has("example")) {
                            GenerateFeatureFile.addText("\t    When user sets header " + parameterNode.get(i).get("name") + " to " + parameterNode.get(i).get("example") + " \n");
                        } else if(parameterNode.get(i).get("schema").get("type").asText().equalsIgnoreCase("boolean")) {
                            GenerateFeatureFile.addText("\t    When user sets header " + parameterNode.get(i).get("name") + " to \"true\"\n");
                        }else {
                            if(parameterNode.get(i).get("name").asText().equalsIgnoreCase("token"))
                            {
                                GenerateFeatureFile.addText("\t    When user sets header " + parameterNode.get(i).get("name") + " to \"AuthToken\"\n");
                            }
                            else {
                                GenerateFeatureFile.addText("\t    When user sets header " + parameterNode.get(i).get("name") + " to " + parameterNode.get(i).get("name") + "\n");
                            }
                        }
                    } else if (parameterNode.get(i).get("in").asText().equalsIgnoreCase("path")) {
                        if (parameterNode.get(i).has("example")) {
                            GenerateFeatureFile.addText("\t    When user sets path parameter " + parameterNode.get(i).get("name") + " to " + parameterNode.get(i).get("example") + "\n");
                        } else {
                            GenerateFeatureFile.addText("\t    When user sets path parameter " + parameterNode.get(i).get("name") + " to " + parameterNode.get(i).get("name") + "\n");
                        }
                    }
                    else if (parameterNode.get(i).get("in").asText().equalsIgnoreCase("formData")) {
                        num=1;
                        if (parameterNode.get(i).has("example")) {
                            String paramName = parameterNode.get(i).get("name").asText().replaceAll("^\"|\"$", ""); // Remove surrounding quotes
                            String paramValue = parameterNode.get(i).get("example").asText().replaceAll("^\"|\"$", ""); // Remove surrounding quotes

                            GenerateFeatureFile.addText("\t   When user sets following form data parameters: \n");
                            GenerateFeatureFile.addText("\t   |" + paramName + " | " + paramValue + " |\n");
                        } else {
                            System.out.println("parameter name->" + parameterNode.get(i).get("name"));
                            //         System.out.println("parameter value->" + parameterNode.get(i).get("schema").get("type"));
                            if(num<=1) {
                                GenerateFeatureFile.addText("\t    When user sets following form data parameters: \n");
                            }
                            GenerateFeatureFile.addText("\t       |" + parameterNode.get(i).get("name") + " |  "+ parameterNode.get(i).get("name") +" |\n");
                        }
                    }
                }
            }
        }
    }

    private static void parserForParameters(JsonNode parameterNode,Boolean addStep) {
        if (parameterNode.size() > 0) {
            for (int i = 0; i < parameterNode.size(); i++) {
                if (parameterNode.get(i).has("in")) {
                    if (parameterNode.get(i).get("in").asText().equalsIgnoreCase("query")) {
                        if (parameterNode.get(i).has("example")) {
                            String paramName = parameterNode.get(i).get("name").asText().replaceAll("^\"|\"$", ""); // Remove surrounding quotes
                            String paramValue = parameterNode.get(i).get("example").asText().replaceAll("^\"|\"$", ""); // Remove surrounding quotes

                            GenerateFeatureFile.addText("\t   When user sets following query parameters: \n");
                            GenerateFeatureFile.addText("\t   |" + paramName + " | " + paramValue + " |\n");
                        } else {
                            System.out.println("parameter name->" + parameterNode.get(i).get("name"));
                            //         System.out.println("parameter value->" + parameterNode.get(i).get("schema").get("type"));
                            if(addStep) {
                                GenerateFeatureFile.addText("\t     When user sets following query parameters: \n");
                            }
                            GenerateFeatureFile.addText("\t       |" + parameterNode.get(i).get("name") + " |  "+ parameterNode.get(i).get("name") +" |\n");
                        }
                    } else if (parameterNode.get(i).get("in").asText().equalsIgnoreCase("header")) {

                        if (parameterNode.get(i).has("example")) {
                            GenerateFeatureFile.addText("\t    When user sets header " + parameterNode.get(i).get("name") + " to " + parameterNode.get(i).get("example") + " \n");
                        } else if(parameterNode.get(i).get("schema").get("type").asText().equalsIgnoreCase("boolean")) {
                            GenerateFeatureFile.addText("\t    When user sets header " + parameterNode.get(i).get("name") + " to \"true\"\n");
                        }else {
                            if(parameterNode.get(i).get("name").asText().equalsIgnoreCase("token"))
                            {
                                GenerateFeatureFile.addText("\t    When user sets header " + parameterNode.get(i).get("name") + " to \"AuthToken\"\n");
                            }
                            else {
                                GenerateFeatureFile.addText("\t    When user sets header " + parameterNode.get(i).get("name") + " to " + parameterNode.get(i).get("name") + "\n");
                            }
                        }
                    } else if (parameterNode.get(i).get("in").asText().equalsIgnoreCase("path")) {
                        if (parameterNode.get(i).has("example")) {
                            GenerateFeatureFile.addText("\t    When user sets path parameter " + parameterNode.get(i).get("name") + " to " + parameterNode.get(i).get("example") + "\n");
                        } else {
                            GenerateFeatureFile.addText("\t    When user sets path parameter " + parameterNode.get(i).get("name") + " to " + parameterNode.get(i).get("name") + "\n");
                        }
                    }
                }
            }
        }
    }


    private static void parserParameters(JsonNode methodNode,JsonNode parameterNode,String methodName)
    {
      if(parameterNode.has("type"))
      {
         changeTypeOfParameter(methodNode,parameterNode,methodName);
      }
    }

    private static void changeTypeOfParameter(JsonNode methodNode,JsonNode jsonNode,String methodName)
    {
        if (jsonNode.has("type"))
        {
            if (jsonNode.get("type").asText().equals("integer"))
            {
                parameterSteps(jsonNode,"abc",methodName,"String",methodNode);
                parameterSteps(jsonNode,true,methodName,"Boolean",methodNode);
            }
            else if(jsonNode.get("type").asText().equals("string"))
            {
                parameterSteps(jsonNode,1,methodName,"Integer",methodNode);
                parameterSteps(jsonNode,true,methodName,"Boolean",methodNode);
            }
            else if(jsonNode.get("type").asText().equals("boolean"))
            {
                parameterSteps(jsonNode,"abc",methodName,"String",methodNode);
                parameterSteps(jsonNode,1,methodName,"Integer",methodNode);
            }
            else if (jsonNode.get("type").asText().equals("file"))
            {
                parameterSteps(jsonNode,"abc",methodName,"String",methodNode);
                parameterSteps(jsonNode,1,methodName,"Integer",methodNode);
                parameterSteps(jsonNode,true,methodName,"Boolean",methodNode);
            }
        }
    }


    public static void parameterSteps(JsonNode jsonNode,Object Value,String methodName,String changeType,JsonNode methodNode)
    {
         if (jsonNode.get("in").asText().equalsIgnoreCase("query"))
         {
             if (jsonNode.has("example"))
             {
                 String paramName = jsonNode.get("name").asText().replaceAll("^\"|\"$", ""); // Remove surrounding quotes
                 Object paramValue = Value;
                 GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response 400 for "+jsonNode.get("name")+" key changed to " +changeType+"\n");
                 GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
                 GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");
                 GenerateFeatureFile.addText("\t   When user sets following query parameters: \n");
                 if(methodNode.get("parameters").size()>1)
                 {
                    if(methodNode.get("parameters").isArray())
                    {
                       List<Object> parameters = new ArrayList();
                       for(int j=0;j<methodNode.get("parameters").size();j++)
                       {
                          if(!(jsonNode.get("name")==methodNode.get("parameters").get(j).get("name")))
                          {
                             parameters.add(methodNode.get("parameters").get(j));
                          }
                       }
                    ObjectMapper objectMapper = new ObjectMapper();
                    JsonNode jsonNodeForOthers = objectMapper.valueToTree(parameters);
                    parserForParameters(jsonNodeForOthers,false);
                 }
             }
             GenerateFeatureFile.addText("\t   |" + jsonNode.get("name") + " | " + Value + " |\n");
             GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
             GenerateFeatureFile.addText("\t    Then user verifies 400 is the response code\n");
             }
             else
             {
                System.out.println("parameter name->" + jsonNode.get("name"));
                //         System.out.println("parameter value->" + parameterNode.get(i).get("schema").get("type"));
                GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response 400 for "+jsonNode.get("name")+" key changed to " +changeType+"\n");
                GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
                GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");
                GenerateFeatureFile.addText("\t     When user sets following query parameters: \n");
                GenerateFeatureFile.addText("\t       |" + jsonNode.get("name") + " |  " + Value + " |\n");
                if(methodNode.get("parameters").size()>1)
                {
                   if(methodNode.get("parameters").isArray())
                            {
                                List<Object> parameters = new ArrayList();
                                for(int j=0;j<methodNode.get("parameters").size();j++)
                                {
                                    if(!(jsonNode.get("name")==methodNode.get("parameters").get(j).get("name")))
                                    {
                                        parameters.add(methodNode.get("parameters").get(j));
                                    }
                                    if(!(methodNode.get("parameters").get(j).get("in").asText().equalsIgnoreCase("query")))
                                    {
                                        if(methodNode.get("parameters").get(j).get("in").asText().equalsIgnoreCase("formData"))
                                        {
                                            GenerateFeatureFile.addText("\t    When user sets following form data parameters: \n");
                                            GenerateFeatureFile.addText("\t       |" + methodNode.get("parameters").get(j).get("name") + " |  "+ methodNode.get("parameters").get(j).get("name") +" |\n");
                                        }
                                        else if(methodNode.get("parameters").get(j).get("in").asText().equalsIgnoreCase("path"))
                                        {
                                            GenerateFeatureFile.addText("\t    When user sets path parameter " + jsonNode.get("name") + " to " + jsonNode.get("name") + "\n");
                                        }
                                    }
                                }
                                ObjectMapper objectMapper = new ObjectMapper();
                                JsonNode jsonNodeForOthers = objectMapper.valueToTree(parameters);
                                parserForParameters(jsonNodeForOthers,false);
                            }
                        }
                        GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
                        GenerateFeatureFile.addText("\t    Then user verifies 400 is the response code\n");
                    }
                }
                else if (jsonNode.get("in").asText().equalsIgnoreCase("path"))
                {
                    if (jsonNode.has("example"))
                    {
                        GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response 400 for "+jsonNode.get("name")+" key changed to " +changeType+"\n");
                        GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
                        GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");
                        GenerateFeatureFile.addText("\t    When user sets path parameter " + jsonNode.get("name") + " to " + Value + "\n");
                        if(methodNode.get("parameters").size()>1)
                        {
                            if(methodNode.get("parameters").isArray())
                            {
                                List<Object> parameters = new ArrayList();
                                for(int j=0;j<methodNode.get("parameters").size();j++)
                                {
                                    if(!(jsonNode.get("name")==methodNode.get("parameters").get(j).get("name")))
                                    {
                                        parameters.add(methodNode.get("parameters").get(j));
                                    }
                                }
                                ObjectMapper objectMapper = new ObjectMapper();
                                JsonNode jsonNodeForOthers = objectMapper.valueToTree(parameters);
                                parserForParameters(jsonNodeForOthers,false);
                            }
                        }
                        GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
                        GenerateFeatureFile.addText("\t    Then user verifies 400 is the response code\n");
                    } else {
                        GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response 400 for "+jsonNode.get("name")+" key changed to " +changeType+"\n");
                        GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
                        GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");
                        GenerateFeatureFile.addText("\t    When user sets path parameter " + jsonNode.get("name") + " to " + Value + "\n");
                        if(methodNode.get("parameters").size()>1)
                        {
                            if(methodNode.get("parameters").isArray())
                            {
                                List<Object> parameters = new ArrayList();
                                for(int j=0;j<methodNode.get("parameters").size();j++)
                                {
                                    if(!(jsonNode.get("name")==methodNode.get("parameters").get(j).get("name")))
                                    {
                                        parameters.add(methodNode.get("parameters").get(j));
                                    }
                                }
                                ObjectMapper objectMapper = new ObjectMapper();
                                JsonNode jsonNodeForOthers = objectMapper.valueToTree(parameters);
                                parserForParameters(jsonNodeForOthers,false);
                            }
                        }
                        GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
                        GenerateFeatureFile.addText("\t    Then user verifies 400 is the response code\n");
                    }
                }
        if (jsonNode.get("in").asText().equalsIgnoreCase("formData"))
        {
            if (jsonNode.has("example"))
            {
                String paramName = jsonNode.get("name").asText().replaceAll("^\"|\"$", ""); // Remove surrounding quotes
                Object paramValue = Value;
                GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response 400 for "+jsonNode.get("name")+" key changed to " +changeType+"\n");
                GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
                GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");
                GenerateFeatureFile.addText("\t   When user sets following query parameters: \n");
                if(methodNode.get("parameters").size()>1)
                {
                    if(methodNode.get("parameters").isArray())
                    {
                        List<Object> parameters = new ArrayList();
                        for(int j=0;j<methodNode.get("parameters").size();j++)
                        {
                            if(!(jsonNode.get("name")==methodNode.get("parameters").get(j).get("name")))
                            {
                                parameters.add(methodNode.get("parameters").get(j));
                            }
                        }
                        ObjectMapper objectMapper = new ObjectMapper();
                        JsonNode jsonNodeForOthers = objectMapper.valueToTree(parameters);
                        parserForParameters(jsonNodeForOthers,false);
                    }
                }
                GenerateFeatureFile.addText("\t   |" + jsonNode.get("name") + " | " + Value + " |\n");
                GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
                GenerateFeatureFile.addText("\t    Then user verifies 400 is the response code\n");
            }
            else
            {
                System.out.println("parameter name->" + jsonNode.get("name"));
                //         System.out.println("parameter value->" + parameterNode.get(i).get("schema").get("type"));
                GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response 400 for "+jsonNode.get("name")+" key changed to " +changeType+"\n");
                GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
                GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");
                GenerateFeatureFile.addText("\t    When user sets following form data parameters: \n");
                GenerateFeatureFile.addText("\t       |" + jsonNode.get("name") + " |  "+ Value +" |\n");
                if(methodNode.get("parameters").size()>1)
                {
                    if(methodNode.get("parameters").isArray())
                    {
                        List<Object> parameters = new ArrayList();
                        for(int j=0;j<methodNode.get("parameters").size();j++)
                        {
                            if(!(jsonNode.get("name")==methodNode.get("parameters").get(j).get("name")))
                            {
                                parameters.add(methodNode.get("parameters").get(j));
                            }
                            if(!(methodNode.get("parameters").get(j).get("in").asText().equalsIgnoreCase("formData")))
                            {
                                if(methodNode.get("parameters").get(j).get("in").asText().equalsIgnoreCase("query"))
                                {
                                    GenerateFeatureFile.addText("\t     When user sets following query parameters: \n");
                                    GenerateFeatureFile.addText("\t       |" + methodNode.get("parameters").get(j).get("name") + " |  " + methodNode.get("parameters").get(j).get("name") + " |\n");
                                }
                                else if(methodNode.get("parameters").get(j).get("in").asText().equalsIgnoreCase("path"))
                                {
                                    GenerateFeatureFile.addText("\t    When user sets path parameter " + jsonNode.get("name") + " to " + jsonNode.get("name") + "\n");
                                }
                            }
                        }
                    }
                }
                GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
                GenerateFeatureFile.addText("\t    Then user verifies 400 is the response code\n");
            }
        }
    }

    private static void parserForRequest(JsonNode jsonSpec, JsonNode methodNode) {
        JsonNode requestBodyNode = methodNode.path("requestBody");
        if (!requestBodyNode.isMissingNode()) {
            JsonNode contentNode = requestBodyNode.path("content");
            Iterator<String> contentTypes = contentNode.fieldNames();
            while (contentTypes.hasNext()) {
                String contentType = contentTypes.next();
                JsonNode contentTypeNode = contentNode.path(contentType);
                if (contentTypeNode.path("schema").has("oneOf")) {
                    JsonNode schemaRef = contentTypeNode.path("schema").path("oneOf");
                    if (schemaRef.size() > 0) {
                        for (int i = 0; i < schemaRef.size(); i++) {
                            String[] parts = schemaRef.get(i).get("$ref").asText().split("/");
                            String schemaName = parts[parts.length - 1];
                            JsonNode componentsNode = jsonSpec.path("components");
                            JsonNode schemaNodes = componentsNode.path("schemas");
                            JsonNode schemaNode = schemaNodes.path(schemaName);

                            if (!schemaNode.isMissingNode()) {
                                ObjectNode bodyNode = new ObjectMapper().createObjectNode();
                                parseProperties(schemaNode.path("properties"), bodyNode);

                                // Print the generated body
                                System.out.println(bodyNode.toPrettyString());

                                saveJsonToFile(schemaName, bodyNode, directory + "requestbodies/"+System.getProperty("environment")+"_data.json");
                                payloads.put(schemaName,bodyNode);
                                // Find required keys
                                fetchRequiredFields(nameOfFile,"yaml",schemaName);
                                parseProperties(schemaName,schemaNode.path("properties"), bodyNode);
                            }
                        }
                    }
                }
            }
        }
    }

    private static void parserForBody(JsonNode jsonSpec, JsonNode methodNode) {
        JsonNode requestBodyNode = methodNode.path("parameters");
        if (!requestBodyNode.isMissingNode()) {
            if (requestBodyNode.isArray()) {
                for (int i = 0; i < requestBodyNode.size(); i++) {
                    if (requestBodyNode.get(i).has("schema")) {
                        JsonNode schemaRef = requestBodyNode.get(i).get("schema");
                        if (schemaRef.size() > 0) {
                                String[] parts = schemaRef.get("$ref").asText().split("/");
                                String schemaName = parts[parts.length - 1];
                                JsonNode componentsNode = jsonSpec.path("definitions");
                                JsonNode schemaNode = componentsNode.path(schemaName);

                                if (!schemaNode.isMissingNode()) {
                                    ObjectNode bodyNode = new ObjectMapper().createObjectNode();
                                    parseProperties(schemaNode.path("properties"), bodyNode);

                                    // Print the generated body
                                    //System.out.println(bodyNode.toPrettyString());

                                    //saveJsonToFile(schemaName, bodyNode, directory + "requestbodies/" + System.getProperty("environment") + "_data.json");
                                    //payloads.put(schemaName, bodyNode);
                                    // Find required keys
                                    fetchRequiredFields(nameOfFile, "yaml", schemaName);
                                    parseProperties(schemaName, schemaNode.path("properties"), bodyNode);
                                }
                            }
                        }
                    }
                }
            }
    }

    private static void createModifiedBodies(ObjectNode originalBody, String schemaName, String keyToModify, String manipulation) {
        ObjectNode modifiedBody = createModifiedBody(originalBody, keyToModify, manipulation);
        payloads.put(schemaName,modifiedBody);
        if (manipulation.equalsIgnoreCase("remove")) {
            saveJsonToFile(schemaName, modifiedBody, directory + "requestbodies/"+System.getProperty("environment")+"_data.json");
        } else if (manipulation.equalsIgnoreCase("changeType")) {
            String modifiedFileName = schemaName + "_" + keyToModify + "_changedType";
            saveJsonToFile(modifiedFileName, modifiedBody, directory + "requestbodies/"+System.getProperty("environment")+"_data.json");
        }
        else if (manipulation.contains("moreThanMinLength")) {
            saveJsonToFile(schemaName, modifiedBody, directory + "requestbodies/"+System.getProperty("environment")+"_data.json");
        }
        else if (manipulation.contains("lessThanMinLength")) {
            saveJsonToFile(schemaName, modifiedBody, directory + "requestbodies/"+System.getProperty("environment")+"_data.json");
        }
        else if (manipulation.contains("moreThanMaxLength")) {
            saveJsonToFile(schemaName, modifiedBody, directory + "requestbodies/"+System.getProperty("environment")+"_data.json");
        }
        else if (manipulation.contains("lessThanMaxLength")) {
            saveJsonToFile(schemaName, modifiedBody, directory + "requestbodies/"+System.getProperty("environment")+"_data.json");
        }
        else if(manipulation.equalsIgnoreCase("number_as_"+keyToModify))
        {
            saveJsonToFile(schemaName, modifiedBody, directory + "requestbodies/"+System.getProperty("environment")+"_data.json");
        }
        else if(manipulation.equalsIgnoreCase("boolean_as_"+keyToModify))
        {
            saveJsonToFile(schemaName, modifiedBody, directory + "requestbodies/"+System.getProperty("environment")+"_data.json");
        }
        else if(manipulation.equalsIgnoreCase("invalid_as_"+keyToModify))
        {
            saveJsonToFile(schemaName, modifiedBody, directory + "requestbodies/"+System.getProperty("environment")+"_data.json");
        }
        else if(manipulation.equalsIgnoreCase("empty_as_"+keyToModify))
        {
            saveJsonToFile(schemaName, modifiedBody, directory + "requestbodies/"+System.getProperty("environment")+"_data.json");
        }
        else if(manipulation.equalsIgnoreCase("long_as_"+keyToModify+"_address"))
        {
            saveJsonToFile(schemaName, modifiedBody, directory + "requestbodies/"+System.getProperty("environment")+"_data.json");
        }
        else if(manipulation.equalsIgnoreCase("null_as_"+keyToModify))
        {
            saveJsonToFile(schemaName, modifiedBody, directory + "requestbodies/"+System.getProperty("environment")+"_data.json");
        }
    }

    private static ObjectNode createModifiedBody(ObjectNode originalBody, String keyToModify, String manipulation) {
        ObjectNode modifiedBody = originalBody.deepCopy();
        if(manipulation.equalsIgnoreCase("number_as_"+keyToModify))
        {
            modifiedBody = generateNegativePayload(modifiedBody,keyToModify,manipulation);
        }
        else if(manipulation.equalsIgnoreCase("boolean_as_"+keyToModify))
        {
            modifiedBody = generateNegativePayload(modifiedBody,keyToModify,manipulation);

        }
        else if(manipulation.equalsIgnoreCase("invalid_as_"+keyToModify))
        {
            modifiedBody = generateNegativePayload(modifiedBody,keyToModify,manipulation);

        }
        else if(manipulation.equalsIgnoreCase("empty_as_"+keyToModify))
        {
            modifiedBody = generateNegativePayload(modifiedBody,keyToModify,manipulation);

        }
        else if(manipulation.equalsIgnoreCase("long_as_"+keyToModify+"_address"))
        {
            modifiedBody = generateNegativePayload(modifiedBody,keyToModify,manipulation);
        }
        else if(manipulation.equalsIgnoreCase("null_as_"+keyToModify))
        {
            modifiedBody = generateNegativePayload(modifiedBody,keyToModify,manipulation);
        }
        return modifiedBody;
    }

    private static ObjectNode generateNegativePayload(JsonNode originalPayload, String key, String scenario) {
        ObjectMapper objectMapper = new ObjectMapper();
        ObjectNode modifiedPayload = (ObjectNode) originalPayload.deepCopy();

        if(scenario.equalsIgnoreCase("boolean_as_"+key))
        {
            modifiedPayload.put(key, true);
        }
        if(scenario.equalsIgnoreCase("long_as_"+key+"_address"))
        {
            modifiedPayload.put(key, "a.very.long.email.address.that.exceeds.typical.length.constraints@domain.com");
        }
        if(scenario.equalsIgnoreCase("number_as_"+key))
        {
            modifiedPayload.put(key, 123456);
        }
        if(scenario.equalsIgnoreCase("null_as_"+key))
        {
            modifiedPayload.putNull(key);
        }
        if(scenario.equalsIgnoreCase("empty_as_"+key))
        {
            modifiedPayload.put(key, "");
        }
        if(scenario.equalsIgnoreCase("invalid_as_"+key))
        {
            modifiedPayload.put(key, "John.Doeinvalid-email");
        }

        return modifiedPayload;
    }

    private static void parseProperties(JsonNode propertiesNode, ObjectNode bodyNode) {
        Iterator<Map.Entry<String, JsonNode>> propertiesIterator = propertiesNode.fields();
        while (propertiesIterator.hasNext()) {
            Map.Entry<String, JsonNode> propertyEntry = propertiesIterator.next();
            String propertyName = propertyEntry.getKey();
            JsonNode propertyNode = propertyEntry.getValue();

            if (propertyNode.has("type")) {
                String type = propertyNode.get("type").asText();
                if (type.equalsIgnoreCase("object")) {
                    ObjectNode nestedNode = new ObjectMapper().createObjectNode();
                    if (propertyNode.has("properties")) {
                        JsonNode nestedPropertiesNode = propertyNode.get("properties");
                        parseProperties(nestedPropertiesNode, nestedNode);
                    }
                    bodyNode.set(propertyName, nestedNode);
                }

                else if (propertyNode.has("example")) {
                    bodyNode.put(propertyName, propertyNode.get("example"));
                }
            }
        }
    }


    private static void parseProperties(String schemaName,JsonNode propertiesNode, ObjectNode bodyNode) {
        Iterator<Map.Entry<String, JsonNode>> propertiesIterator = propertiesNode.fields();
        while (propertiesIterator.hasNext()) {
            Map.Entry<String, JsonNode> propertyEntry = propertiesIterator.next();
            String propertyName = propertyEntry.getKey();
            JsonNode propertyNode = propertyEntry.getValue();
            Iterator<Map.Entry<String, JsonNode>> attributesIterator = propertyNode.fields();
            while (attributesIterator.hasNext()) {
                Map.Entry<String, JsonNode> attributeEntry = attributesIterator.next();
                String attributeName = attributeEntry.getKey();
                JsonNode attributeValue = attributeEntry.getValue();
                if(attributeName.equalsIgnoreCase("format")) {
                    if (attributeValue.asText().equalsIgnoreCase("email")) {
                        System.out.println("email found -->" + propertyNode);
                        createModifiedBodies(bodyNode, schemaName + "_invalid_as_" + propertyName, propertyName, "invalid_as_" + propertyName);
                        createModifiedBodies(bodyNode, schemaName + "_empty_as_" + propertyName, propertyName, "empty_as_" + propertyName);
                        createModifiedBodies(bodyNode, schemaName + "_null_as_" + propertyName, propertyName, "null_as_" + propertyName);
                        createModifiedBodies(bodyNode, schemaName + "_number_as_" + propertyName, propertyName, "number_as_" + propertyName);
                        createModifiedBodies(bodyNode, schemaName + "_boolean_as_" + propertyName, propertyName, "boolean_as_" + propertyName);
                        createModifiedBodies(bodyNode, schemaName + "_long_as_" + propertyName + "_address", propertyName, "long_as_" + propertyName + "_address");
                    }
                }
            }
        }
    }

    private static void saveJsonToFile(String schemaName, ObjectNode bodyNode, String filePath) {
        JsonObject existingJson;
        try (FileReader fileReader = new FileReader(filePath)) {
            existingJson = new JsonParser().parse(fileReader).getAsJsonObject();
        } catch (IOException e) {
            existingJson = new JsonObject();
        }
        existingJson.add(schemaName, new JsonParser().parse(bodyNode.toPrettyString()));
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write(existingJson.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }

    }


    public void main(String[] args) {
    }

    public static void fetchRequiredFields(String specName, String specType, String schemaName) {
        Properties properties = new Properties();
        InputStream inputStream = Run.class.getClassLoader().getResourceAsStream("config.properties");
        try {
            properties.load(inputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Map<String, Object> obj = new HashMap<>();
        File specFile;
        GenericFunctions genericFunctions = new GenericFunctions();
        try {
            if (specType.equalsIgnoreCase("yml") || specType.equalsIgnoreCase("yaml")) {
                Yaml yaml = new Yaml();
                specFile = new File("src/test/resources/swaggerYaml/" + specName);
                obj = yaml.load(IOUtils.toString(new FileInputStream(specFile)));
            } else {
                ObjectMapper mapper = new ObjectMapper();
                specFile = new File("src/test/resources/swaggerYaml/" + specName + ".json");
                obj = mapper.readValue(specFile, new TypeReference<>() {
                });
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        JSONObject schemaParams=null;
        if(new JSONObject(obj).has("components")) {
            schemaParams = new JSONObject(obj).getJSONObject("components").getJSONObject("schemas");
        }
        else {
            schemaParams = new JSONObject(obj).getJSONObject("definitions");
        }

        GenericFunctions.schemaParams = schemaParams;
        GenericFunctions.schemaLimitations = new HashMap<>();
        GenericFunctions.dataTypesForSchema = new HashMap<>();
        genericFunctions.scanSchemaForLimitations(schemaParams.getJSONObject(schemaName), "$.",false);

        genericFunctions.generatePositiveCaseData(schemaName,new JSONObject());

        if(properties.getProperty("mandatory").equalsIgnoreCase("true")) {
            List<String> requiredFields = genericFunctions.listRequiredFields(schemaParams.getJSONObject(schemaName));
            genericFunctions.generateRequestBodiesWithMissingParams(requiredFields, schemaName);
        }

        if(properties.getProperty("boundaryValue").equalsIgnoreCase("true")) {
            genericFunctions.generateRequestBodiesWithCornerCaseValues(schemaName);
        }

        if(properties.getProperty("type").equalsIgnoreCase("true")) {
            genericFunctions.generateRequestBodiesWithImproperDataTypes(schemaName);
        }

    }

    public static void generateBodies(String jsonFileName, String schemaName,String yamlName) {
        Properties properties = new Properties();
        InputStream inputStream = Run.class.getClassLoader().getResourceAsStream("config.properties");
        try {
            properties.load(inputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Map<String, Object> obj = new HashMap<>();
        File specFile;
        GenericFunctions genericFunctions = new GenericFunctions();
        try {
                Yaml yaml = new Yaml();
                specFile = new File("src/test/resources/swaggerYaml/" + yamlName);
                obj = yaml.load(IOUtils.toString(new FileInputStream(specFile)));
        } catch (IOException e) {
            e.printStackTrace();
        }
        JSONObject schemaParams = null;
        if(new JSONObject(obj).has("definitions"))
        {
            schemaParams = new JSONObject(obj).getJSONObject("definitions");
        }
        else {
            schemaParams = new JSONObject(obj).getJSONObject("components").getJSONObject("schemas");
        }

        GenericFunctions.schemaParams = schemaParams;
        GenericFunctions.schemaLimitations = new HashMap<>();
        GenericFunctions.dataTypesForSchema = new HashMap<>();
        genericFunctions.scanSchemaForLimitations(schemaParams.getJSONObject(schemaName), "$.",false);

        parseJsonFileAndStore(directory+"requestbodies/"+jsonFileName);

        if(properties.getProperty("mandatory").equalsIgnoreCase("true")) {
            List<String> requiredFields = genericFunctions.listRequiredFields(schemaParams.getJSONObject(schemaName));
            genericFunctions.generateRequestBodiesWithMissingParams(requiredFields, schemaName);
        }

        if(properties.getProperty("boundaryValue").equalsIgnoreCase("true")) {
            genericFunctions.generateRequestBodiesWithCornerCaseValues(schemaName);
        }

        if(properties.getProperty("type").equalsIgnoreCase("true")) {

            genericFunctions.generateRequestBodiesWithImproperDataTypes(schemaName);
        }


    }

    public static void parseJsonFileAndStore(String filePath) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            // Read JSON file and convert it to Map
            payloads = objectMapper.readValue(new File(filePath), new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>(){});
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
