package com.gemini.postman.utils;

import com.gemini.postman.runner.Run;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import parserTesting.DataHandler;

import java.io.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JsonParserForPostman {
    static parserTesting.DataHandler dataHandler = new DataHandler("src/test/java/com/gemini/postman/runner/save.txt");
    public static String directory = "src/test/resources/";

    public static void readJson(String suiteFilePath, String envFilePath)
    {

        try {
//            System.out.println("manas");
            Properties properties = new Properties();
            InputStream inputStream = Run.class.getClassLoader().getResourceAsStream("config.properties");
            properties.load(inputStream);
            String framework = properties.getProperty("framework");
            String[] parts = envFilePath.split("/");
            String fileName = parts[parts.length - 1];
            int extensionIndex = fileName.lastIndexOf('.');
            if (extensionIndex > 0) {
                fileName = fileName.substring(0, extensionIndex);
            }
            String envName =  fileName.split(" ")[0];
            BufferedReader reader = new BufferedReader(new FileReader(directory+suiteFilePath.replace("/","\\")));
            BufferedReader readerEnv = new BufferedReader(new FileReader(directory+envFilePath.replace("/","\\")));
            // Read the JSON data from the file
            StringBuilder jsonStringBuilder = new StringBuilder();
            String line;
            StringBuilder jsonStringBuilderEnv = new StringBuilder();
            String lineEnv;
            while ((line = reader.readLine()) != null)
            {
                jsonStringBuilder.append(line);
            }

            while ((lineEnv = readerEnv.readLine()) != null)
            {
                jsonStringBuilderEnv.append(lineEnv);
            }

            // Parse the JSON data
            String jsonString = jsonStringBuilder.toString();
            JsonParser parser = new JsonParser();
            JsonObject jsonObject = parser.parse(jsonString).getAsJsonObject();

            String jsonStringForEnv = jsonStringBuilderEnv.toString();
            JsonParser parserForEnv = new JsonParser();
            JsonObject jsonObjectForEnv = parserForEnv.parse(jsonStringForEnv).getAsJsonObject();

            JsonObject infoObject = jsonObject.getAsJsonObject("info");
            String name = infoObject.get("name").getAsString();
            GenerateFeatureFile.addText("Feature: Automation for "+name+" Postman Suite\n");


            JsonArray itemArray = jsonObject.getAsJsonArray("item");
            System.out.println("Number of requests are: " +itemArray.size());
            for(int iteration=0;iteration<itemArray.size();iteration++) {
                // check point 1 -----------------=---------------------=-------------------------

                if (itemArray.get(iteration).getAsJsonObject().has("item")) {
                    // Access the specific values you need
                    GenerateFeatureFile.featureFileContent = new StringBuilder();

                    System.out.println("item has items");
                    System.out.println("name for request " + (iteration + 1) + " is " + itemArray.get(iteration).getAsJsonObject().get("name"));
                    String nameOfRequest = itemArray.get(iteration).getAsJsonObject().get("name").getAsString();
                    GenerateFeatureFile.addText("Feature: Automation for "+name+" Postman Suite for "+nameOfRequest+"\n");
                    JsonArray nestedItemArray = itemArray.get(iteration).getAsJsonObject().get("item").getAsJsonArray();
                    for(int nestedIteration=0; nestedIteration<nestedItemArray.size();nestedIteration++)
                    {                System.out.println("check point 3==============================================================");

                        System.out.println("Item array"+nestedItemArray.get(nestedIteration));
                        System.out.println("name for request " + (nestedIteration + 1) + " is " + nestedItemArray.get(nestedIteration).getAsJsonObject().get("name"));
                        String requestName = nestedItemArray.get(nestedIteration).getAsJsonObject().get("name").getAsString();
                        GenerateFeatureFile.addText("\n\tScenario: " + requestName.replace("\"", "") + "\n");

                        if (nestedItemArray.get(nestedIteration).getAsJsonObject().has("event")) {

                            JsonArray eventArray = nestedItemArray.get(nestedIteration).getAsJsonObject().get("event").getAsJsonArray();
                            System.out.println("event for " + requestName + " is: " + itemArray.get(iteration).getAsJsonObject().get("event"));
                            for (int eventIteration = 0; eventIteration < eventArray.size(); eventIteration++) {
                                System.out.println("listen for event  " + (eventIteration + 1) + " belonging to " + requestName + " is: " + eventArray.get(eventIteration).getAsJsonObject().get("listen"));
                                System.out.println("script for event " + (eventIteration + 1) + " belonging to " + requestName + " is: " + eventArray.get(eventIteration).getAsJsonObject().get("script"));
                            }
                        }
                        if (nestedItemArray.get(nestedIteration).getAsJsonObject().has("request")) {
                            JsonObject requestObject = nestedItemArray.get(nestedIteration).getAsJsonObject().get("request").getAsJsonObject();
                            System.out.println("Method for " + requestName + " is: " + requestObject.get("method"));
                            System.out.println("-------------------------------------------------------------------");
                            System.out.println("-------------------------------------------------------------------");

                            System.out.println("-------------------------------------------------------------------");

                            System.out.println("Headers for " + requestName + " is: " + requestObject.get("header"));
                            if (requestObject.get("url").getAsJsonObject().size() > 0) {
                                JsonObject urlObject = requestObject.get("url").getAsJsonObject();
                                System.out.println("Url for " + requestName + " is: " + urlObject.get("raw"));
                                if (urlObject.get("raw").toString().contains("{{") && urlObject.get("raw").toString().contains("}}")) {

                                    //replace
                                    Pattern pattern = Pattern.compile("\\{\\{(.+?)}}");
                                    Matcher matcher = pattern.matcher(urlObject.get("raw").toString());
                                    String value = urlObject.get("raw").toString(); // Initialize value with the raw URL
                                    while (matcher.find()) {
                                        String placeholder = matcher.group(1); // Extract text between {{ and }}
                                        // Here you can process the extracted placeholder text as needed
                                        System.out.println("Extracted placeholder: " + placeholder);
                                        // For this example, let's replace it with "abc"
                                        for (int i = 0; i < jsonObjectForEnv.get("values").getAsJsonArray().size(); i++) {
                                            if (jsonObjectForEnv.get("values").getAsJsonArray().get(i).getAsJsonObject().get("key").toString().replaceAll("\"", "").equals(placeholder)) {
                                                String replacedValue = jsonObjectForEnv.get("values").getAsJsonArray().get(i).getAsJsonObject().get("value").getAsString().replaceAll("\"", "");
                                                value = value.replace("{{" + placeholder + "}}", replacedValue);
                                                System.out.println("Replaced placeholder '" + placeholder + "' with value: " + replacedValue);
                                            }
                                        }
                                    }
                                    if (value.contains("/")) {
                                        String[] valueArray = value.split("(?<!/)/(?!/)", 2); // Splitting only on single forward slash
                                        if (valueArray.length == 2) {
                                            String baseUri = valueArray[0];
                                            String basePath = valueArray[1];
                                            System.out.println("99999888888886444444444444444444444444999999999999");

                                            if(framework.equalsIgnoreCase("serenity")) {
                                                CommonFunctions.writeToSerenityConf(envName,requestName.replace("\"", "").replace(" ","_")+"_baseUri",baseUri.replace("\"", ""));
                                                CommonFunctions.writeToSerenityConf(envName,requestName.replace("\"", "").replace(" ","_")+"_basePath",basePath.replace("\"", ""));
                                                GenerateFeatureFile.addText("\t  Given user sets \"" + requestName.replace("\"", "")+"_baseUri" + "\" as base uri\n");
                                                GenerateFeatureFile.addText("\t  And user sets \"" + requestName.replace("\"", "")+"_basePath" + "\" as base path\n");
                                            }
                                            else if(framework.equalsIgnoreCase("GemRac"))
                                            {
                                                CommonFunctions.writeToSerenityConf(envName, nameOfRequest.replace(" ","_")+nestedItemArray.get(nestedIteration).getAsJsonObject().get("name").toString().replace("\"","").replace(" ","_").replace("(","").replace(")",""), value.replace("\"",""));

                                                GenerateFeatureFile.addText("\t  Given user creates a new request named \""+nameOfRequest+"\" request and sets \""+nameOfRequest.replace(" ","_")+nestedItemArray.get(nestedIteration).getAsJsonObject().get("name").toString().replace("\"","").replace(" ","_").replace("(","").replace(")","")+"\" as endpoint\n");
                                            }
                                        }
                                    }
                                    System.out.println("Replaced url from env for " + requestName + " is: " + value);
                                } else {
                                    StringBuilder path = new StringBuilder();
                                    JsonArray pathArr = urlObject.get("path").getAsJsonArray();
                                    for (int i = 0; i < pathArr.size(); i++) {
                                        if (i > 0) {
                                            path.append("/");
                                        }
                                        path.append(pathArr.get(i).getAsString());
                                    }
                                    if(framework.equalsIgnoreCase("serenity"))
                                    {
                                    GenerateFeatureFile.addText("\t  Given user sets " + "\"" + urlObject.get("raw").toString().split("(?<!/)/(?!/)")[0].replace("\"", "") + "\"" + " as base uri\n");
                                    //    dataHandler.addToFile("body", String.valueOf(urlObject.get("raw")));
                                        System.out.println("please get parse thankyou.................");
                                    GenerateFeatureFile.addText("\t  And user sets " + "\"" + path + "\"" + " as base path\n");

//                                        System.out.println("99999999999999999999999999");
//                                        String key = "path";
//                                        String value1 = path.toString();
//                                        dataHandler.addToFile(key, value1);

                                    }
                                    else if(framework.equalsIgnoreCase("GemRac"))
                                    {
                                        CommonFunctions.writeToSerenityConf(envName, nameOfRequest.replace(" ","_"), urlObject.get("raw").toString().replace("\"",""));
                                        GenerateFeatureFile.addText("\t  Given user creates a new request named \""+nameOfRequest+"\" request and sets \""+nameOfRequest.replace(" ","_")+"\" as endpoint\n");
                                    }
                                }
                                System.out.println("Protocol for " + requestName + " is: " + urlObject.get("protocol"));
                                System.out.println("Host array for " + requestName + " is: " + urlObject.get("host").getAsJsonArray());
                                System.out.println("Path array for " + requestName + " is: " + urlObject.get("path").getAsJsonArray());

//                                String key = "protocol";
//                                String value1 = urlObject.get("protocol").toString();
//                                dataHandler.addToFile(key, value1);
                            }

                            JsonArray headerArray = requestObject.get("header").getAsJsonArray();
                            if(requestObject.has("header")) {
                                if (framework.equalsIgnoreCase("serenity")) {
                                    GenerateFeatureFile.addText("\t  And user sets headers as:\n");
                                } else if (framework.equalsIgnoreCase("GemRac")) {
                                    GenerateFeatureFile.addText("\t  When user adds headers to the request\n");
                                    GenerateFeatureFile.addText("\t  | Header Name | Header Value |\n");
                                }
                                for (int i = 0; i < headerArray.size(); i++) {
                                    JsonObject headerObject = headerArray.get(i).getAsJsonObject();
                                    String headerKey = headerObject.get("key").getAsString();
                                    String headerValue = headerObject.get("value").getAsString();

                                    // Check if the header value contains placeholders
                                    if (headerValue.contains("{{") && headerValue.contains("}}")) {
                                        // Replace placeholders in header value
                                        Pattern pattern = Pattern.compile("\\{\\{(.+?)}}");
                                        Matcher matcher = pattern.matcher(headerValue);
                                        StringBuilder replacedHeaderValue = new StringBuilder(headerValue);
                                        while (matcher.find()) {
                                            String placeholder = matcher.group(1); // Extract text between {{ and }}
                                            // Find and replace placeholder with value from environment JSON
                                            for (int j = 0; j < jsonObjectForEnv.get("values").getAsJsonArray().size(); j++) {
                                                if (jsonObjectForEnv.get("values").getAsJsonArray().get(j).getAsJsonObject().get("key").getAsString().equals(placeholder)) {
                                                    String replacedValue = jsonObjectForEnv.get("values").getAsJsonArray().get(j).getAsJsonObject().get("value").getAsString();
                                                    replacedHeaderValue.replace(matcher.start(), matcher.end(), replacedValue);
                                                    System.out.println("Replaced header placeholder '" + placeholder + "' with value: " + replacedValue);
                                                }
                                            }
                                        }
                                        // Update header value with replaced placeholders
                                        headerValue = replacedHeaderValue.toString();
                                    }

                                    // Add header to the feature file
                                    GenerateFeatureFile.addText("\t  |" + headerKey + "|" + headerValue + "|\n");
                                }
                            }

                            if (requestObject.has("body")) {
                                if (!requestObject.get("body").getAsJsonObject().get("raw").toString().replace("\"", "").isEmpty()) {
                                    // Read existing JSON data from payload.json
                                    if(framework.equalsIgnoreCase("serenity"))
                                    {

                                        JsonObject existingJson;
                                        try (FileReader fileReader = new FileReader(directory + "payload/payload.json")) {
                                            existingJson = new JsonParser().parse(fileReader).getAsJsonObject();
                                        } catch (IOException e) {
                                            existingJson = new JsonObject();
                                        }

                                        // Add or update the request body in the existing JSON data
                                        existingJson.add(nameOfRequest.replace(" ", "_") + "_" + requestName, new JsonParser().parse(requestObject.getAsJsonObject("body").get("raw").getAsString()));

                                        // Write the updated JSON data back to payload.json
                                        try (FileWriter writer = new FileWriter(directory + "payload/payload.json")) {
                                            writer.write(existingJson.toString());
                                        } catch (IOException e) {
                                            e.printStackTrace();
                                        }
                                        GenerateFeatureFile.addText("\t  And user sets request body for " + "\"" + nameOfRequest.replace(" ", "_") + "_" + requestName + "\"" + "\n");
                                    }
                                    else if(framework.equalsIgnoreCase("GemRac"))
                                    {
                                        JsonObject existingJson;
                                        try (FileReader fileReader = new FileReader(directory + "requestbodies/local_data.json")) {
                                            existingJson = new JsonParser().parse(fileReader).getAsJsonObject();
                                        } catch (IOException e) {
                                            existingJson = new JsonObject();
                                        }

                                        // Add or update the request body in the existing JSON data
                                        existingJson.add(nameOfRequest.replace(" ", "_") + "_" + requestName, new JsonParser().parse(requestObject.getAsJsonObject("body").get("raw").getAsString()));

                                        // Write the updated JSON data back to payload.json
                                        try (FileWriter writer = new FileWriter(directory + "requestbodies/local_data.json")) {
                                            writer.write(existingJson.toString());
                                        } catch (IOException e) {
                                            e.printStackTrace();
                                        }
                                        GenerateFeatureFile.addText("\t  And user adds " + "\"" + nameOfRequest.replace(" ", "_") + "_" + requestName + "\" body\n");
                                    }
                                }
                            }

                            if(framework.equalsIgnoreCase("serenity")) {
                                GenerateFeatureFile.addText("\t  When user hits " + requestObject.get("method").toString() + " request\n");
                            }
                            else if(framework.equalsIgnoreCase("GemRac"))
                            {
                                GenerateFeatureFile.addText("\t  When user sends a " + requestObject.get("method").toString() + " request\n");
                            }

                        }


                        if(nestedItemArray.get(nestedIteration).getAsJsonObject().has("event")) {
                            boolean isTestPresent = nestedItemArray.get(nestedIteration).getAsJsonObject().get("event").getAsJsonArray().get(0).getAsJsonObject().get("listen").getAsString().equals("test");
                            if (isTestPresent) {
                                JsonObject script = nestedItemArray.get(nestedIteration).getAsJsonObject().get("event").getAsJsonArray().get(0).getAsJsonObject().get("script").getAsJsonObject();
                                JsonArray exec = script.get("exec").getAsJsonArray();
                                System.out.println("---------------------Test Script---------------------------------");
                                for (int i = 0; i < exec.size(); i++) {
                                    System.out.println("Test Exec " + exec.get(i).getAsString());
                                    if(exec.get(i).getAsString().contains("pm.response")) {
                                        String pmAssertion = exec.get(i).getAsString();
                                        PostmanToRestAssured.generateValidationStep(pmAssertion);
                                    }
                                }
                            }
                        }
                    }
                    GenerateFeatureFile.print(name+"-"+nameOfRequest);
                }
                else {
                    // Access the specific values you need
                    System.out.println("name for request " + (iteration + 1) + " is " + itemArray.get(iteration).getAsJsonObject().get("name"));
                    String requestName = itemArray.get(iteration).getAsJsonObject().get("name").getAsString();
                    GenerateFeatureFile.addText("\n\tScenario: " + requestName.replace("\"", "") + "\n");

                    if (itemArray.get(iteration).getAsJsonObject().has("event")) {
                        JsonArray eventArray = itemArray.get(iteration).getAsJsonObject().get("event").getAsJsonArray();
                        System.out.println("event for " + requestName + " is: " + itemArray.get(iteration).getAsJsonObject().get("event"));
                        for (int eventIteration = 0; eventIteration < eventArray.size(); eventIteration++) {
                            boolean isPreRequestPresent = eventArray.get(eventIteration).getAsJsonObject().get("listen").toString().replace("\"","").equals("prerequest");
                            if (isPreRequestPresent) {
                                JsonArray exec = eventArray.get(eventIteration).getAsJsonObject().get("script").getAsJsonObject().get("exec").getAsJsonArray();
                                System.out.println("---------------------Test Script---------------------------------");
                                for (int i = 0; i < exec.size(); i++) {
                                    System.out.println("Test Exec " + exec.get(i).getAsString());
                                    if(exec.get(i).toString().contains("pm.environment.set"))
                                    {
                                        String pmAssertion = exec.get(i).getAsString();
                                        PostmanToRestAssured.updateEnvJson(requestName.replace("\"", "").replace(" ", "_"),pmAssertion);
                                    }
                                    else if(exec.get(i).toString().contains("pm.environment.get"))
                                    {
                                        String pmAssertion = exec.get(i).getAsString();
                                        PostmanToRestAssured.getEnvJson(jsonObjectForEnv,requestName.replace("\"", "").replace(" ", "_"),pmAssertion);
                                    }
                                    else if(exec.get(i).toString().contains("") || exec.get(i).toString().contains(""))
                                    {

                                    }
                                }
                            }
                        }
                    }
                    if (itemArray.get(iteration).getAsJsonObject().has("request")) {
                        JsonObject requestObject = itemArray.get(iteration).getAsJsonObject().get("request").getAsJsonObject();
                        System.out.println("Method for " + requestName + " is: " + requestObject.get("method"));
                        System.out.println("Headers for " + requestName + " is: " + requestObject.get("header"));
                        if (requestObject.get("url").getAsJsonObject().size() > 0) {
                            JsonObject urlObject = requestObject.get("url").getAsJsonObject();

//                            String key = "url";
//                            String value1= urlObject.toString();
//                            dataHandler.addToFile(key, value1);

//                            String key2 = "method";
//                            String value2 =requestObject.get("method").toString();
//                            dataHandler.addToFile(key2, value2);

                            System.out.println("Url for " + requestName + " is: " + urlObject.get("raw"));
                            if (urlObject.get("raw").toString().contains("{{") && urlObject.get("raw").toString().contains("}}")) {

                                //replace
                                Pattern pattern = Pattern.compile("\\{\\{(.+?)}}");
                                Matcher matcher = pattern.matcher(urlObject.get("raw").toString());
                                String value = urlObject.get("raw").toString(); // Initialize value with the raw URL
                                while (matcher.find()) {
                                    String placeholder = matcher.group(1); // Extract text between {{ and }}
                                    // Here you can process the extracted placeholder text as needed
                                    System.out.println("Extracted placeholder: " + placeholder);
                                    // For this example, let's replace it with "abc"
                                    for (int i = 0; i < jsonObjectForEnv.get("values").getAsJsonArray().size(); i++) {
                                        if (jsonObjectForEnv.get("values").getAsJsonArray().get(i).getAsJsonObject().get("key").toString().replaceAll("\"", "").equals(placeholder)) {
                                            String replacedValue = jsonObjectForEnv.get("values").getAsJsonArray().get(i).getAsJsonObject().get("value").getAsString().replaceAll("\"", "");
                                            value = value.replace("{{" + placeholder + "}}", replacedValue);
                                            System.out.println("Replaced placeholder '" + placeholder + "' with value: " + replacedValue);
                                        }
                                    }
                                }
                                if (value.replace("\"", "").contains("/")) {
                                    String[] valueArray = value.replace("\"", "").split("(?<!/)/(?!/)",2);
                                    if(framework.equalsIgnoreCase("serenity")) {
                                        if(PostmanToRestAssured.postman.get(requestName.replace("\"", "").replace(" ","_")+"_baseuri")!=null)
                                        {
                                            CommonFunctions.writeToSerenityConf(envName, requestName.replace("\"", "").replace(" ", "_") + "_baseuri", PostmanToRestAssured.postman.get(requestName.replace("\"", "").replace(" ","_")+"_baseuri"));
                                            GenerateFeatureFile.addText("\t  Given user sets \"" + requestName.replace("\"", "").replace(" ", "_") + "_baseuri" + "\" as base uri\n");
                                            CommonFunctions.writeToSerenityConf(envName, requestName.replace("\"", "").replace(" ", "_") + "_basepath", valueArray[1].replace("\"", ""));
                                            GenerateFeatureFile.addText("\t  And user sets \"" + requestName.replace("\"", "").replace(" ", "_") + "_basepath" + "\" as base path\n");
                                        }
                                        if(PostmanToRestAssured.postman.get(requestName.replace("\"", "").replace(" ","_")+"_basepath")!=null)
                                        {
                                            CommonFunctions.writeToSerenityConf(envName, requestName.replace("\"", "").replace(" ", "_") + "_baseuri", valueArray[0].replace("\"", ""));
                                            GenerateFeatureFile.addText("\t  Given user sets \"" + requestName.replace("\"", "").replace(" ", "_") + "_baseuri" + "\" as base uri\n");
                                            CommonFunctions.writeToSerenityConf(envName, requestName.replace("\"", "").replace(" ", "_") + "_basepath", PostmanToRestAssured.postman.get(requestName.replace("\"", "").replace(" ","_")+"_basepath"));
                                            GenerateFeatureFile.addText("\t  And user sets \"" + requestName.replace("\"", "").replace(" ", "_") + "_basepath" + "\" as base path\n");
                                        }
                                        else
                                        {
                                            CommonFunctions.writeToSerenityConf(envName, requestName.replace("\"", "").replace(" ", "_") + "_baseuri", valueArray[0].replace("\"", ""));
                                            CommonFunctions.writeToSerenityConf(envName, requestName.replace("\"", "").replace(" ", "_") + "_basepath", valueArray[1].replace("\"", ""));
                                            GenerateFeatureFile.addText("\t  Given user sets \"" + requestName.replace("\"", "").replace(" ", "_") + "_baseuri" + "\" as base uri\n");
                                            GenerateFeatureFile.addText("\t  And user sets \"" + requestName.replace("\"", "").replace(" ", "_") + "_basepath" + "\" as base path\n");
                                        }
                                    }
                                    else if(framework.equalsIgnoreCase("GemRac"))
                                    {
                                        CommonFunctions.writeToSerenityConf(envName, requestName.replace(" ","_"), value.replace("\"",""));
                                        GenerateFeatureFile.addText("\t  Given user creates a new request named \""+requestName+"\" request and sets \""+requestName.replace(" ","_")+"\" as endpoint\n");
                                    }
                                }
                                System.out.println("Replaced url from env for " + requestName + " is: " + value);
                            } else {
                                StringBuilder path = new StringBuilder();
                                JsonArray pathArr = urlObject.get("path").getAsJsonArray();
                                for (int i = 0; i < pathArr.size(); i++) {
                                    if (i > 0) {
                                        path.append("/");
                                    }
                                    path.append(pathArr.get(i).getAsString());
                                }
                                if(framework.equalsIgnoreCase("serenity"))
                                {
                                    CommonFunctions.writeToSerenityConf(envName,requestName.replace("\"", "").replace(" ","_")+"_baseUri",urlObject.get("raw").toString().split("(?<!/)/(?!/)")[0].replace("\"", ""));
                                    CommonFunctions.writeToSerenityConf(envName,requestName.replace("\"", "").replace(" ","_")+"_basePath", String.valueOf(path));
                                    GenerateFeatureFile.addText("\t  Given user sets " + "\"" + requestName.replace("\"", "").replace(" ","_")+"_baseUri" + "\"" + " as base uri\n");
                                    GenerateFeatureFile.addText("\t  And user sets " + "\"" + requestName.replace("\"", "").replace(" ","_")+"_basePath" + "\"" + " as base path\n");
                                }
                                else if(framework.equalsIgnoreCase("GemRac"))
                                {
                                    CommonFunctions.writeToSerenityConf(envName, requestName.replace(" ","_"), urlObject.get("raw").toString().replace("\"",""));
                                    GenerateFeatureFile.addText("\t  Given user creates a new request named \""+requestName+"\" request and sets \""+requestName.replace(" ","_")+"\" as endpoint\n");
                                }
                            }
                            System.out.println("Protocol for " + requestName + " is: " + urlObject.get("protocol"));
                            System.out.println("Host array for " + requestName + " is: " + urlObject.get("host").getAsJsonArray());

                            System.out.println("Path array for " + requestName + " is: " + urlObject.get("path").getAsJsonArray());

                        }

                        JsonArray headerArray = requestObject.get("header").getAsJsonArray();
                        if(requestObject.has("header")) {
                            if (framework.equalsIgnoreCase("serenity")) {
                                GenerateFeatureFile.addText("\t  And user sets headers as:\n");
                            } else if (framework.equalsIgnoreCase("GemRac")) {
                                GenerateFeatureFile.addText("\t  When user adds headers to the request\n");
                                GenerateFeatureFile.addText("\t  | Header Name | Header Value |\n");
                            }
                            if (headerArray.size() > 0) {
                                for (int i = 0; i < headerArray.size(); i++) {
                                    JsonObject headerObject = headerArray.get(i).getAsJsonObject();
                                    GenerateFeatureFile.addText("\t  |" + headerObject.get("key").getAsString() + "|" + headerObject.get("value").getAsString() + "|\n");
                                }
                            }
                        }

                        if (requestObject.has("body")) {
                            if(framework.equalsIgnoreCase("serenity")) {
                                if (!requestObject.get("body").getAsJsonObject().get("raw").toString().replace("\"", "").isEmpty()) {
                                    // Read existing JSON data from payload.json
                                    dataHandler.addToFile("body", requestObject.get("body").getAsJsonObject().get("raw"));
//                                    dataHandler.addToFile("body", requestObject.get("body").getAsJsonObject().get("requestObject"));

                                    JsonObject existingJson;
                                    try (FileReader fileReader = new FileReader(directory + "payload/payload.json")) {
                                        existingJson = new JsonParser().parse(fileReader).getAsJsonObject();
                                    } catch (IOException e) {
                                        existingJson = new JsonObject();
                                    }

                                    // Add or update the request body in the existing JSON data
                                    existingJson.add(requestName, new JsonParser().parse(requestObject.getAsJsonObject("body").get("raw").getAsString()));

                                    // Write the updated JSON data back to payload.json
                                    try (FileWriter writer = new FileWriter(directory + "payload/payload.json")) {
                                        writer.write(existingJson.toString());
                                    } catch (IOException e) {
                                        e.printStackTrace();
                                    }
                                    GenerateFeatureFile.addText("\t  And user sets request body for " + "\"" + requestName + "\"" + "\n");
                                }
                            }
                            else if(framework.equalsIgnoreCase("GemRac"))
                            {
                                if (!requestObject.get("body").getAsJsonObject().get("raw").toString().replace("\"", "").isEmpty()) {
                                    // Read existing JSON data from payload.json
                                    JsonObject existingJson;
                                    try (FileReader fileReader = new FileReader(directory + "requestbodies/local_data.json")) {
                                        existingJson = new JsonParser().parse(fileReader).getAsJsonObject();
                                    } catch (IOException e) {
                                        existingJson = new JsonObject();
                                    }

                                    // Add or update the request body in the existing JSON data
                                    existingJson.add(requestName, new JsonParser().parse(requestObject.getAsJsonObject("body").get("raw").getAsString()));

                                    // Write the updated JSON data back to payload.json
                                    try (FileWriter writer = new FileWriter(directory + "requestbodies/local_data.json")) {
                                        writer.write(existingJson.toString());
                                    } catch (IOException e) {
                                        e.printStackTrace();
                                    }
                                    GenerateFeatureFile.addText("\t  And user adds " + "\"" + requestName + "\" body\n");
                                }
                            }
                        }

                        if(framework.equalsIgnoreCase("serenity")) {
                            GenerateFeatureFile.addText("\t  When user hits " + requestObject.get("method").toString() + " request\n");
                            dataHandler.addToFile("method",requestObject.get("method"));
                            System.out.println( requestObject.get("method").toString());
//                            requestObject.get("method").toString()?
                            System.out.println("---------------------------------------------------------------");
                        }
                        else if(framework.equalsIgnoreCase("GemRac"))
                        {
                            GenerateFeatureFile.addText("\t  When user sends a " + requestObject.get("method").toString() + " request\n");

//                            String key = "method";
//                            String value1 =requestObject.get("method").toString();
//                            dataHandler.addToFile(key, value1);

                              }

                        }

                    boolean isTestPresent = itemArray.get(iteration).getAsJsonObject().get("event").getAsJsonArray().get(0).getAsJsonObject().get("listen").getAsString().equals("test");
                    if (isTestPresent) {
                        JsonObject script = itemArray.get(iteration).getAsJsonObject().get("event").getAsJsonArray().get(0).getAsJsonObject().get("script").getAsJsonObject();
                        JsonArray exec = script.get("exec").getAsJsonArray();
                        System.out.println("---------------------Test Script---------------------------------");
                        for (int i = 0; i < exec.size(); i++) {
                            System.out.println("Test Exec " + exec.get(i).getAsString());
                            if(exec.get(i).toString().contains("pm.response") || exec.get(i).toString().contains("pm.expect") || exec.get(i).toString().contains("pm.collectionVariables"))
                            {
                                String pmAssertion = exec.get(i).getAsString();
                                PostmanToRestAssured.generateValidationStep(pmAssertion);
                            }
                        }
                    }
                    GenerateFeatureFile.print(name);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
