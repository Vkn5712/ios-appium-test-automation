package com.vknair.ios.tests;

import com.vknair.ios.screens.CatalogScreen;
import com.vknair.ios.screens.LoginScreen;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class LoginTests extends BaseTest {

    @Override
    protected List<String> launchArguments() {
        return List.of("-uiTesting");
    }

    @Test(description = "A valid shopper signs in and lands on the catalogue with an empty bag")
    public void validUserSignsIn() {
        CatalogScreen catalog = new LoginScreen().signInAs("shopper");

        assertThat(catalog.productIds()).isNotEmpty();
        assertThat(catalog.bagCount()).isZero();
    }

    @DataProvider
    public Object[][] refusedSignIns() {
        return new Object[][]{
                {"empty fields", "", "", "Enter your username and password."},
                {"wrong password", "shopper", "wrong-password", "Incorrect username or password."},
                {"unknown user", "nobody", LoginScreen.PASSWORD, "Incorrect username or password."},
                {"locked account", "locked", LoginScreen.PASSWORD, "This account is locked. Contact support."},
        };
    }

    @Test(dataProvider = "refusedSignIns", description = "Refused sign-ins explain why and stay on the login screen")
    public void refusedSignInShowsReason(String scenario, String username, String password, String expectedError) {
        LoginScreen login = new LoginScreen().submit(username, password);

        assertThat(login.error()).as(scenario).isEqualTo(expectedError);
        assertThat(login.isShown()).isTrue();
    }

    @Test(description = "Signing out returns to the login screen")
    public void userCanSignOut() {
        LoginScreen login = new LoginScreen().signInAs("shopper").signOut();

        assertThat(login.isShown()).isTrue();
    }
}
