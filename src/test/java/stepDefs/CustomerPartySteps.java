package stepDefs;

import api.CustomerApiClient;
import api.CdpApiClient;

import io.cucumber.java.Before;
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

    @Before
    public void beforeScenario(Scenario scenario) {
        this.scenario = scenario;
    }
    @Given("a valid Individual customer request is available")
    public void aValidIndividualCustomerRequestIsAvailable() {

        String message =
                "Valid Individual customer request is available";

        System.out.println("GIVEN: " + message);

        scenario.log(message);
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

                    .atMost(Duration.ofSeconds(300))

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

        scenario.log(
                "CDP polling history:"
                        + System.lineSeparator()
                        + cdpPollingHistory
        );
        E2EReportHelper.attachPropagationSummary(
                customerApiResponse.statusCode(),
                ocisPartyReference,
                cdpPartyId,
                cdpPollingHistory.toString()
        );
    }

}
