package com.claims.automation.tests;

import com.claims.automation.db.DatabaseUtils;
import com.claims.automation.driver.DriverFactory;
import com.claims.automation.reporting.ExtentManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

import java.lang.reflect.Method;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public abstract class BaseTest {
    @BeforeSuite(alwaysRun = true)
    public void initializeDatabase() {
        DatabaseUtils.initialize();
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp(Method testMethod) {
        ExtentManager.startTest(testMethod.getDeclaringClass().getSimpleName() + "." + testMethod.getName());
        DriverFactory.createDriver();
        var loginPage = getClass().getClassLoader().getResource("mock-portal/login.html");
        if (loginPage == null) {
            throw new IllegalStateException("Mock portal login page was not found on the test classpath.");
        }
        DriverFactory.getDriver().get(loginPage.toExternalForm());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        try {
            if (result.isSuccess()) {
                ExtentManager.getTest().pass("Test passed");
            } else if (result.getStatus() == ITestResult.SKIP) {
                ExtentManager.getTest().skip(result.getThrowable());
            } else {
                ExtentManager.getTest().fail(result.getThrowable());
                WebDriver currentDriver = DriverFactory.getDriverOrNull();
                if (currentDriver instanceof TakesScreenshot screenshotDriver) {
                    Path screenshotPath = saveFailureScreenshot(screenshotDriver, result.getMethod().getMethodName());
                    if (screenshotPath != null) {
                        ExtentManager.getTest().addScreenCaptureFromPath(screenshotPath.toAbsolutePath().toString());
                    }
                }
            }
        } finally {
            DriverFactory.quitDriver();
            ExtentManager.clearTest();
        }
    }

    protected WebDriver driver() {
        return DriverFactory.getDriver();
    }

    private Path saveFailureScreenshot(TakesScreenshot screenshotDriver, String testName) {
        try {
            Path screenshotDirectory = Path.of("target", "screenshots");
            Files.createDirectories(screenshotDirectory);
            Path screenshotPath = screenshotDirectory.resolve(testName + "-" + System.nanoTime() + ".png");
            Files.write(screenshotPath, screenshotDriver.getScreenshotAs(OutputType.BYTES));
            return screenshotPath;
        } catch (IOException exception) {
            System.err.println("Could not save failure screenshot for " + testName + ": " + exception.getMessage());
            return null;
        }
    }
}
