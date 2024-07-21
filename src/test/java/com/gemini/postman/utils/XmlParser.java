package com.gemini.postman.utils;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.w3c.dom.*;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.xml.parsers.*;
import java.io.*;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class XmlParser {
    public static String directory = "C:\\Users\\jasleen.multani\\Downloads\\postman\\PostmanToRestAssuredConvertor\\src\\test\\resources\\";

    public static void readJson(String fileName) {
        try {
            // Load the XML file
            File inputFile = new File(directory+fileName.replace("/","\\"));
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(inputFile);
            doc.getDocumentElement().normalize();

            // Get all test suites
            NodeList testSuiteList = doc.getElementsByTagName("con:testSuite");
            for (int s = 0; s < testSuiteList.getLength(); s++) {
                Element testSuiteElement = (Element) testSuiteList.item(s);
                String suiteName = testSuiteElement.getAttribute("name");
                System.out.println("Test Suite: " + suiteName);
                GenerateFeatureFile.addText("Feature: Automation for "+suiteName+" Postman Suite\n");

                // Get all test cases for this test suite
                NodeList testCaseList = testSuiteElement.getElementsByTagName("con:testCase");
                for (int i = 0; i < testCaseList.getLength(); i++) {
                    Element testCaseElement = (Element) testCaseList.item(i);
                    String testCaseName = testCaseElement.getAttribute("name");
                    System.out.println("  Test Case: " + testCaseName);
                    GenerateFeatureFile.addText("\n\tScenario: " + testCaseName.replace("\"", "") + "\n");

                    // Get all test steps for this test case
                    NodeList testStepList = testCaseElement.getElementsByTagName("con:testStep");
                    for (int j = 0; j < testStepList.getLength(); j++) {
                        Element testStepElement = (Element) testStepList.item(j);
                        String testStepName = testStepElement.getAttribute("name");
                        String testStepType = testStepElement.getAttribute("type");
                        System.out.println("    Test Step: " + testStepName);
                        System.out.println("      Type: " + testStepType);

                        if ("restrequest".equals(testStepType)) {
                            String methodName = "";
                            String originalUri = "";
                            String headers = "";
                            String body = "";

                            // Get the method name
                            Element configElement = (Element) testStepElement.getElementsByTagName("con:config").item(0);
                            if (configElement != null) {
                                methodName = configElement.getAttribute("methodName");
                            }

                            // Get the original URI
                            Element originalUriElement = (Element) testStepElement.getElementsByTagName("con:originalUri").item(0);
                            if (originalUriElement != null) {
                                originalUri = originalUriElement.getTextContent();
                            }

                            System.out.println("      Original URI: " + originalUri);
                            if(originalUri.contains("/"))
                            {
                                int protocolIndex = originalUri.indexOf("://");
                                if (protocolIndex != -1) {
                                    int firstSlashIndex = originalUri.indexOf('/', protocolIndex + 3); // Add 3 to skip past "://"
                                    if (firstSlashIndex != -1) {
                                        String domain = originalUri.substring(0, firstSlashIndex);
                                        String path = originalUri.substring(firstSlashIndex + 1);
                                        GenerateFeatureFile.addText("\t  Given user sets " + "\"" + domain + "\"" + " as base uri\n");
                                        GenerateFeatureFile.addText("\t  And user sets " + "\"" + path + "\"" + " as base path\n");
                                    }
                                }
                            }

                            // Get the headers
                            NodeList settingList = testStepElement.getElementsByTagName("con:setting");
                            for (int k = 0; k < settingList.getLength(); k++) {
                                Element settingElement = (Element) settingList.item(k);
                                String xmlFragmentContent = settingElement.getTextContent().trim();
                                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                                DocumentBuilder builder = factory.newDocumentBuilder();
                                Document fragmentDoc = builder.parse(new InputSource(new StringReader(xmlFragmentContent)));
                                HashMap<String, String> headersMap = new HashMap<>();
                                NodeList entryList = fragmentDoc.getElementsByTagName("con:entry");
                                for (int m = 0; m < entryList.getLength(); m++) {
                                    Element entryElement = (Element) entryList.item(m);
                                    String key = entryElement.getAttribute("key");
                                    String value = entryElement.getAttribute("value");
                                    headersMap.put(key, value);
                                }
                                if (headersMap.size() > 0) {
                                    GenerateFeatureFile.addText("\t  And user sets headers as:\n");
                                    for (Map.Entry<String, String> entry : headersMap.entrySet()) {
                                        String key = entry.getKey();
                                        String value = entry.getValue();
                                        GenerateFeatureFile.addText("\t  |" + key + "|" + value + "|\n");
                                    }
                                }
                            }

                            NodeList conValueList = testStepElement.getElementsByTagName("con:value");
                            for (int num = 0; num < conValueList.getLength(); num++) {
                                Element conValueElement = (Element) conValueList.item(num);
                                String conValue = conValueElement.getTextContent();
                                // Process the extracted con value as needed
                                System.out.println("Con Value: " + conValue);
                            }

                            // Get the request body
                            Element requestElement = (Element) testStepElement.getElementsByTagName("con:request").item(0);
                            if (requestElement != null) {
                                body = requestElement.getTextContent();
                            }

                            // Check if request body is present and not empty
                            if (requestElement != null && !body.isEmpty()) {
                                JsonObject requestBodyJson = new JsonParser().parse(body).getAsJsonObject();
                                if (requestBodyJson != null) {
                                    // Your existing code to handle request body
                                    JsonObject existingJson;
                                    try (FileReader fileReader = new FileReader(directory + "payload/payload.json")) {
                                        existingJson = new JsonParser().parse(fileReader).getAsJsonObject();
                                    } catch (IOException e) {
                                        existingJson = new JsonObject();
                                    }
                                    // Add or update the request body in the existing JSON data
                                    existingJson.add(testCaseName.replace("\"", ""), requestBodyJson);

                                    // Write the updated JSON data back to payload.json
                                    try (FileWriter writer = new FileWriter(directory + "payload/payload.json")) {
                                        writer.write(existingJson.toString());
                                    } catch (IOException e) {
                                        e.printStackTrace();
                                    }
                                    GenerateFeatureFile.addText("\t  And user sets request body for " + "\"" + testCaseName.replace("\"", "") + "\"" + "\n");
                                } else {
                                    // Request body is null, skip adding it to the JSON payload
                                    System.out.println("Request body is null for test case: " + testCaseName);
                                }
                            } else {
                                // Request body is not present or empty, skip adding it to the JSON payload
                                System.out.println("Request body is not present or empty for test case: " + testCaseName);
                            }

                            GenerateFeatureFile.addText("\t  When user hits \""+methodName+"\" request\n");
                            System.out.println("      Body: " + body);
                        }
                    }
                }
                GenerateFeatureFile.print(suiteName);
            }
        } catch (ParserConfigurationException | SAXException | IOException e) {
            e.printStackTrace();
        }
    }
}
