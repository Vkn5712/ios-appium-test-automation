package com.vknair.ios.support;

import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import org.openqa.selenium.ScreenOrientation;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * One Appium session for the whole run. Starting a session builds and launches
 * WebDriverAgent, which takes minutes, so tests relaunch the app instead of the session.
 */
public final class Driver {

    private static IOSDriver driver;

    private Driver() {
    }

    public static synchronized IOSDriver get() {
        if (driver == null) {
            driver = start();
        }
        return driver;
    }

    private static IOSDriver start() {
        XCUITestOptions options = new XCUITestOptions()
                .setApp(Settings.require("appPath"))
                .setUdid(Settings.require("udid"))
                .setDeviceName(Settings.get("deviceName", "iPhone"))
                .setNewCommandTimeout(Duration.ofMinutes(5))
                .setWdaLaunchTimeout(Duration.ofMinutes(10))
                .setWdaConnectionTimeout(Duration.ofMinutes(10));
        String version = Settings.get("platformVersion", null);
        if (version != null) {
            options.setPlatformVersion(version);
        }
        // Show the software keyboard, as a real user would see it.
        options.setCapability("appium:connectHardwareKeyboard", false);
        options.setCapability("appium:processArguments", Map.of("args", List.of("-uiTesting")));

        try {
            URI server = URI.create(Settings.get("appiumUrl", "http://127.0.0.1:4723"));
            return new IOSDriver(server.toURL(), options);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Bad Appium URL", e);
        }
    }

    /** Restarts the app with the given launch arguments, so every test starts from a clean state. */
    public static void relaunch(List<String> launchArguments) {
        IOSDriver d = get();
        if (d.getOrientation() != ScreenOrientation.PORTRAIT) {
            d.rotate(ScreenOrientation.PORTRAIT);
        }
        d.terminateApp(Settings.BUNDLE_ID);
        d.executeScript("mobile: launchApp", Map.of("bundleId", Settings.BUNDLE_ID, "arguments", launchArguments));
    }

    public static synchronized void quit() {
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                driver = null;
            }
        }
    }
}
