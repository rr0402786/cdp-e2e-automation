package context;

import io.restassured.response.Response;

public class ScenarioContext {

    private String customerRequestBody;
    private Response customerApiResponse;
    private String ocisPartyReference;
    private Response cdpResponse;
    private String cdpPartyId;

    public String getCustomerRequestBody() {
        return customerRequestBody;
    }

    public void setCustomerRequestBody(String customerRequestBody) {
        this.customerRequestBody = customerRequestBody;
    }

    public Response getCustomerApiResponse() {
        return customerApiResponse;
    }

    public void setCustomerApiResponse(Response customerApiResponse) {
        this.customerApiResponse = customerApiResponse;
    }

    public String getOcisPartyReference() {
        return ocisPartyReference;
    }

    public void setOcisPartyReference(String ocisPartyReference) {
        this.ocisPartyReference = ocisPartyReference;
    }

    public Response getCdpResponse() {
        return cdpResponse;
    }

    public void setCdpResponse(Response cdpResponse) {
        this.cdpResponse = cdpResponse;
    }

    public String getCdpPartyId() {
        return cdpPartyId;
    }

    public void setCdpPartyId(String cdpPartyId) {
        this.cdpPartyId = cdpPartyId;
    }
}