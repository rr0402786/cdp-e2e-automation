package stepDefs;

import api.CustomerApiClient;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.restassured.response.Response;

import java.nio.file.Path;

public class CustomerPartySteps {

    private final CustomerApiClient customerApiClient =
            new CustomerApiClient();

    private Response customerApiResponse;

    private String ocisPartyReference;


    @Given("a valid Individual customer request is available")
    public void aValidIndividualCustomerRequestIsAvailable() {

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
}
