package api;

import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class CdpApiClient {

    private static final String BASE_URI =
            "https://eny-apgi01-euwe2.dmz-int.oncp.group";

    private static final String PARTY_DETAIL_ENDPOINT =
            "/cdp/v1/party-detail/{partyReference}";

    private static final String INTERNAL_SYSTEM_ID =
            "99999";


    public Response getParty(String ocisPartyReference) {

        String clientId =
                requiredEnv("CDP_API_CLIENT_ID");

        String clientSecret =
                requiredEnv("CDP_API_CLIENT_SECRET");

        String keyStorePath =
                requiredEnv("CDP_API_KEYSTORE_PATH");

        String keyStorePassword =
                requiredEnv("CDP_API_KEYSTORE_PASSWORD");

        String organisation =
                requiredEnv("CDP_API_ORG");

        String brand =
                requiredEnv("CDP_API_BRAND");

        String trustStorePath =
                requiredEnv("CDP_API_TRUSTSTORE_PATH");

        String trustStorePassword =
                requiredEnv("CDP_API_TRUSTSTORE_PASSWORD");


        RestAssuredConfig sslConfiguration =
                RestAssuredConfig.config()
                        .sslConfig(
                                SSLConfig.sslConfig()

                                        // Client identity presented to CDP
                                        .keyStore(
                                                keyStorePath,
                                                keyStorePassword
                                        )
                                        .keystoreType("PKCS12")

                                        // Trusted CA used to validate CDP
                                        .trustStore(
                                                trustStorePath,
                                                trustStorePassword
                                        )
                        );


        return given()
                .config(sslConfiguration)

                .baseUri(BASE_URI)

                .accept("application/json")
                .contentType("application/json")

                .header("x-lbg-org", organisation)
                .header("x-lbg-client-id", clientId)
                .header("x-lbg-client-secret", clientSecret)
                .header("x-lbg-brand", brand)

                .pathParam(
                        "partyReference",
                        ocisPartyReference
                )

                .queryParam(
                        "internalSysId",
                        INTERNAL_SYSTEM_ID
                )

                .when()
                .get(PARTY_DETAIL_ENDPOINT)

                .then()
                .extract()
                .response();
    }


    private static String requiredEnv(String name) {

        String value = System.getenv(name);

        if (value == null || value.isBlank()) {

            throw new IllegalStateException(
                    "Required environment variable missing: "
                            + name
            );
        }

        return value;
    }
}