package parserTesting;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;

/**
 * This class is designed for testing purposes. It reads multiple XML fragments,
 * combines them into a single JMX file, and includes data from a JSON file
 * to generate HTTP samplers.
 */
public class forTestPurpose {

    /**
     * The main method which starts the execution of the program.
     *
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        run();
    }

    /**
     * Initiates the assembly of the JMX file and handles any IO exceptions that occur.
     */
    public static void run() {
        try {
            assembleJMX();
            System.out.println("JMX file assembled successfully.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Assembles the JMX file by combining multiple XML fragments and including
     * data from a JSON file to generate HTTP samplers.
     *
     * @throws IOException If an I/O error occurs.
     */
    public static void assembleJMX() throws IOException {
        String[] fileNames = {
                HEADER_FILE,
                TEST_PLAN_FILE,
                THREAD_GROUP_FILE,
                HTTP_SAMPLER_FILE,
                RESULT_COLLECTOR_FILE,
                FOOTER_FILE
        };
        String outputFileName = "src/test/resources/jmeter/sample-new.jmx";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFileName))) {
            for (String fileName : fileNames) {
                if (!fileName.equals(HTTP_SAMPLER_FILE)) {
                    appendFileContents(writer, fileName);
                } else {
                    generateHttpSampler(writer);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            throw e; // Rethrow the exception to propagate it further
        }
    }

    /**
     * Generates HTTP sampler sections from JSON data and writes them to the given writer.
     *
     * @param writer BufferedWriter to write the generated content.
     * @throws IOException If an I/O error occurs.
     */
    public static void generateHttpSampler(BufferedWriter writer) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        try (FileReader fileReader = new FileReader("src/test/java/parserTesting/TempOutput.json")) {
            JsonNode jsonData = mapper.readTree(fileReader);

            boolean isFirstRequest = true;
            for (JsonNode requestNode : jsonData) {
                String name = requestNode.has("name") ? requestNode.get("name").asText() : "";
                String domain = requestNode.has("domain") ? requestNode.get("domain").asText() : "";
                String path = requestNode.has("path") ? requestNode.get("path").asText() : "";
                String protocol = requestNode.has("protocol") ? requestNode.get("protocol").asText() : "";
                String method = requestNode.has("method") ? requestNode.get("method").asText() : "";
                String requestBody = requestNode.has("body") ? requestNode.get("body").asText() : "";

                if (isFirstRequest) {
                    writer.write("<hashTree>\n");
                    isFirstRequest = false;
                } else {
                    writer.write("<hashTree/>\n");
                }

                String jmxContent = generateJMX(domain, protocol, path, method, requestBody, name);
                writer.write(jmxContent);
                writer.write("\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
            throw e; // Rethrow the exception to propagate it further
        }
    }

    /**
     * Generates JMX content for an HTTP sampler based on the provided parameters.
     *
     * @param domain      The domain of the request.
     * @param protocol    The protocol of the request.
     * @param path        The path of the request.
     * @param method      The HTTP method of the request.
     * @param requestBody The body of the request.
     * @param requestName The name of the request.
     * @return A string containing the generated JMX content.
     * @throws IOException If an I/O error occurs.
     */
    private static String generateJMX(String domain, String protocol, String path, String method, String requestBody, String requestName) throws IOException {
        StringBuilder jmxBuilder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(HTTP_SAMPLER_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.replace("{DOMAIN}", domain)
                        .replace("{PROTOCOL}", protocol)
                        .replace("{PATH}", escapeXml(path))
                        .replace("{METHOD}", method)
                        .replace("{REQUEST_NAME}", requestName);

                if (line.contains("<collectionProp name=\"Arguments.arguments\"/>")) {
                    if (method.equalsIgnoreCase("POST") || method.equalsIgnoreCase("PUT") || method.equalsIgnoreCase("PATCH")) {
                        jmxBuilder.append(loadHttpSamplerPostBodyTemplate().replace("{REQUEST_BODY}", escapeXml(requestBody))).append("\n");
                    } else {
                        jmxBuilder.append("        <collectionProp name=\"Arguments.arguments\"/>\n");
                    }
                } else {
                    jmxBuilder.append(line).append("\n");
                }
            }
        }
        return jmxBuilder.toString();
    }

    /**
     * Loads the HTTP sampler post body template from the file.
     *
     * @return A string containing the loaded template.
     * @throws IOException If an I/O error occurs.
     */
    private static String loadHttpSamplerPostBodyTemplate() throws IOException {
        StringBuilder template = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(HTTP_SAMPLER_POST_BODY_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                template.append(line).append("\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
            throw e; // Rethrow the exception to propagate it further
        }
        return template.toString();
    }

    /**
     * Escapes special characters in a string to prevent XML parsing errors.
     *
     * @param input The input string.
     * @return The escaped string.
     */
    private static String escapeXml(String input) {
        return input.replaceAll("&", "&amp;")
                .replaceAll("<", "&lt;")
                .replaceAll(">", "&gt;")
                .replaceAll("'", "&apos;")
                .replaceAll("\"", "&quot;");
    }

    /**
     * Appends the contents of a file to the given writer.
     *
     * @param writer   The BufferedWriter to write the contents.
     * @param fileName The name of the file to read from.
     * @throws IOException If an I/O error occurs.
     */
    public static void appendFileContents(BufferedWriter writer, String fileName) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                writer.write(line);
                writer.write("\n");
            }
        }
    }

    // Constant for the HTTP sampler post body template file
    private static final String HTTP_SAMPLER_POST_BODY_FILE = "src/test/resources/JmeterXmlFiles/httpsamplerpostbody.xml";
    private static final String HEADER_FILE = "src/test/resources/JmeterXmlFiles/header.xml";
    private static final String TEST_PLAN_FILE = "src/test/resources/JmeterXmlFiles/testplan.xml";
    private static final String THREAD_GROUP_FILE = "src/test/resources/JmeterXmlFiles/threadgroup.xml";
    private static final String HTTP_SAMPLER_FILE = "src/test/resources/JmeterXmlFiles/httpsampler.xml";
    private static final String RESULT_COLLECTOR_FILE = "src/test/resources/JmeterXmlFiles/resultcollector.xml";
    private static final String FOOTER_FILE = "src/test/resources/JmeterXmlFiles/footer.xml";


}
