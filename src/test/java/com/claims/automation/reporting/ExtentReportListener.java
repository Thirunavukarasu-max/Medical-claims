package com.claims.automation.reporting;

import org.testng.ITestContext;
import org.testng.ITestListener;

public class ExtentReportListener implements ITestListener {
    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.getReports().flush();
    }
}
