package com.gemini.postman.runner;

import java.io.InputStream;
import java.util.Properties;
import com.gemini.postman.utils.*;
import parserTesting.forTestPurpose;

import static parserTesting.TestParser.runToParseEnvAndCollection;

public class Run {
    public static void main(String[] args) {
        try {
            Properties properties = new Properties();
            InputStream inputStream = Run.class.getClassLoader().getResourceAsStream("config.properties");
            properties.load(inputStream);
            String conversionFrom = properties.getProperty("conversionFrom");
            String conversionTo = properties.getProperty("conversionTo");

            if ("SoapUI".equalsIgnoreCase(conversionFrom)) {
                XmlParser.readJson("soapui/Demo (1).xml");
            } else if ("Postman".equalsIgnoreCase(conversionFrom) && "JMX".equalsIgnoreCase(conversionTo)) {
                runToParseEnvAndCollection("SPA-UAT.json","UAT.json");
                forTestPurpose.run();
            }
            else if ("Postman".equalsIgnoreCase(conversionFrom) && "FeatureFile".equalsIgnoreCase(conversionTo)) {
                JsonParserForPostman.readJson("postman/SPA-UAT.json","postman_environments/UAT.json");
            }
            else if("Swagger".equalsIgnoreCase(conversionFrom)) {
                if (System.getProperty("generateTestcase").equalsIgnoreCase("true")) {
                    SwaggerConverter.generateBodies(System.getProperty("environment")+"_data.json", System.getProperty("schemaName"),"API Spec for Mock APIs.yaml");
                } else {
                    SwaggerConverter.readSwaggerYaml("API Spec for Mock APIs.yaml");
                }
            }
            else {
                System.err.println("Unsupported conversionFrom value: " + conversionFrom);
            }


        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
