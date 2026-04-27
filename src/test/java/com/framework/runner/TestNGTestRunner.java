package com.framework.runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.DataProvider;

@CucumberOptions(features = { "src/test/resources/features" }, glue = { "com.framework.stepdefinitions",
        "com.framework.hooks" }, plugin = { "pretty",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:",
                "timeline:test-output-thread/"
        }, tags = "@signup", monochrome = true)
public class TestNGTestRunner extends AbstractTestNGCucumberTests {

    @BeforeSuite
    public void setUpReporting() {
        // Get tags from command line or default to "AllTests"
        String tags = System.getProperty("cucumber.filter.tags", "AllTests");

        // Clean tags to be folder-friendly (e.g., @Smoke ,@Sanity or @Regression)
        String cleanTags = tags.replaceAll("@", "").replaceAll(" ", "_");

        // Set basefolder.name dynamically for the Extent adapter
        // The datetime pattern from extent.properties will be appended to this
        System.setProperty("basefolder.name", "test-output/Reports/" + cleanTags + "_");
    }

    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
