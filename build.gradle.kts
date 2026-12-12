plugins {
    java
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation("io.appium:java-client:11.1.0")
    testImplementation("org.seleniumhq.selenium:selenium-support:4.55.0")
    testImplementation("org.testng:testng:7.11.0")
    testImplementation("org.assertj:assertj-core:3.27.7")
    testImplementation("org.slf4j:slf4j-simple:2.0.20")
}

/*
 * The app and simulator come from Gradle properties, for example:
 *   ./gradlew test -PappPath=/path/PocketStore.app -Pudid=<simulator udid> -PdeviceName="iPhone 17" -PplatformVersion=26.1
 * See .github/workflows/ios.yml for how CI builds the app and picks a simulator.
 */
val forwarded = listOf("appiumUrl", "appPath", "udid", "deviceName", "platformVersion", "retries")

tasks.test {
    useTestNG {
        suites("src/test/resources/testng.xml")
        useDefaultListeners = false
    }
    forwarded.forEach { key -> findProperty(key)?.let { systemProperty(key, it) } }
    outputs.upToDateWhen { false }
    testLogging {
        events("passed", "skipped", "failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}
