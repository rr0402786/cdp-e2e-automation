package reporting;

import org.testng.IExecutionListener;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EmailReportListener implements ITestListener, IExecutionListener {

    private int passed;
    private int failed;
    private int skipped;

    @Override
    public synchronized void onTestSuccess(ITestResult result) {
        passed++;
    }

    @Override
    public synchronized void onTestFailure(ITestResult result) {
        failed++;
    }

    @Override
    public synchronized void onTestSkipped(ITestResult result) {
        skipped++;
    }

    @Override
    public void onExecutionFinish() {
        File testngIndex = new File("test-output/index.html");
        File cucumberReport = new File("target/cucumber-report.html");
        File emailable = new File("test-output/emailable-report.html");

        String body = "<h3>Automation Execution Completed</h3>"
                + "<p>Passed: " + passed + "</p>"
                + "<p>Failed: " + failed + "</p>"
                + "<p>Skipped: " + skipped + "</p>"
                + "<p>TestNG Report: " + testngIndex.getAbsolutePath() + "</p>"
                + "<p>Cucumber Report: " + cucumberReport.getAbsolutePath() + "</p>"
                + "<p>Completed At: " + LocalDateTime.now() + "</p>";

        List<File> attachments = new ArrayList<>();
        if (emailable.exists() && emailable.isFile()) {
            attachments.add(emailable);
        }
        if (cucumberReport.exists() && cucumberReport.isFile()) {
            attachments.add(cucumberReport);
        }

        try {
            EmailSender.send(
                    "[E2E] Test Run Completed - " + LocalDateTime.now(),
                    body,
                    attachments
            );
            System.out.println("Email report sent successfully.");
        } catch (Exception e) {
            // Do not fail the test execution because email failed.
            System.err.println("Email report failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Keep these empty overrides for compatibility and future extension.
    @Override
    public void onStart(ITestContext context) { }

    @Override
    public void onFinish(ITestContext context) { }

    @Override
    public void onTestStart(ITestResult result) { }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) { }

    @Override
    public void onTestFailedWithTimeout(ITestResult result) {
        failed++;
    }
}