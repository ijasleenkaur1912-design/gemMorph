package com.gemini.postman.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CommonFunctions {

    public static void writeToSerenityConf(String environment, String key, String value) {
        try (BufferedReader reader = new BufferedReader(new FileReader("src/test/resources/serenity.conf"))) {
            StringBuilder content = new StringBuilder();
            String line;
            boolean inEnvironmentsBlock = false;
            boolean environmentFound = false;
            boolean keyValueAppended = false;

            while ((line = reader.readLine()) != null) {
                if (!inEnvironmentsBlock && line.trim().startsWith("environments {")) {
                    inEnvironmentsBlock = true;
                    content.append(line).append("\n");
                } else if (inEnvironmentsBlock && line.trim().startsWith("}")) {
                    if (environmentFound && !keyValueAppended) {
                        content.append("        \"").append(key).append("\"= \"").append(value).append("\"\n");
                        keyValueAppended = true;
                    }
                    content.append(line).append("\n");
                    environmentFound = false;
                } else if (inEnvironmentsBlock && line.trim().startsWith(environment)) {
                    environmentFound = true;
                    content.append(line).append("\n");
                } else if (environmentFound && line.trim().startsWith("}")) {
                    if (!keyValueAppended) {
                        content.append("        \"").append(key).append("\"= \"").append(value).append("\"\n");
                        keyValueAppended = true;
                    }
                    content.append(line).append("\n");
                } else if (environmentFound && line.trim().startsWith("\"" + key + "\"")) {
                    // If the key already exists in the environment, overwrite its value
                    content.append("        \"").append(key).append("\"= \"").append(value).append("\"\n");
                    keyValueAppended = true;
                } else {
                    content.append(line).append("\n");
                }
            }

            if (!inEnvironmentsBlock) {
                content.append("\nenvironments {\n");
                content.append("    ").append(environment).append(" {\n");
                content.append("        \"").append(key).append("\"= \"").append(value).append("\"\n");
                content.append("    }\n");
                content.append("}\n");
            } else if (environmentFound && !keyValueAppended) {
                content.append("        \"").append(key).append("\"= \"").append(value).append("\"\n");
            }

            try (PrintWriter writer = new PrintWriter(new FileWriter("src/test/resources/serenity.conf"))) {
                writer.print(content);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}