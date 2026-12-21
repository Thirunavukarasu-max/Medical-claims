package com.claims.automation.pages;

import com.claims.automation.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Duration;

public class ClaimsDashboardPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final By patientIdInput = By.id("patient-id");
    private final By policyNumberInput = By.id("policy-number");
    private final By diagnosisCodeInput = By.id("diagnosis-code");
    private final By claimAmountInput = By.id("claim-amount");
    private final By documentTypeSelect = By.id("document-type");
    private final By supportingDocumentInput = By.id("supporting-document");
    private final By submitButton = By.id("submit-claim");
    private final By formMessage = By.id("form-message");
    private final By claimsTableRows = By.cssSelector("#claims-table-body tr");

    public ClaimsDashboardPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicit.wait.seconds")));
    }

    public void submitClaim(String patientId, String policyNumber, String diagnosisCode,
                            BigDecimal amount, String documentType, Path uploadFile) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(patientIdInput)).sendKeys(patientId);
        driver.findElement(policyNumberInput).sendKeys(policyNumber);
        driver.findElement(diagnosisCodeInput).sendKeys(diagnosisCode);
        driver.findElement(claimAmountInput).sendKeys(amount.toPlainString());
        new Select(driver.findElement(documentTypeSelect)).selectByValue(documentType);
        if (uploadFile != null) {
            driver.findElement(supportingDocumentInput).sendKeys(uploadFile.toAbsolutePath().toString());
        }
        driver.findElement(submitButton).click();
    }

    public String getFormMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(formMessage)).getText();
    }

    public boolean hasClaim(String patientId, String policyNumber, String amount, String status) {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(claimsTableRows)).stream()
                .anyMatch(row -> {
                    String rowText = row.getText();
                    return rowText.contains(patientId)
                            && rowText.contains(policyNumber)
                            && rowText.contains(amount)
                            && rowText.contains(status);
                });
    }

    public boolean isDashboardDisplayed() {
        return wait.until(ExpectedConditions.titleIs("Claims Dashboard"));
    }
}
