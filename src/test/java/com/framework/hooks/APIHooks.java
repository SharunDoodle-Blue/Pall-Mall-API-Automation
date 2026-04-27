package com.framework.hooks;

import io.cucumber.java.*;
import com.aventstack.extentreports.*;
import com.framework.utils.*;

public class APIHooks {

    public static ExtentReports extent = ExtentReportManager.getReportInstance();
    public static ThreadLocal<ExtentTest> test = new ThreadLocal<>();

    // ================= BEFORE =================
    @Before
    public void beforeScenario(Scenario scenario) {

        ExtentTest extentTest = extent.createTest(scenario.getName());
        test.set(extentTest);

        scenario.getSourceTagNames()
                .forEach(tag -> test.get().assignCategory(tag.replace("@", "")));

        ExecutionSummary.total.incrementAndGet();

        test.get().info("🚀 STARTED: " + scenario.getName());
    }

    // ================= AFTER =================
    @After
    public void afterScenario(Scenario scenario) {

        logFullApiDetails(scenario);

        if (scenario.isFailed()) {
            ExecutionSummary.failed.incrementAndGet();
            test.get().fail("❌ SCENARIO FAILED");
        } else {
            ExecutionSummary.passed.incrementAndGet();
            test.get().pass("✅ SCENARIO PASSED");
        }

        test.remove();
        APIContext.clear();
        ScenarioContext.clear();
    }

    // ================= AFTER ALL =================
    @AfterAll
    public static void afterAll() {

        int total = ExecutionSummary.total.get();
        int passed = ExecutionSummary.passed.get();
        int failed = ExecutionSummary.failed.get();
        int sla = ExecutionSummary.slaBreached.get();

        double passPercent = total == 0 ? 0 : (passed * 100.0) / total;

        extent.createTest("📊 EXECUTION SUMMARY")
                .info("Total: " + total)
                .info("Passed: " + passed)
                .info("Failed: " + failed)
                .info("Pass %: " + String.format("%.2f", passPercent) + "%")
                .info("SLA Breaches: " + sla);

        extent.flush();
    }

    // ================= FULL LOG =================
    private void logFullApiDetails(Scenario scenario) {

        ExtentTest overview = test.get().createNode("📊 OVERVIEW");
        ExtentTest details = test.get().createNode("📄 DETAILED VIEW");

        boolean isFailed = scenario.isFailed();

        // ================= OVERVIEW =================

        overview.info("🧪 <b>Scenario:</b> " + scenario.getName());

        if (isFailed) {
            overview.fail("❌ <b>FINAL STATUS:</b> FAILED");
        } else {
            overview.pass("✅ <b>FINAL STATUS:</b> PASSED");
        }

        // 🔥 STATUS CODE (FIXED)
        if (isFailed) {
            overview.fail("📌 <b>Status Code:</b> " + APIContext.getStatusCode());
        } else {
            overview.pass("📌 <b>Status Code:</b> " + APIContext.getStatusCode());
        }

        // 🔥 RESPONSE TIME
        Long time = APIContext.getResponseTime();
        String url = APIContext.getUrl();

        overview.info("⏱ <b>Response Time:</b> " + time + " ms");

        // 🔥 SLA CHECK (ENABLED)
        if (time != null && url != null) {

            long sla = PerformanceConfig.getSLA(extractEndpoint(url));

            if (time > sla) {
                ExecutionSummary.slaBreached.incrementAndGet();
                overview.warning("⚠️ <b>SLA BREACHED:</b> " + time + " ms > " + sla + " ms");

                if (PerformanceConfig.STRICT_MODE) {
                    throw new AssertionError("SLA BREACHED → " + time + " ms");
                }

            } else {
                overview.pass("🎯 <b>SLA MET:</b> " + time + " ms");
            }
        }

        // ================= DETAILED =================

        // 🔹 REQUEST
        ExtentTest requestNode = details.createNode("📤 REQUEST");

        requestNode.info("➡️ <b>Method:</b> " + safe(APIContext.getMethod()));
        requestNode.info("🌐 <b>URL:</b> " + safe(APIContext.getUrl()));
        requestNode.info("📑 <b>Headers:</b>\n<pre>" + safe(APIContext.getHeaders()) + "</pre>");
        requestNode.info("📦 <b>Body:</b>\n<pre>" + safe(APIContext.getRequestBody()) + "</pre>");

        // 🔹 RESPONSE
        ExtentTest responseNode = details.createNode("📥 RESPONSE");

        String response = APIContext.getResponseBody();

        if (isFailed) {

            responseNode.fail("<pre>" + safe(response) + "</pre>");

            String expected = ScenarioContext.getExpectedError();

            String rootCause = FailureAnalyzer.analyze(response, expected);

            responseNode.fail("🚨 <b>ROOT CAUSE:</b><br>" + rootCause);

        } else {
            responseNode.pass("<pre>" + safe(response) + "</pre>");
        }

        // 🔹 CURL
        ExtentTest curlNode = details.createNode("🔁 CURL");

        curlNode.info("📎 <b>Reproduce Request:</b>\n<pre>" + CurlUtil.generateCurl() + "</pre>");
    }

    // ================= HELPER =================
    private String extractEndpoint(String url) {
        try {
            return url.substring(url.indexOf("/api"));
        } catch (Exception e) {
            return url;
        }
    }

    private String safe(Object value) {
        return value != null ? String.valueOf(value) : "N/A";
    }
}