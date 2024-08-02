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
        JsonNode serversNode = jsonSpec.path("servers");
        parserForResource(jsonSpec, serversNode);
    }

    private static void parserForResource(JsonNode jsonSpec, JsonNode serversNode) {
        String serverUrl = serversNode.get(0).get("url").asText();
        JsonNode pathsNode = jsonSpec.path("paths");
        Iterator<String> pathNames = pathsNode.fieldNames();
        while (pathNames.hasNext()) {
            String path = pathNames.next();
            JsonNode pathNode = pathsNode.path(path);
            Iterator<String> methodNames = pathNode.fieldNames();
            while (methodNames.hasNext()) {
                String methodName = methodNames.next();
                JsonNode methodNode = pathNode.path(methodName);
                if(methodNode.has("parameters")) {
                    JsonNode tokenParam = methodNode.get("parameters");
                    for (int i = 0; i < tokenParam.size(); i++) {
                        if (tokenParam.get(i).get("name").asText().equalsIgnoreCase("token")) {
                            hasToken = true;
                            break;
                        }
                    }
                }
                    writeToSerenityConf(System.getProperty("environment"), "base_uri", serverUrl);
                    writeToSerenityConf(System.getProperty("environment"), methodNode.get("operationId").asText() + "_base_path", path);
                    parserForResponse(jsonSpec, methodNode, methodName);

            }
        }
    }

    private static void parserForResponse(JsonNode jsonSpec, JsonNode methodNode, String methodName) {
        JsonNode responsesNode = methodNode.path("responses");
        Iterator<Map.Entry<String, JsonNode>> responsesIterator = responsesNode.fields();
        GenerateFeatureFile.featureFileContent=new StringBuilder();
        if(hasToken)
        {
            GenerateFeatureFile.addText("@" + methodNode.get("summary").asText().replace(" ", "") + "\n");
            GenerateFeatureFile.addText("Feature: Automation for " + methodNode.path("summary").asText() + "\n");
            GenerateFeatureFile.addText("\n    Background: User Authentication\n");
            GenerateFeatureFile.addText("      Given the user is authenticated\n");
        }
        else {
            GenerateFeatureFile.addText("@" + methodNode.get("summary").asText().replace(" ", "") + "\n");
            GenerateFeatureFile.addText("Feature: Automation for " + methodNode.path("summary").asText() + "\n");
        }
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
                    GenerateFeatureFile.print(methodNode.path("summary").asText());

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
                    GenerateFeatureFile.print(methodNode.path("summary").asText());

                }else {
                    GenerateFeatureFile.addText("\n\t  Scenario: " + methodNode.path("summary").asText() + " - Response " + responseCode + "\n");
                    GenerateFeatureFile.addText("\t    Given user sets \"base_uri\" as base uri\n");
                    GenerateFeatureFile.addText("\t    And user sets \"" + methodNode.get("operationId").asText() + "_base_path\" as base path\n");

                    if (methodNode.has("parameters")) {
                        parserForParameters(methodNode.get("parameters"));
                    }

                    GenerateFeatureFile.addText("\t    When user hits \"" + methodName + "\" request\n");
                    GenerateFeatureFile.addText("\t    Then user verifies " + responseCode + " is the response code\n");
                    GenerateFeatureFile.addText("\t    And user verifies \"" + responseDetails.path("description").asText() + "\" is the response message\n");
                    GenerateFeatureFile.print(methodNode.path("summary").asText());
                }
            }
                else {
                    GenerateFeatureFile.featureFileContent=new StringBuilder();
                if(hasToken)
                {
                    GenerateFeatureFile.addText("@" + methodNode.get("summary").asText().replace(" ", "") + "\n");
                    GenerateFeatureFile.addText("Feature: Automation for " + methodNode.path("summary").asText() + "\n");
                    GenerateFeatureFile.addText("\n    Background: User Authentication\n");
                    GenerateFeatureFile.addText("      Given the user is authenticated\n");
                }
                else {
                    GenerateFeatureFile.addText("@" + methodNode.get("summary").asText().replace(" ", "") + "\n");
                    GenerateFeatureFile.addText("Feature: Automation for " + methodNode.path("summary").asText() + "\n");
                }
                    parserForRequest(jsonSpec, methodNode);
                    generateScenarios(methodNode,payloads,methodName);
                    GenerateFeatureFile.print(methodNode.path("summary").asText());
                }
        }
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



    private static void parserForParameters(JsonNode parameterNode) {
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
                            System.out.println("parameter value->" + parameterNode.get(i).get("schema").get("type"));
                            GenerateFeatureFile.addText("\t     When user sets following query parameters: \n");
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
                } else if (propertyNode.has("example")) {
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
        JSONObject schemaParams = new JSONObject(obj).getJSONObject("components").getJSONObject("schemas");

        GenericFunctions.schemaParams = schemaParams;
        GenericFunctions.schemaLimitations = new HashMap<>();
        GenericFunctions.dataTypesForSchema = new HashMap<>();
        genericFunctions.scanSchemaForLimitations(schemaParams.getJSONObject(schemaName), "$.",false);

        genericFunctions.generatePositiveCaseData(schemaName);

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
        JSONObject schemaParams = new JSONObject(obj).getJSONObject("components").getJSONObject("schemas");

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
