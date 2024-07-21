package ExcelConversion;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.Gson;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Iterator;

public class ExcelParser {

    public static void main(String[] args) {
        runToParseExcel();
    }

    private static void runToParseExcel() {
        String excelFilePath = "src/test/resources/ExcelSample/sample.xlsx";
        JsonArray excelDataArray = new JsonArray();

        try (FileInputStream excelFile = new FileInputStream(excelFilePath);
             Workbook workbook = new XSSFWorkbook(excelFile)) {

            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.iterator();

            // Assuming the first row is the header
            Row headerRow = rowIterator.next();
            Iterator<Cell> headerCellIterator = headerRow.cellIterator();
            String[] headers = new String[headerRow.getPhysicalNumberOfCells()];
            int headerIndex = 0;
            while (headerCellIterator.hasNext()) {
                headers[headerIndex++] = headerCellIterator.next().getStringCellValue();
            }

            while (rowIterator.hasNext()) {
                Row currentRow = rowIterator.next();
                JsonObject rowData = new JsonObject();
                for (int i = 0; i < headers.length; i++) {
                    Cell cell = currentRow.getCell(i);
                    if (cell != null) {
                        switch (cell.getCellType()) {
                            case STRING:
                                rowData.addProperty(headers[i], cell.getStringCellValue());
                                break;
                            case NUMERIC:
                                if (DateUtil.isCellDateFormatted(cell)) {
                                    rowData.addProperty(headers[i], cell.getDateCellValue().toString());
                                } else {
                                    rowData.addProperty(headers[i], cell.getNumericCellValue());
                                }
                                break;
                            case BOOLEAN:
                                rowData.addProperty(headers[i], cell.getBooleanCellValue());
                                break;
                            case FORMULA:
                                rowData.addProperty(headers[i], cell.getCellFormula());
                                break;
                            default:
                                rowData.addProperty(headers[i], "");
                        }
                    } else {
                        rowData.addProperty(headers[i], "");
                    }
                }
                excelDataArray.add(rowData);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        writeJsonToFile(excelDataArray, "src/test/java/ExcelConversion/ExcelOutput.json");
    }

    private static void writeJsonToFile(JsonArray data, String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            new Gson().toJson(data, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}