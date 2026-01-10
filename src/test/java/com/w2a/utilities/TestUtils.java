package com.w2a.utilities;

import com.w2a.base.TestBase;
import org.testng.annotations.DataProvider;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.Hashtable;

public class TestUtils extends TestBase {


    public TestUtils() throws IOException {
    }


//    @DataProvider(name="dp")
//    public Object[][] getData(Method method) {
//
//        String sheetName = method.getName();
//        int rows = excelReader.getRowCount(sheetName);
//        int cols = excelReader.getColumnCount(sheetName);
//
//        Object[][] data = new Object[rows - 1][1];
//
//        for (int rowNum = 2; rowNum <= rows; rowNum++) {
//            for (int colNum = 0; colNum < cols; colNum++) {
//                data[rowNum - 2][colNum] = excelReader.getCellData(sheetName, colNum, rowNum);
//            }
//        }
//        return data;
//    }


    @DataProvider(name = "dp")
    public Object[][] getData(Method method) {

        String sheetName = method.getName();
        int rows = excelReader.getRowCount(sheetName);
        int cols = excelReader.getColumnCount(sheetName);

        if (rows <= 1) {
            throw new RuntimeException("No data found in sheet: " + sheetName);
        }
        if (cols <= 0) {
            throw new RuntimeException("No columns found in sheet: " + sheetName);
        }

        Object[][] data = new Object[rows - 1][1];

        // rows: 1 = header, 2..rows = data
        for (int rowNum = 2; rowNum <= rows; rowNum++) {
            Hashtable<String, String> table = new Hashtable<>();

            // ✅ 0-based column indexes: 0..cols-1
            for (int colNum = 0; colNum < cols; colNum++) {

                String rawHeader = excelReader.getCellData(sheetName, colNum, 1);
                String rawValue  = excelReader.getCellData(sheetName, colNum, rowNum);

                String key = normalizeHeader(rawHeader);

                // Keep empty string if the cell is empty; but never null
                String value = (rawValue == null) ? "" : rawValue.trim();

                if (!key.isEmpty()) {
                    table.put(key, value);
                }
            }

            data[rowNum - 2][0] = table;
        }

        return data;
    }

    private String normalizeHeader(String s) {
        if (s == null) return "";

        // Convert NBSP to normal space, trim, lowercase,
        // then remove ALL whitespace to avoid "first name" vs "firstname" issues.
        return s.replace('\u00A0', ' ')
                .trim()
                .toLowerCase()
                .replaceAll("\\s+", "");
    }




    public static boolean isTestRunnable(String testName, ExcelReader excelReader) {
        String sheetName = "test_suite";

        // If DataProvider adds suffix like testName[...], keep only base name
        String baseName = testName;
        System.out.println("testName: " + testName);
        int bracket = testName.indexOf('[');
        if (bracket > 0) baseName = testName.substring(0, bracket);

        int rowCount = excelReader.getRowCount(sheetName);

        for (int rNum = 2; rNum <= rowCount; rNum++) {
            String testCase = excelReader.getCellData(sheetName, 0, rNum).trim();
            System.out.println("testCase: " + testCase);
            if (testCase.equalsIgnoreCase(baseName)) {
                String runmode = excelReader.getCellData(sheetName, 1, rNum).trim();
                System.out.println("runmode: " + runmode);
                return runmode.equalsIgnoreCase("Y");
            }
        }

        // ✅ If not listed, RUN by default (prevents skipping everything)
        return true;
    }





}
