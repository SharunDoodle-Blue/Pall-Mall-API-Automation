package com.framework.driver;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;

import java.util.Properties;

public class DriverFactory {

    public WebDriver driver;

    // ThreadLocal used to enable parallel execution safely
    public static ThreadLocal<WebDriver> tlDriver = new ThreadLocal<>();

    /**
     * Initializes the WebDriver based on the given browser and optional driverPath.
     *
     * @param browser    The browser (chrome, firefox, edge)
     * @param properties The loaded config.properties (used to pick up chromedriverPath if set)
     * @return WebDriver instance stored in ThreadLocal
     */
    public WebDriver init_driver(String browser, Properties properties) {
        System.out.println("Browser value is: " + browser);
        String projectDir = System.getProperty("user.dir");

        if (browser.equalsIgnoreCase("chrome")) {
            String driverPath = properties.getProperty("chromedriverPath", "").trim();
            if (!driverPath.isEmpty()) {
                // Determine if path is relative or absolute
                String finalPath = driverPath;
                if (!new java.io.File(driverPath).isAbsolute()) {
                    finalPath = projectDir + java.io.File.separator + driverPath;
                }
                System.out.println("Using custom chromedriver path: " + finalPath);
                System.setProperty("webdriver.chrome.driver", finalPath);
            } else {
                WebDriverManager.chromedriver().setup();
            }
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--remote-allow-origins=*");
            tlDriver.set(new ChromeDriver(options));

        } else if (browser.equalsIgnoreCase("firefox")) {
            WebDriverManager.firefoxdriver().setup();
            tlDriver.set(new FirefoxDriver());

        } else if (browser.equalsIgnoreCase("edge")) {
            String driverPath = properties.getProperty("edgedriverPath", "").trim();
            if (!driverPath.isEmpty()) {
                String finalPath = driverPath;
                if (!new java.io.File(driverPath).isAbsolute()) {
                    finalPath = projectDir + java.io.File.separator + driverPath;
                }
                System.out.println("Using custom edgedriver path: " + finalPath);
                System.setProperty("webdriver.edge.driver", finalPath);
            } else {
                WebDriverManager.edgedriver().setup();
            }
            tlDriver.set(new EdgeDriver());

        } else {
            throw new IllegalArgumentException("Unsupported browser: " + browser + ". Use chrome, firefox, or edge.");
        }

        getDriver().manage().deleteAllCookies();
        getDriver().manage().window().maximize();
        return getDriver();
    }

    // Overloaded - kept for backward compatibility (uses WDM only)
    public WebDriver init_driver(String browser) {
        return init_driver(browser, new Properties());
    }

    /**
     * Returns the WebDriver from ThreadLocal (thread-safe).
     */
    public static synchronized WebDriver getDriver() {
        return tlDriver.get();
    }
}

