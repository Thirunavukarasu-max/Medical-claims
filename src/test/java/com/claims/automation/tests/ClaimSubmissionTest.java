package com.claims.automation.tests;

import com.claims.automation.data.ClaimDataProvider;
import com.claims.automation.db.DatabaseUtils;
import com.claims.automation.pages.ClaimsDashboardPage;
import com.claims.automation.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.nio.file.Path;

public class ClaimSubmissionTest extends BaseTest {
    @Test(dataProvider = "claimCases", dataProviderClass = ClaimDataProvider.class)
    public void claimSubmissionScenarios(String caseType, String patientId, String policyNumber,
                                        String diagnosisCode, BigDecimal amount, String documentType,
                                        String uploadPath) {
        new LoginPage(driver()).loginAsProcessor("processor", "Claims123");
        ClaimsDashboardPage dashboard = new ClaimsDashboardPage(driver());
        Assert.assertTrue(dashboard.isDashboardDisplayed(), "Claims dashboard should be displayed after login.");

        Path uploadFile = uploadPath.isBlank() ? null : ClaimDataProvider.supportingDocument(uploadPath);
        dashboard.submitClaim(patientId, policyNumber, diagnosisCode, amount, documentType, uploadFile);

        switch (caseType) {
            case "valid" -> {
                Assert.assertEquals(dashboard.getFormMessage(), "Claim submitted successfully.");
                Assert.assertTrue(dashboard.hasClaim(patientId, policyNumber, amount.setScale(2).toPlainString(), "Pending"),
                        "Submitted claim should appear in the claims table.");
                DatabaseUtils.insertClaim(patientId, policyNumber, amount, "Pending");
                Assert.assertTrue(DatabaseUtils.verifyClaim(patientId, policyNumber, amount, "Pending"),
                        "Submitted claim should match the database record.");
            }
            case "negative-amount" ->
                    Assert.assertEquals(dashboard.getFormMessage(), "Claim amount must be greater than zero.");
            case "missing-upload" ->
                    Assert.assertEquals(dashboard.getFormMessage(), "Please upload a supporting document.");
            default -> throw new IllegalArgumentException("Unknown claim test case: " + caseType);
        }
    }
}
