package com.claims.automation.reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

public final class ExtentManager {
    private static final ExtentReports REPORTS = createReports();
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    private ExtentManager() {
    }

    private static ExtentReports createReports() {
        try {
            Path reportPath = Path.of("target", "extent-reports", "claims-portal-report.html");
            Files.createDirectories(reportPath.getParent());
            ExtentReports reports = new ExtentReports();
            reports.attachReporter(new ExtentSparkReporter(reportPath.toString()));
            reports.setSystemInfo("Application", "Medical Claims Adjudication Portal");
            reports.setSystemInfo("Framework", "Selenium / TestNG");
            return reports;
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to initialize the ExtentReports output.", exception);
        }
    }

    public static ExtentReports getReports() {
        return REPORTS;
    }

    public static void startTest(String name) {
        CURRENT_TEST.set(REPORTS.createTest(name));
    }

    public static ExtentTest getTest() {
        ExtentTest test = CURRENT_TEST.get();
        if (test == null) {
            throw new IllegalStateException("No Extent test is active on this thread.");
        }
        return test;
    }

    public static void clearTest() {
        CURRENT_TEST.remove();
    }
}
