package reporting;

import io.qameta.allure.Allure;

public final class E2EReportHelper {

    private E2EReportHelper() {
    }

    public static void attachPropagationSummary(
            int customerApiStatus,
            String ocisReference,
            String cdpPartyId,
            String pollingHistory) {

        String report =
                """
                CUSTOMER API -> OCIS -> CDP PROPAGATION

                Customer API Status : %s
                OCIS Reference      : %s
                CDP Party UUID      : %s

                CDP Polling:
                %s

                Overall Result      : PASS
                """
                        .formatted(
                                customerApiStatus,
                                ocisReference,
                                cdpPartyId,
                                pollingHistory
                        );

        Allure.addAttachment(
                "E2E Propagation Summary",
                "text/plain",
                report
        );
    }
}