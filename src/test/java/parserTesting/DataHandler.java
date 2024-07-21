
        package parserTesting;

        import com.google.gson.Gson;
        import com.google.gson.JsonObject;

        import java.io.*;
        import java.util.HashMap;

        public class DataHandler {
            private final HashMap<String, Object> dataMap;
            private final String filePath;

            public DataHandler(String filePath) {
                System.out.println("DataHandler: Initializing with file path: " + filePath);
                this.filePath = filePath;
                this.dataMap = loadDataFromFile();
            }

            private HashMap<String, Object> loadDataFromFile() {
                System.out.println("DataHandler: Loading data from file...");
                try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
                    return new Gson().fromJson(reader, HashMap.class);
                } catch (FileNotFoundException e) {
                    System.out.println("DataHandler: File not found: " + filePath);
                } catch (IOException e) {
                    System.out.println("DataHandler: Error reading file: " + e.getMessage());
                }
                return new HashMap<>();
            }

            private synchronized void saveDataToFile() {
                System.out.println("DataHandler: Saving data to file...");
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
                    new Gson().toJson(dataMap, writer);
                } catch (IOException e) {
                    System.out.println("DataHandler: Error writing to file: " + e.getMessage());
                }
            }

            public synchronized void addToFile(String key, Object value) {
                System.out.println("DataHandler: Adding data to map - Key: " + key + ", Value: " + value);
                if (value instanceof String && isJsonString((String) value)) {
                    // Check if the value is a valid JSON string
                    String jsonString = (String) value;
                    // Remove escape characters \n and \r
                    jsonString = jsonString.replaceAll("\\\\[rn]", "");
                    JsonObject json = new Gson().fromJson(jsonString, JsonObject.class);
                    // Store the JSON object
                    dataMap.put(key, json);
                } else {
                    dataMap.put(key, value);
                }
                saveDataToFile();
            }


            private boolean isJsonString(String value) {
                try {
                    new Gson().fromJson(value, Object.class);
                    return true;
                } catch (Exception e) {
                    return false;
                }
            }

            // You can add more methods as needed to manipulate the dataMap
        }