package stepDefs;

import api.CustomerApiClient;
import api.CdpApiClient;

import com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter;
import io.cucumber.java.Before;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.restassured.response.Response;
import org.awaitility.core.ConditionTimeoutException;

import java.nio.file.Path;
import java.time.Duration;

import static org.awaitility.Awaitility.await;

import io.cucumber.java.Scenario;
import reporting.E2EReportHelper;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import validation.FieldComparison;
import validation.PartyReconciliationValidator;
import java.util.List;






public class CustomerPartySteps {

    private final CustomerApiClient customerApiClient =
            new CustomerApiClient();
    private final CdpApiClient cdpApiClient =
            new CdpApiClient();
    private Scenario scenario;
    private Response customerApiResponse;
    private Response cdpResponse;

    private String ocisPartyReference;
    private String cdpPartyId;

    private String customerRequestJson;


    private final StringBuilder cdpPollingHistory =
            new StringBuilder();

    private final PartyReconciliationValidator reconciliationValidator =
            new PartyReconciliationValidator();

    private List<FieldComparison> reconciliationResults;

    private boolean e2eSummaryAttached;

    @Before
    public void beforeScenario(Scenario scenario) {

        this.scenario = scenario;

        this.e2eSummaryAttached = false;

        this.cdpPollingHistory.setLength(0);
    }
    @Given("a valid Individual customer request is available")
    public void aValidIndividualCustomerRequestIsAvailable()
            throws Exception {

        Path payloadPath =
                Path.of(
                        "src/test/resources/payloads/valid-individual.json"
                );

        customerRequestJson =
                Files.readString(
                        payloadPath,
                        StandardCharsets.UTF_8
                );

        if (customerRequestJson.isBlank()) {
            throw new AssertionError(
                    "Customer request payload is empty"
            );
        }

        scenario.log(
                "Valid Individual customer request is available"
        );

        System.out.println(
                "GIVEN: Valid Individual customer request is available"
        );
    }


    @When("the Individual is created through Customer API")
    public void theIndividualIsCreatedThroughCustomerAPI()
            throws Exception {

        Path payload = Path.of(
                "src/test/resources/payloads/valid-individual.json"
        );

        customerApiResponse =
                customerApiClient.createIndividual(payload);

        System.out.println(
                "Customer API status: "
                        + customerApiResponse.statusCode()
        );

        scenario.log(
                "Customer API POST executed"
        );

        scenario.log(
                "Customer API HTTP status: "
                        + customerApiResponse.statusCode()
        );
    }


    @Then("an OCIS party reference should be returned")
    public void anOcisPartyReferenceShouldBeReturned() {

        if (customerApiResponse == null) {
            throw new AssertionError(
                    "Customer API response was not available"
            );
        }

        if (customerApiResponse.statusCode() < 200
                || customerApiResponse.statusCode() >= 300) {

            throw new AssertionError(
                    "Customer API request failed. HTTP status: "
                            + customerApiResponse.statusCode()
            );
        }

        ocisPartyReference =
                customerApiResponse.jsonPath().getString("id");

        scenario.log(
                "OCIS party reference returned: "
                        + ocisPartyReference
        );

        if (ocisPartyReference == null
                || ocisPartyReference.isBlank()) {

            throw new AssertionError(
                    "Customer API response did not contain id"
            );


        }

        System.out.println(
                "OCIS party reference: "
                        + ocisPartyReference
        );
    }
    @Then("the corresponding party should eventually be available in CDP")
    public void theCorrespondingPartyShouldEventuallyBeAvailableInCDP() {

        if (ocisPartyReference == null
                || ocisPartyReference.isBlank()) {

            throw new AssertionError(
                    "OCIS party reference is not available"
            );
        }

        try {

            await()
                    .alias(
                            "CDP propagation for OCIS reference "
                                    + ocisPartyReference
                    )

                    .pollDelay(Duration.ZERO)

                    .pollInterval(Duration.ofSeconds(5))

                    .atMost(Duration.ofSeconds(60))

                    .until(() -> {

                        Response response =
                                cdpApiClient.getParty(
                                        ocisPartyReference
                                );

                        int statusCode =
                                response.statusCode();

                        cdpPollingHistory
                                .append("CDP GET for OCIS reference ")
                                .append(ocisPartyReference)
                                .append(" -> HTTP ")
                                .append(statusCode)
                                .append(System.lineSeparator());

                        System.out.println(
                                "CDP polling for OCIS reference "
                                        + ocisPartyReference
                                        + " returned HTTP "
                                        + statusCode
                        );

                        /*
                         * Party has not propagated to CDP yet.
                         * Continue polling.
                         */
                        if (statusCode == 404) {
                            return false;
                        }

                        /*
                         * For the POC, any status other than
                         * HTTP 200 means the expected CDP
                         * record is not yet available.
                         */
                        if (statusCode != 200) {
                            return false;
                        }

                        String returnedPartyId =
                                response
                                        .jsonPath()
                                        .getString(
                                                "Data.Party.PartyId"
                                        );

                        if (returnedPartyId == null
                                || returnedPartyId.isBlank()) {

                            return false;
                        }

                        /*
                         * Store the successful CDP response.
                         * The next reconciliation step will
                         * use this same response.
                         */
                        cdpResponse = response;

                        cdpPartyId = returnedPartyId;

                        return true;
                    });

        } catch (ConditionTimeoutException exception) {

            throw new AssertionError(
                    "Party was not available in CDP within "
                            + "300 seconds. OCIS reference: "
                            + ocisPartyReference,
                    exception
            );
        }

        System.out.println(
                "CDP propagation successful"
        );

        System.out.println(
                "OCIS lookup reference: "
                        + ocisPartyReference
        );

        System.out.println(
                "CDP internal PartyId: "
                        + cdpPartyId
        );

        scenario.log(
                "CDP propagation successful"
        );

        scenario.log(
                "OCIS lookup reference: "
                        + ocisPartyReference
        );

        scenario.log(
                "CDP internal PartyId: "
                        + cdpPartyId
        );



    }

    @Then("the core customer attributes should match in CDP")
    public void theCoreCustomerAttributesShouldMatchInCDP() {

        if (cdpResponse == null) {

            throw new AssertionError(
                    "CDP response is not available "
                            + "for reconciliation"
            );
        }


        reconciliationResults =
                reconciliationValidator.reconcile(
                        customerRequestJson,
                        cdpResponse
                );


        StringBuilder failures =
                new StringBuilder();


        for (FieldComparison result
                : reconciliationResults) {

            String status =
                    result.matched()
                            ? "PASS"
                            : "FAIL";


            String message =
                    result.field()
                            + " | Source: "
                            + result.sourceValue()
                            + " | Rule: "
                            + result.rule()
                            + " | Expected CDP: "
                            + result.expectedValue()
                            + " | Actual CDP: "
                            + result.cdpValue()
                            + " | "
                            + status;


            System.out.println(message);

           // scenario.log(message);


            if (!result.matched()) {

                failures
                        .append(message)
                        .append(
                                System.lineSeparator()
                        );
            }
        }


        if (!failures.isEmpty()) {

            throw new AssertionError(
                    "CDP reconciliation failed:"
                            + System.lineSeparator()
                            + failures
            );
        }


        System.out.println(
                "Core customer reconciliation successful"
        );

        scenario.log(
                "Core customer reconciliation successful"
        );
        E2EReportHelper.attachE2ESummary(
                customerApiResponse.statusCode(),
                ocisPartyReference,
                cdpPartyId,
                cdpPollingHistory.toString(),
                reconciliationResults,
                null
        );

        String sparkSummary =
                E2EReportHelper.buildSparkSummary(
                        customerApiResponse.statusCode(),
                        ocisPartyReference,
                        cdpPartyId,
                        cdpPollingHistory.toString(),
                        reconciliationResults
                );

        ExtentCucumberAdapter.addTestStepLog(
                sparkSummary
        );

        e2eSummaryAttached = true;
    }
    @After
    public void afterScenario(Scenario scenario) {

        if (scenario.isFailed()
                && !e2eSummaryAttached) {

            int customerApiStatus =
                    customerApiResponse == null
                            ? 0
                            : customerApiResponse.statusCode();

            String failureReason =
                    "Scenario failed before successful "
                            + "completion. "
                            + "See failed Cucumber step "
                            + "and execution logs for details.";

            E2EReportHelper.attachE2ESummary(
                    customerApiStatus,
                    ocisPartyReference,
                    cdpPartyId,
                    cdpPollingHistory.toString(),
                    reconciliationResults,
                    failureReason
            );

            e2eSummaryAttached = true;
        }
    }

}
