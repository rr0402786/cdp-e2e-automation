package validation;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

import java.util.ArrayList;
import java.util.List;

public class PartyReconciliationValidator {

    public List<FieldComparison> reconcile(
            String customerRequestJson,
            Response cdpResponse) {

        JsonPath source =
                JsonPath.from(customerRequestJson);

        JsonPath cdp =
                cdpResponse.jsonPath();

        List<FieldComparison> results =
                new ArrayList<>();


        // FIRST NAME

        String sourceFirstName =
                source.getString(
                        "individual.foreNames[0]"
                );

        String cdpFirstName =
                cdp.getString(
                        "Data.Party.PersonalPartyDetails"
                                + ".PersonDetail.FirstName"
                );

        results.add(
                compare(
                        "First Name",
                        sourceFirstName,
                        cdpFirstName
                )
        );


        // LAST NAME

        String sourceLastName =
                source.getString(
                        "individual.lastName"
                );

        String cdpLastName =
                cdp.getString(
                        "Data.Party.PersonalPartyDetails"
                                + ".PersonDetail.LastName"
                );

        results.add(
                compare(
                        "Last Name",
                        sourceLastName,
                        cdpLastName
                )
        );


        // DATE OF BIRTH

        String sourceDob =
                source.getString(
                        "individual.birthDate"
                );

        String cdpDob =
                cdp.getString(
                        "Data.Party.PersonalPartyDetails"
                                + ".PersonDetail.DateOfBirth"
                );

        /*
         * Customer API:
         * 1970-05-01
         *
         * CDP:
         * 19700501
         */

        String normalisedSourceDob =
                sourceDob == null
                        ? null
                        : sourceDob.replace("-", "");

        results.add(
                new FieldComparison(
                        "Date of Birth",
                        sourceDob,
                        cdpDob,
                        safeEquals(
                                normalisedSourceDob,
                                cdpDob
                        )
                )
        );


        // GENDER

        String sourceGender =
                source.getString(
                        "individual.gender"
                );

        String cdpGender =
                cdp.getString(
                        "Data.Party.PersonalPartyDetails"
                                + ".PersonDetail.GenderText"
                );

        /*
         * Customer API:
         * MALE
         *
         * CDP:
         * Male
         *
         * For this POC, case-insensitive comparison
         * is sufficient because the semantic value
         * is identical.
         */

        results.add(
                new FieldComparison(
                        "Gender",
                        sourceGender,
                        cdpGender,
                        equalsIgnoringCase(
                                sourceGender,
                                cdpGender
                        )
                )
        );


        // TITLE

        String sourceTitle =
                source.getString(
                        "individual.title"
                );

        String cdpTitle =
                cdp.getString(
                        "Data.Party.PersonalPartyDetails"
                                + ".PersonDetail.TitleText"
                );

        results.add(
                compare(
                        "Title",
                        sourceTitle,
                        cdpTitle
                )
        );


        return results;
    }


    private FieldComparison compare(
            String field,
            String source,
            String target) {

        return new FieldComparison(
                field,
                source,
                target,
                safeEquals(source, target)
        );
    }


    private boolean safeEquals(
            String first,
            String second) {

        if (first == null || second == null) {
            return first == null && second == null;
        }

        return first.equals(second);
    }


    private boolean equalsIgnoringCase(
            String first,
            String second) {

        if (first == null || second == null) {
            return first == null && second == null;
        }

        return first.equalsIgnoreCase(second);
    }
}
