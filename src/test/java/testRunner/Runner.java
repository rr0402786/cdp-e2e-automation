
package testRunner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import report.XrayUploadXMLReporter;

@Listeners(XrayUploadXMLReporter.class)
@CucumberOptions(
  plugin = {
    "pretty",
    "json:target/cucumber-report.json",
    "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:",
    "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
  },
  features = "src/test/resources/features",
  glue = {"stepDefs", "cucumberUtilities.hooks" },
  monochrome = true,
  //to run more than one tag use "or" between tags e.g. "@regression or @smoke"
  tags = "@runAllTests"
)

public class Runner extends AbstractTestNGCucumberTests {

  @Override
  @DataProvider(parallel = false)
  public Object[][] scenarios() {
    return super.scenarios();
  }
}
