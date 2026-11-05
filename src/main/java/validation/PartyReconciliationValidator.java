package validation;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PartyReconciliationValidator {

    private static final String PERSON_DETAIL_PATH =
            "Data.Party.PersonalPartyDetails.PersonDetail.";

    /*
     * Include only mappings confirmed by the authoritative
     * Customer API / OCIS to CDP mapping specification.
     *
     * MALE -> Male is confirmed by the current POC.
     * Confirm all other supported domain values with the team
     * before adding them.
     */
    private static final Map<String, String> GENDER_MAPPING =
            Map.of(
                    "MALE", "Male",
                    "FEMALE", "Female"
            );

    public List<FieldComparison> reconcile(
            String customerRequestJson,
            Response cdpResponse) {

        if (customerRequestJson == null
                || customerRequestJson.isBlank()) {

            throw new IllegalArgumentException(
                    "Customer request JSON is not available"
            );
        }

        if (cdpResponse == null) {

            throw new IllegalArgumentException(
                    "CDP response is not available"
            );
        }

        JsonPath source =
                JsonPath.from(customerRequestJson);

        JsonPath cdp =
                cdpResponse.jsonPath();

        List<FieldComparison> results =
                new ArrayList<>();


        /*
         * FIRST NAME
         *
         * Source:
         * individual.foreNames[0]
         *
         * Target:
         * PersonDetail.FirstName
         *
         * Rule:
         * Exact pass-through
         */
        String sourceFirstName =
                source.getString(
                        "individual.foreNames[0]"
                );

        String actualCdpFirstName =
                cdp.getString(
                        PERSON_DETAIL_PATH
                                + "FirstName"
                );

        results.add(
                exactComparison(
                        "First Name",
                        sourceFirstName,
                        actualCdpFirstName
                )
        );


        /*
         * LAST NAME
         *
         * Rule:
         * Exact pass-through
         */
        String sourceLastName =
                source.getString(
                        "individual.lastName"
                );

        String actualCdpLastName =
                cdp.getString(
                        PERSON_DETAIL_PATH
                                + "LastName"
                );

        results.add(
                exactComparison(
                        "Last Name",
                        sourceLastName,
                        actualCdpLastName
                )
        );


        /*
         * DATE OF BIRTH
         *
         * Source:
         * 1970-05-01
         *
         * Expected CDP:
         * 19700501
         *
         * Rule:
         * yyyy-MM-dd -> yyyyMMdd
         */
        String sourceDateOfBirth =
                source.getString(
                        "individual.birthDate"
                );

        String actualCdpDateOfBirth =
                cdp.getString(
                        PERSON_DETAIL_PATH
                                + "DateOfBirth"
                );

        String expectedCdpDateOfBirth =
                transformDateOfBirth(
                        sourceDateOfBirth
                );

        results.add(
                new FieldComparison(
                        "Date of Birth",
                        sourceDateOfBirth,
                        "Format yyyy-MM-dd -> yyyyMMdd",
                        expectedCdpDateOfBirth,
                        actualCdpDateOfBirth,
                        safeEquals(
                                expectedCdpDateOfBirth,
                                actualCdpDateOfBirth
                        )
                )
        );


        /*
         * GENDER
         *
         * Source:
         * MALE
         *
         * Expected CDP:
         * Male
         *
         * Rule:
         * Explicit domain mapping
         */
        String sourceGender =
                source.getString(
                        "individual.gender"
                );

        String actualCdpGender =
                cdp.getString(
                        PERSON_DETAIL_PATH
                                + "GenderText"
                );

        String expectedCdpGender =
                GENDER_MAPPING.get(
                        sourceGender
                );

        String genderRule =
                expectedCdpGender == null
                        ? "No approved mapping configured for "
                        + safeDisplayValue(sourceGender)
                        : sourceGender
                        + " -> "
                        + expectedCdpGender;

        results.add(
                new FieldComparison(
                        "Gender",
                        sourceGender,
                        genderRule,
                        expectedCdpGender,
                        actualCdpGender,
                        expectedCdpGender != null
                                && safeEquals(
                                expectedCdpGender,
                                actualCdpGender
                        )
                )
        );


        /*
         * TITLE
         *
         * Rule:
         * Exact pass-through to TitleText
         */
        String sourceTitle =
                source.getString(
                        "individual.title"
                );

        String actualCdpTitle =
                cdp.getString(
                        PERSON_DETAIL_PATH
                                + "TitleText"
                );

        results.add(
                exactComparison(
                        "Title",
                        sourceTitle,
                        actualCdpTitle
                )
        );


        return results;
    }


    private FieldComparison exactComparison(
            String field,
            String sourceValue,
            String actualCdpValue) {

        return new FieldComparison(
                field,
                sourceValue,
                "Exact pass-through",
                sourceValue,
                actualCdpValue,
                safeEquals(
                        sourceValue,
                        actualCdpValue
                )
        );
    }


    private String transformDateOfBirth(
            String sourceDateOfBirth) {

        if (sourceDateOfBirth == null
                || sourceDateOfBirth.isBlank()) {

            return null;
        }

        try {

            LocalDate date =
                    LocalDate.parse(
                            sourceDateOfBirth,
                            DateTimeFormatter.ISO_LOCAL_DATE
                    );

            return date.format(
                    DateTimeFormatter.BASIC_ISO_DATE
            );

        } catch (DateTimeParseException exception) {

            /*
             * Returning null ensures reconciliation fails
             * rather than silently accepting an invalid date.
             */
            return null;
        }
    }


    private boolean safeEquals(
            String expected,
            String actual) {

        if (expected == null
                || actual == null) {

            return expected == null
                    && actual == null;
        }

        return expected.equals(actual);
    }


    private String safeDisplayValue(
            String value) {

        return value == null
                ? "<null>"
                : value;
    }
}