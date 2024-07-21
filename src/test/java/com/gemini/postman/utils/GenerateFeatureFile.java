package com.gemini.postman.utils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Objects;

public class GenerateFeatureFile {
    static StringBuilder featureFileContent = new StringBuilder();

    public static void addText(String text){
        featureFileContent.append(text);
    }

    public static void print(String featureFileName){
        System.out.println("------------------------------------------------------");
        System.out.println(featureFileContent);
        System.out.println("------------------------------------------------------");
        try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream("src/test/resources/features/"+featureFileName+".feature"), StandardCharsets.UTF_8)) {
            writer.write(String.valueOf(featureFileContent));
        } catch (IOException e) {
            // Handle exception
        }
    }

    private static void checkDuplicateSteps(StringBuilder featureFileContent) {
    }

}
