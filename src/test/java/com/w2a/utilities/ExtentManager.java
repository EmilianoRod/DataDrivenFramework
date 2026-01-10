package com.w2a.utilities;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import java.io.IOException;
import java.nio.file.Path;

public class ExtentManager {

    private static ExtentReports extent;

    public static synchronized ExtentReports getInstance() throws IOException {

        if (extent == null) {

            String reportPath = Path.of(
                    System.getProperty("user.dir"),
                    "target",
                    "surefire-reports",
                    "extent",
                    "extent.html"
            ).toString();

            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);

            // ✅ Load XML config
            spark.loadXMLConfig(
                    Path.of(
                            System.getProperty("user.dir"),
                            "src",
                            "test",
                            "resources",
                            "extentconfig",
                            "ReportConfig.xml"
                    ).toFile()
            );

            extent = new ExtentReports();
            extent.attachReporter(spark);

            extent.setSystemInfo("Framework", "DataDrivenFramework");
            extent.setSystemInfo("Author", "Emiliano");
            extent.setSystemInfo("Java", System.getProperty("java.version"));
            extent.setSystemInfo("OS", System.getProperty("os.name"));
        }

        return extent;
    }
}
