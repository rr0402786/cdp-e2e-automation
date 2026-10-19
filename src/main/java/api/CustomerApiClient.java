package api;

import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.response.Response;

import java.nio.file.Files;
import java.nio.file.Path;

import static io.restassured.RestAssured.given;

public class CustomerApiClient {

    private static final String BASE_URI =
            "https://customer-api-sit.ia.lloydsbanking.cloud";

    private static final String ENDPOINT =
            "/sit05/cds-cap-party-web/v2/individuals";

    public Response createIndividual(Path payloadPath) throws Exception {
        String requestBody = Files.readString(payloadPath);
        String clientId = requiredEnv("CUSTOMER_API_CLIENT_ID");
        String clientSecret = requiredEnv("CUSTOMER_API_CLIENT_SECRET");
        String pfxPath =
                requiredEnv("CUSTOMER_API_PFX_PATH");

        String pfxPassword =
                requiredEnv("CUSTOMER_API_PFX_PASSWORD");

        String trustStorePath =
                requiredEnv("CUSTOMER_API_TRUSTSTORE_PATH");

        String trustStorePassword =
                requiredEnv("CUSTOMER_API_TRUSTSTORE_PASSWORD");


        RestAssuredConfig config =
                RestAssuredConfig.config()
                        .sslConfig(
                                SSLConfig.sslConfig()
                                        // Client identity for mTLS
                                        .keyStore(
                                                pfxPath,
                                                pfxPassword
                                        )
                                        .keystoreType("PKCS12")

                                        // Trust Customer API server certificate
                                        .trustStore(
                                                trustStorePath,
                                                trustStorePassword
                                        )
                        );

        return given()
                .config(config)
                .baseUri(BASE_URI)

                .contentType("application/json")
                .accept("application/json")

                .header("x-IBM-client-id", clientId)
                .header("x-IBM-client-secret", clientSecret)

                .header("x-lbg-application-id", "423")
                .header("x-lbg-consent-level", "1")
                .header("x-lbg-outlet-id", "61539")
                .header("x-lbg-outlet-id-type", "OU_ID")
                .header("x-lbg-user-id", "PA664091")
                .header("x-lbg-user-id-type", "010")

                .body(requestBody)

                .when()
                .post(ENDPOINT)

                .then()
                .extract()
                .response();
    }

    private static String requiredEnv(String name) {

        String value = System.getenv(name);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Required environment variable missing: " + name
            );
        }

        return value;
    }
}