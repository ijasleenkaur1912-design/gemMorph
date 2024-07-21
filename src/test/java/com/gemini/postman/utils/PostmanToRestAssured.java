package com.gemini.postman.utils;

import com.google.gson.JsonObject;
import org.apache.commons.collections.map.HashedMap;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.*;

public class PostmanToRestAssured {

    public static Map<String,String> postman = new HashMap();
    public static void generateValidationStep(String pmAssertion) {
        if (pmAssertion.contains("pm.response.to.have.status")) {
            generateStatusValidation(pmAssertion);
        } else if (pmAssertion.contains("pm.expect(pm.response.json()).to.have.property")) {
            generateResponseContainsKeyValidation(pmAssertion);
        } else if (pmAssertion.contains("pm.expect(pm.response.responseTime).to.be.below")) {
            generateResponseTimeValidation(pmAssertion);
        } else if (pmAssertion.contains("pm.expect(pm.response.json().data).to.eql")) {
            generateResponseDataValidation(pmAssertion);
        } else if (pmAssertion.contains("pm.expect(pm.response.headers.get('Content-Type')).to.include")) {
            generateContentTypeValidation(pmAssertion);
        } else if (pmAssertion.contains("to.not.be.null;")) {
            generateResponseKeyNotNullValidation(pmAssertion);
        } else if (pmAssertion.contains("pm.expect(pm.response.text()).to.not.include")) {
            generateResponseDoesNotContainSensitiveInformationValidation(pmAssertion);
        } else if (pmAssertion.contains("pm.collectionVariables.set")) {
            extractAndLogVariable(pmAssertion);
        }
        else if(pmAssertion.contains("pm.response.json()).to.eql"))
        {
            generateResponseContainsKeyValue(pmAssertion);
        }
        else {
            // Handle unsupported assertion or unrecognized pattern
        }
    }

    private static void generateStatusValidation(String pmAssertion) {
        Matcher matcher = Pattern.compile("pm\\.response\\.to\\.have\\.status\\((\\d+)\\);").matcher(pmAssertion);
        if (matcher.find()) {
            int statusCode = Integer.parseInt(matcher.group(1));
            GenerateFeatureFile.addText("\t Then user verifies " + statusCode+" is the response code\n");
        }
    }

    private static void generateSetVariable(String pmAssertion) {
        Matcher matcher = Pattern.compile("pm\\.collectionVariables\\.set\\('(\\d+) ,(\\d+)\\);").matcher(pmAssertion);
        if (matcher.find()) {
            int jsonKey = Integer.parseInt(matcher.group(1));
            GenerateFeatureFile.addText("\t Then user sets " + jsonKey+" from the response code\n");
        }
    }

    private static void generateResponseContainsKeyValue(String pmAssertion) {
        Matcher matcher = Pattern.compile("pm\\.expect\\(pm\\.response\\.json\\(\\)\\)\\.to\\.eql\\(\\{ '(\\w+)'\\:\\ '(\\w+)' \\}\\);").matcher(pmAssertion);
        if (matcher.find()) {
            String key = matcher.group(1);
            String value = matcher.group(2);
            GenerateFeatureFile.addText("\t Then user verifies response contains" + key+" key with "+ value+" value\n");
        }
    }

    private static void generateResponseContainsKeyValidation(String pmAssertion) {
        Matcher matcher = Pattern.compile("pm\\.expect\\(pm\\.response\\.json\\(\\)\\)\\.to\\.have\\.property\\('(\\w+)'\\);").matcher(pmAssertion);
        if (matcher.find()) {
            String propertyName = matcher.group(1);
            GenerateFeatureFile.addText("\t Then the response should contain the property '" + propertyName + "'\n");
        }
    }

    private static void generateResponseTimeValidation(String pmAssertion) {
        Matcher matcher = Pattern.compile("pm\\.expect\\(pm\\.response\\.responseTime\\)\\.to\\.be\\.below\\((\\d+)\\);").matcher(pmAssertion);
        if (matcher.find()) {
            long expectedResponseTime = Long.parseLong(matcher.group(1));
            GenerateFeatureFile.addText("\t Then the response time should be less than " + expectedResponseTime + " milliseconds"+"\n");
        }
    }

    private static void generateResponseDataValidation(String pmAssertion) {
        Matcher matcher = Pattern.compile("pm\\.expect\\(pm\\.response\\.json\\(\\)\\.data\\)\\.to\\.eql\\((.+?)\\);").matcher(pmAssertion);
        if (matcher.find()) {
            String expectedData = matcher.group(1);
            GenerateFeatureFile.addText("\t Then the response data should be equal to " + expectedData + "\n");
        }
    }

    private static void generateContentTypeValidation(String pmAssertion) {
        Matcher matcher = Pattern.compile("pm\\.expect\\(pm\\.response\\.headers\\.get\\('Content-Type'\\)\\)\\.to\\.include\\((.+?)\\);").matcher(pmAssertion);
        if (matcher.find()) {
            String expectedData = matcher.group(1);
            GenerateFeatureFile.addText("\t Then the Content-Type header should be " + expectedData + "\n");
        }
    }

    private static void generateResponseKeyNotNullValidation(String pmAssertion) {
        Matcher matcher = Pattern.compile("pm\\.expect\\((.+?)\\)\\.to\\.not\\.be\\.null;").matcher(pmAssertion);
        if (matcher.find()) {
            String expectedData = matcher.group(1);
            GenerateFeatureFile.addText("\t Then user verifies '" + expectedData + "' property is not null\n");
        }
    }

    private static void generateResponseDoesNotContainSensitiveInformationValidation(String pmAssertion) {
        Matcher matcher = Pattern.compile("pm\\.expect\\(pm\\.response\\.text\\(\\)\\)\\.to\\.not\\.include\\((.+?)\\);").matcher(pmAssertion);
        if (matcher.find()) {
            String expectedData = matcher.group(1);
            GenerateFeatureFile.addText("\t Then the response should not contain sensitive information like " + expectedData + "\n");
        }
    }

    private static void extractAndLogVariable(String pmAssertion) {
        Matcher matcher = Pattern.compile("pm\\.collectionVariables\\.set\\(\"(\\w+)\", (.+?)\\);").matcher(pmAssertion);
        if (matcher.find()) {
            String variableName = matcher.group(1);
            String variableValue = matcher.group(2);
            GenerateFeatureFile.addText("\t And user saves the value of '" + variableValue + "' as '" + variableName + "' variable\n");
        }
    }

    public static void updateEnvJson(String requestName, String pmAssertion) {
        if (pmAssertion.contains("pm.environment.set")) {
            setEnvValues(requestName,pmAssertion);
        }
        else {
            // Handle unsupported assertion or unrecognized pattern
        }
    }
    public static void getEnvJson(JsonObject jsonObject,String requestName, String pmAssertion) {
        if (pmAssertion.contains("pm.environment.get")) {
            getEnvValues(jsonObject,requestName,pmAssertion);
        }
        else {
            // Handle unsupported assertion or unrecognized pattern
        }
    }
    private static void setEnvValues(String requestName, String pmAssertion) {
        pmAssertion = pmAssertion.trim(); // Trim leading and trailing whitespace
        System.out.println("pmAssertion: " + pmAssertion);
        Matcher matcher = Pattern.compile("pm\\.environment\\.set\\(\\s*\"(\\w+)\",\\s*`([^`]+)`\\)").matcher(pmAssertion); // Simplified pattern
        System.out.println("Regex pattern: " + "pm\\.environment\\.set\\(\\s*\"(\\w+)\",\\s*`([^`]+)`\\)");
        System.out.println("Matcher object: " + matcher);
        System.out.println("pmAssertion: " + pmAssertion);
        if (matcher.find()) {
            String variableName = matcher.group(1);
            String variableValue = matcher.group(2);
            postman.put(requestName + "_base" + variableName, variableValue);
            System.out.println("Match found. Variable name: " + variableName + ", Variable value: " + variableValue);
        } else {
            System.out.println("No match found.");
        }
    }

    private static void getEnvValues(JsonObject jsonObject, String requestName, String pmAssertion) {
        pmAssertion = pmAssertion.trim(); // Trim leading and trailing whitespace
        System.out.println("pmAssertion: " + pmAssertion);
        Matcher matcher = Pattern.compile("const\\s+(\\w+)\\s*=\\s*pm\\.environment\\.get\\(\\s*\"([^\"]+)\"\\);").matcher(pmAssertion); // Simplified pattern
        if (matcher.find()) {
            String variableKey = matcher.group(2);
            String variableName = matcher.group(1);
            String replacedValue ="";
            for (int i = 0; i < jsonObject.get("values").getAsJsonArray().size(); i++) {
                if (jsonObject.get("values").getAsJsonArray().get(i).getAsJsonObject().get("key").toString().replaceAll("\"", "").equals(variableKey)) {
                    replacedValue = jsonObject.get("values").getAsJsonArray().get(i).getAsJsonObject().get("value").getAsString().replaceAll("\"", "");
                }
            }
        postman.put(requestName + "_" + variableName, replacedValue);
            System.out.println("Match found. Variable name: " + variableName + ", Variable value: " + replacedValue);
        } else {
            System.out.println("No match found.");
        }
    }


}

