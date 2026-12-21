package com.claims.automation.tests;

import com.claims.automation.pages.LoginPage;
import com.claims.automation.pages.ClaimsDashboardPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {
    @Test
    public void claimsProcessorCanSignIn() {
        LoginPage loginPage = new LoginPage(driver());
        loginPage.loginAsProcessor("processor", "Claims123");

        Assert.assertTrue(new ClaimsDashboardPage(driver()).isDashboardDisplayed(),
                "Successful login should open the claims dashboard.");
    }

    @Test
    public void invalidCredentialsShowValidationError() {
        LoginPage loginPage = new LoginPage(driver());
        loginPage.loginAsProcessor("invalid-user", "wrong-password");

        Assert.assertEquals(loginPage.getErrorMessage(), "Invalid username, password, or role.");
        Assert.assertTrue(loginPage.isLoginFormVisible(), "User should remain on the login page.");
    }
}
