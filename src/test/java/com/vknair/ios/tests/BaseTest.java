package com.vknair.ios.tests;

import com.vknair.ios.screens.CatalogScreen;
import com.vknair.ios.support.Driver;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;

import java.util.List;

/** Restarts the app before every test, so no test depends on another's leftovers. */
public abstract class BaseTest {

    /** -uiTesting turns off animations; -uiTestingSignedIn skips the login screen. */
    protected List<String> launchArguments() {
        return List.of("-uiTesting", "-uiTestingSignedIn");
    }

    @BeforeMethod(alwaysRun = true)
    public void relaunchApp() {
        Driver.relaunch(launchArguments());
    }

    @AfterSuite(alwaysRun = true)
    public void endSession() {
        Driver.quit();
    }

    protected CatalogScreen catalog() {
        return new CatalogScreen();
    }
}
