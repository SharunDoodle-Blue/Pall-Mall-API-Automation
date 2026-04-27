package com.framework.utils;

import com.aventstack.extentreports.*;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.text.SimpleDateFormat;
import java.util.Date;

public class ExtentReportManager {

    private static ExtentReports extentReports;

    public synchronized static ExtentReports getReportInstance() {

        if (extentReports == null) {

            // 🔥 Dynamic report name (NO overwrite)
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String reportPath = System.getProperty("user.dir") + "/target/Test_Report_" + timestamp + ".html";

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);

            // ================= REPORT UI CONFIG =================
            sparkReporter.config().setDocumentTitle("API Automation Report");
            sparkReporter.config().setReportName("Core Framework Results");
            sparkReporter.config().setTheme(Theme.DARK);

            // Optional UI improvements
            sparkReporter.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");

            // ================= EXTENT INSTANCE =================
            extentReports = new ExtentReports();
            extentReports.attachReporter(sparkReporter);

            // ================= SYSTEM INFO =================
            extentReports.setSystemInfo("Framework", "RestAssured + Cucumber");
            extentReports.setSystemInfo("Environment", System.getProperty("env", "QA"));
            extentReports.setSystemInfo("OS", System.getProperty("os.name"));
            extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));
            extentReports.setSystemInfo("User", System.getProperty("user.name"));

            // 🔥 OPTIONAL: Build/CI info
            extentReports.setSystemInfo("Build", System.getProperty("buildNumber", "Local"));
        }

        return extentReports;
    }
}