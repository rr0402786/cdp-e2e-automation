package reporting;

import io.qameta.allure.Allure;
import validation.FieldComparison;

import java.util.List;

public final class E2EReportHelper {

    private E2EReportHelper() {
        // Utility class
    }

    public static String attachE2ESummary(
            int customerApiStatus,
            String ocisReference,
            String cdpPartyId,
            String pollingHistory,
            List<FieldComparison> reconciliationResults,
            String failureReason) {

        StringBuilder report = new StringBuilder();

        report.append(
                "CUSTOMER API -> OCIS -> CDP E2E VALIDATION"
        );
        report.append(System.lineSeparator());

        report.append(
                "===================================================="
        );
        report.append(System.lineSeparator());
        report.append(System.lineSeparator());


        /*
         * CREATE
         */
        report.append("CREATE");
        report.append(System.lineSeparator());

        report.append(
                "----------------------------------------------------"
        );
        report.append(System.lineSeparator());

        report.append(
                String.format(
                        "%-28s %-20s %s%n",
                        "Customer API Status",
                        customerApiStatus == 0
                                ? "<not executed>"
                                : customerApiStatus,
                        isSuccessfulStatus(customerApiStatus)
                                ? "PASS"
                                : "FAIL"
                )
        );

        report.append(
                String.format(
                        "%-28s %-20s %s%n",
                        "OCIS Reference",
                        safeValue(ocisReference),
                        isNotBlank(ocisReference)
                                ? "PASS"
                                : "NOT AVAILABLE"
                )
        );

        report.append(System.lineSeparator());


        /*
         * PROPAGATION
         */
        report.append("PROPAGATION");
        report.append(System.lineSeparator());

        report.append(
                "----------------------------------------------------"
        );
        report.append(System.lineSeparator());

        if (isNotBlank(pollingHistory)) {

            report.append(pollingHistory);

            if (!pollingHistory.endsWith(
                    System.lineSeparator())) {

                report.append(
                        System.lineSeparator()
                );
            }

        } else {

            report.append(
                    "CDP polling was not executed "
                            + "or no polling evidence is available."
            );

            report.append(
                    System.lineSeparator()
            );
        }

        report.append(System.lineSeparator());


        /*
         * RETRIEVE
         */
        report.append("RETRIEVE");
        report.append(System.lineSeparator());

        report.append(
                "----------------------------------------------------"
        );
        report.append(System.lineSeparator());

        report.append(
                String.format(
                        "%-28s %s%n",
                        "OCIS Lookup Reference",
                        safeValue(ocisReference)
                )
        );

        report.append(
                String.format(
                        "%-28s %s%n",
                        "CDP Party UUID",
                        safeValue(cdpPartyId)
                )
        );

        report.append(
                String.format(
                        "%-28s %s%n",
                        "CDP Retrieval Result",
                        isNotBlank(cdpPartyId)
                                ? "PASS"
                                : "FAIL / NOT COMPLETED"
                )
        );

        report.append(System.lineSeparator());


        /*
         * DATA RECONCILIATION
         */
        report.append("DATA RECONCILIATION");
        report.append(System.lineSeparator());

        report.append(
                "===================================================="
        );
        report.append(System.lineSeparator());
        report.append(System.lineSeparator());


        if (reconciliationResults != null
                && !reconciliationResults.isEmpty()) {

            for (FieldComparison result
                    : reconciliationResults) {

                report.append(
                        String.format(
                                "%-18s : %s%n",
                                "Attribute",
                                safeValue(result.field())
                        )
                );

                report.append(
                        String.format(
                                "%-18s : %s%n",
                                "Customer API",
                                safeValue(
                                        result.sourceValue()
                                )
                        )
                );

                report.append(
                        String.format(
                                "%-18s : %s%n",
                                "CDP",
                                safeValue(
                                        result.cdpValue()
                                )
                        )
                );

                report.append(
                        String.format(
                                "%-18s : %s%n",
                                "Result",
                                result.matched()
                                        ? "PASS"
                                        : "FAIL"
                        )
                );

                report.append(
                        "----------------------------------------------------"
                );

                report.append(
                        System.lineSeparator()
                );

                report.append(
                        System.lineSeparator()
                );
            }

        } else {

            report.append(
                    "Reconciliation was not executed "
                            + "or no results are available."
            );

            report.append(
                    System.lineSeparator()
            );

            report.append(
                    System.lineSeparator()
            );
        }


        /*
         * Determine results
         */
        boolean reconciliationPassed =
                reconciliationResults != null
                        && !reconciliationResults.isEmpty()
                        && reconciliationResults
                        .stream()
                        .allMatch(
                                FieldComparison::matched
                        );

        boolean overallPassed =
                isSuccessfulStatus(customerApiStatus)
                        && isNotBlank(ocisReference)
                        && isNotBlank(cdpPartyId)
                        && reconciliationPassed
                        && !isNotBlank(failureReason);


        /*
         * Failure diagnostics
         */
        if (isNotBlank(failureReason)) {

            report.append("FAILURE DIAGNOSTICS");
            report.append(System.lineSeparator());

            report.append(
                    "----------------------------------------------------"
            );
            report.append(System.lineSeparator());

            report.append(
                    "Reason: "
                            + failureReason
            );

            report.append(
                    System.lineSeparator()
            );

            report.append(
                    System.lineSeparator()
            );
        }


        /*
         * FINAL RESULT
         */
        report.append(
                "===================================================="
        );

        report.append(
                System.lineSeparator()
        );

        report.append(
                "OVERALL E2E RESULT: "
                        + (
                        overallPassed
                                ? "PASS"
                                : "FAIL"
                )
        );

        report.append(
                System.lineSeparator()
        );

        report.append(
                "===================================================="
        );


        /*
         * Allure attachment
         */
        String summary = report.toString();

        Allure.addAttachment(
                "CDP E2E Validation Summary",
                "text/plain",
                summary
        );

        return summary;
    }


    private static boolean isSuccessfulStatus(
            int statusCode) {

        return statusCode >= 200
                && statusCode < 300;
    }


    private static boolean isNotBlank(
            String value) {

        return value != null
                && !value.isBlank();
    }


    private static String safeValue(
            String value) {

        return value == null
                ? "<not available>"
                : value;
    }

    public static String buildSparkSummary(
            int customerApiStatus,
            String ocisReference,
            String cdpPartyId,
            String pollingHistory,
            List<FieldComparison> reconciliationResults) {

        StringBuilder html = new StringBuilder();

        html.append(
                "<div style='font-family:Arial,sans-serif;"
                        + "margin-top:15px;'>"
        );

        html.append(
                "<h4 style='color:#1f4e78;"
                        + "margin-bottom:10px;'>"
                        + "CDP E2E Validation Summary"
                        + "</h4>"
        );


        /*
         * CREATE / RETRIEVE SUMMARY
         */
        html.append(
                "<table style='border-collapse:collapse;"
                        + "width:100%;margin-bottom:18px;'>"
        );

        html.append(
                "<tr style='background-color:#1f4e78;"
                        + "color:white;'>"
                        + "<th style='padding:8px;border:1px solid #ddd;'>"
                        + "Stage</th>"
                        + "<th style='padding:8px;border:1px solid #ddd;'>"
                        + "Evidence</th>"
                        + "<th style='padding:8px;border:1px solid #ddd;'>"
                        + "Result</th>"
                        + "</tr>"
        );


        addSparkRow(
                html,
                "Customer API Create",
                "HTTP " + customerApiStatus,
                customerApiStatus >= 200
                        && customerApiStatus < 300
                        ? "PASS"
                        : "FAIL"
        );

        addSparkRow(
                html,
                "OCIS Party Creation",
                "Reference: " + htmlValue(ocisReference),
                isNotBlank(ocisReference)
                        ? "PASS"
                        : "FAIL"
        );

        addSparkRow(
                html,
                "CDP Party Retrieval",
                "UUID: " + htmlValue(cdpPartyId),
                isNotBlank(cdpPartyId)
                        ? "PASS"
                        : "FAIL"
        );

        html.append("</table>");


        /*
         * PROPAGATION
         */
        html.append(
                "<h5 style='color:#1f4e78;'>"
                        + "Propagation Evidence"
                        + "</h5>"
        );

        html.append(
                "<div style='background:#f7f7f7;"
                        + "padding:10px;"
                        + "border-left:4px solid #1f4e78;"
                        + "margin-bottom:18px;'>"
        );

        if (isNotBlank(pollingHistory)) {

            html.append(
                    escapeHtml(pollingHistory)
                            .replace(
                                    System.lineSeparator(),
                                    "<br>"
                            )
            );

        } else {

            html.append(
                    "No polling information available."
            );
        }

        html.append("</div>");


        /*
         * RECONCILIATION
         */
        html.append(
                "<h5 style='color:#1f4e78;'>"
                        + "Data Reconciliation"
                        + "</h5>"
        );

        html.append(
                "<table style='border-collapse:collapse;"
                        + "width:100%;'>"
        );

        html.append(
                "<tr style='background-color:#1f4e78;"
                        + "color:white;'>"
                        + "<th style='padding:8px;border:1px solid #ddd;'>"
                        + "Attribute</th>"
                        + "<th style='padding:8px;border:1px solid #ddd;'>"
                        + "Customer API</th>"
                        + "<th style='padding:8px;border:1px solid #ddd;'>"
                        + "CDP</th>"
                        + "<th style='padding:8px;border:1px solid #ddd;'>"
                        + "Result</th>"
                        + "</tr>"
        );


        if (reconciliationResults != null) {

            for (FieldComparison result
                    : reconciliationResults) {

                String status =
                        result.matched()
                                ? "PASS"
                                : "FAIL";

                String colour =
                        result.matched()
                                ? "#28a745"
                                : "#dc3545";

                html.append("<tr>");

                html.append(
                        "<td style='padding:8px;"
                                + "border:1px solid #ddd;'>"
                                + escapeHtml(result.field())
                                + "</td>"
                );

                html.append(
                        "<td style='padding:8px;"
                                + "border:1px solid #ddd;'>"
                                + escapeHtml(
                                htmlValue(
                                        result.sourceValue()
                                )
                        )
                                + "</td>"
                );

                html.append(
                        "<td style='padding:8px;"
                                + "border:1px solid #ddd;'>"
                                + escapeHtml(
                                htmlValue(
                                        result.cdpValue()
                                )
                        )
                                + "</td>"
                );

                html.append(
                        "<td style='padding:8px;"
                                + "border:1px solid #ddd;"
                                + "font-weight:bold;"
                                + "color:"
                                + colour
                                + ";'>"
                                + status
                                + "</td>"
                );

                html.append("</tr>");
            }
        }

        html.append("</table>");


        /*
         * OVERALL RESULT
         */
        boolean reconciliationPassed =
                reconciliationResults != null
                        && !reconciliationResults.isEmpty()
                        && reconciliationResults
                        .stream()
                        .allMatch(
                                FieldComparison::matched
                        );

        boolean overallPassed =
                customerApiStatus >= 200
                        && customerApiStatus < 300
                        && isNotBlank(ocisReference)
                        && isNotBlank(cdpPartyId)
                        && reconciliationPassed;


        String overallColour =
                overallPassed
                        ? "#28a745"
                        : "#dc3545";


        html.append(
                "<div style='margin-top:18px;"
                        + "padding:12px;"
                        + "font-weight:bold;"
                        + "font-size:16px;"
                        + "color:white;"
                        + "background-color:"
                        + overallColour
                        + ";'>"
                        + "OVERALL E2E RESULT: "
                        + (
                        overallPassed
                                ? "PASS"
                                : "FAIL"
                )
                        + "</div>"
        );

        html.append("</div>");

        return html.toString();
    }

    private static void addSparkRow(
            StringBuilder html,
            String stage,
            String evidence,
            String result) {

        String colour =
                "PASS".equals(result)
                        ? "#28a745"
                        : "#dc3545";

        html.append("<tr>");

        html.append(
                "<td style='padding:8px;"
                        + "border:1px solid #ddd;'>"
                        + escapeHtml(stage)
                        + "</td>"
        );

        html.append(
                "<td style='padding:8px;"
                        + "border:1px solid #ddd;'>"
                        + escapeHtml(evidence)
                        + "</td>"
        );

        html.append(
                "<td style='padding:8px;"
                        + "border:1px solid #ddd;"
                        + "font-weight:bold;"
                        + "color:"
                        + colour
                        + ";'>"
                        + result
                        + "</td>"
        );

        html.append("</tr>");
    }


    private static String htmlValue(
            String value) {

        return value == null
                ? "Not available"
                : value;
    }


    private static String escapeHtml(
            String value) {

        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}