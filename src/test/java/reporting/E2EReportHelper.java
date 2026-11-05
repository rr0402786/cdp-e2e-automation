package reporting;

import io.qameta.allure.Allure;
import validation.FieldComparison;

import java.util.List;

public final class E2EReportHelper {

    private static final String LINE =
            "====================================================";

    private static final String SEPARATOR =
            "----------------------------------------------------";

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
        report.append(LINE);
        report.append(System.lineSeparator());
        report.append(System.lineSeparator());

        appendCreateSection(
                report,
                customerApiStatus,
                ocisReference
        );

        appendPropagationSection(
                report,
                pollingHistory
        );

        appendRetrieveSection(
                report,
                ocisReference,
                cdpPartyId
        );

        appendReconciliationSection(
                report,
                reconciliationResults
        );

        boolean overallPassed =
                isOverallPassed(
                        customerApiStatus,
                        ocisReference,
                        cdpPartyId,
                        reconciliationResults,
                        failureReason
                );

        if (isNotBlank(failureReason)) {
            appendFailureSection(
                    report,
                    failureReason
            );
        }

        report.append(LINE);
        report.append(System.lineSeparator());

        report.append(
                "OVERALL E2E RESULT: "
                        + (
                        overallPassed
                                ? "PASS"
                                : "FAIL"
                )
        );

        report.append(System.lineSeparator());
        report.append(LINE);

        String summary = report.toString();

        Allure.addAttachment(
                overallPassed
                        ? "CDP E2E Validation Summary - PASS"
                        : "CDP E2E Validation Summary - FAIL",
                "text/plain",
                summary
        );

        return summary;
    }

    public static String buildSparkSummary(
            int customerApiStatus,
            String ocisReference,
            String cdpPartyId,
            String pollingHistory,
            List<FieldComparison> reconciliationResults) {

        boolean overallPassed =
                isOverallPassed(
                        customerApiStatus,
                        ocisReference,
                        cdpPartyId,
                        reconciliationResults,
                        null
                );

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

        appendSparkStageSummary(
                html,
                customerApiStatus,
                ocisReference,
                cdpPartyId
        );

        appendSparkPropagationHistory(
                html,
                pollingHistory
        );

        appendSparkReconciliationTable(
                html,
                reconciliationResults
        );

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

    private static void appendCreateSection(
            StringBuilder report,
            int customerApiStatus,
            String ocisReference) {

        report.append("CREATE");
        report.append(System.lineSeparator());
        report.append(SEPARATOR);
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
    }

    private static void appendPropagationSection(
            StringBuilder report,
            String pollingHistory) {

        report.append("PROPAGATION");
        report.append(System.lineSeparator());
        report.append(SEPARATOR);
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
    }

    private static void appendRetrieveSection(
            StringBuilder report,
            String ocisReference,
            String cdpPartyId) {

        report.append("RETRIEVE");
        report.append(System.lineSeparator());
        report.append(SEPARATOR);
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
    }

    private static void appendReconciliationSection(
            StringBuilder report,
            List<FieldComparison> reconciliationResults) {

        report.append("DATA RECONCILIATION");
        report.append(System.lineSeparator());
        report.append(LINE);
        report.append(System.lineSeparator());
        report.append(System.lineSeparator());

        if (reconciliationResults == null
                || reconciliationResults.isEmpty()) {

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

            return;
        }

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
                            "Source",
                            safeValue(result.sourceValue())
                    )
            );

            report.append(
                    String.format(
                            "%-18s : %s%n",
                            "Rule",
                            safeValue(result.rule())
                    )
            );

            report.append(
                    String.format(
                            "%-18s : %s%n",
                            "Expected CDP",
                            safeValue(result.expectedValue())
                    )
            );

            report.append(
                    String.format(
                            "%-18s : %s%n",
                            "Actual CDP",
                            safeValue(result.cdpValue())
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

            report.append(SEPARATOR);
            report.append(System.lineSeparator());
            report.append(System.lineSeparator());
        }
    }

    private static void appendFailureSection(
            StringBuilder report,
            String failureReason) {

        report.append("FAILURE DIAGNOSTICS");
        report.append(System.lineSeparator());
        report.append(SEPARATOR);
        report.append(System.lineSeparator());

        report.append(
                "Reason: "
                        + failureReason
        );

        report.append(System.lineSeparator());
        report.append(System.lineSeparator());
    }

    private static void appendSparkStageSummary(
            StringBuilder html,
            int customerApiStatus,
            String ocisReference,
            String cdpPartyId) {

        html.append(
                "<table style='border-collapse:collapse;"
                        + "width:100%;margin-bottom:18px;'>"
        );

        html.append(
                "<tr style='background-color:#1f4e78;"
                        + "color:white;'>"
                        + "<th style='padding:8px;"
                        + "border:1px solid #ddd;'>Stage</th>"
                        + "<th style='padding:8px;"
                        + "border:1px solid #ddd;'>Evidence</th>"
                        + "<th style='padding:8px;"
                        + "border:1px solid #ddd;'>Result</th>"
                        + "</tr>"
        );

        addSparkRow(
                html,
                "Customer API Create",
                "HTTP " + customerApiStatus,
                isSuccessfulStatus(customerApiStatus)
                        ? "PASS"
                        : "FAIL"
        );

        addSparkRow(
                html,
                "OCIS Party Creation",
                "Reference: "
                        + htmlValue(ocisReference),
                isNotBlank(ocisReference)
                        ? "PASS"
                        : "FAIL"
        );

        addSparkRow(
                html,
                "CDP Party Retrieval",
                "UUID: "
                        + htmlValue(cdpPartyId),
                isNotBlank(cdpPartyId)
                        ? "PASS"
                        : "FAIL"
        );

        html.append("</table>");
    }

    private static void appendSparkPropagationHistory(
            StringBuilder html,
            String pollingHistory) {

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
                                    "\r\n",
                                    "<br>"
                            )
                            .replace(
                                    "\n",
                                    "<br>"
                            )
            );

        } else {

            html.append(
                    "No polling information available."
            );
        }

        html.append("</div>");
    }

    private static void appendSparkReconciliationTable(
            StringBuilder html,
            List<FieldComparison> reconciliationResults) {

        html.append(
                "<h5 style='color:#1f4e78;'>"
                        + "Rule-Driven Data Reconciliation"
                        + "</h5>"
        );

        html.append(
                "<table style='border-collapse:collapse;"
                        + "width:100%;'>"
        );

        html.append(
                "<tr style='background-color:#1f4e78;"
                        + "color:white;'>"
                        + "<th style='padding:8px;"
                        + "border:1px solid #ddd;'>Attribute</th>"
                        + "<th style='padding:8px;"
                        + "border:1px solid #ddd;'>Source</th>"
                        + "<th style='padding:8px;"
                        + "border:1px solid #ddd;'>Rule</th>"
                        + "<th style='padding:8px;"
                        + "border:1px solid #ddd;'>Expected CDP</th>"
                        + "<th style='padding:8px;"
                        + "border:1px solid #ddd;'>Actual CDP</th>"
                        + "<th style='padding:8px;"
                        + "border:1px solid #ddd;'>Result</th>"
                        + "</tr>"
        );

        if (reconciliationResults == null
                || reconciliationResults.isEmpty()) {

            html.append(
                    "<tr><td colspan='6' "
                            + "style='padding:8px;"
                            + "border:1px solid #ddd;'>"
                            + "No reconciliation results available."
                            + "</td></tr>"
            );

        } else {

            for (FieldComparison result
                    : reconciliationResults) {

                html.append("<tr>");

                addHtmlCell(
                        html,
                        result.field()
                );

                addHtmlCell(
                        html,
                        result.sourceValue()
                );

                addHtmlCell(
                        html,
                        result.rule()
                );

                addHtmlCell(
                        html,
                        result.expectedValue()
                );

                addHtmlCell(
                        html,
                        result.cdpValue()
                );

                String colour =
                        result.matched()
                                ? "#28a745"
                                : "#dc3545";

                html.append(
                        "<td style='padding:8px;"
                                + "border:1px solid #ddd;"
                                + "font-weight:bold;"
                                + "color:"
                                + colour
                                + ";'>"
                                + (
                                result.matched()
                                        ? "PASS"
                                        : "FAIL"
                        )
                                + "</td>"
                );

                html.append("</tr>");
            }
        }

        html.append("</table>");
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

        addHtmlCell(
                html,
                stage
        );

        addHtmlCell(
                html,
                evidence
        );

        html.append(
                "<td style='padding:8px;"
                        + "border:1px solid #ddd;"
                        + "font-weight:bold;"
                        + "color:"
                        + colour
                        + ";'>"
                        + escapeHtml(result)
                        + "</td>"
        );

        html.append("</tr>");
    }

    private static void addHtmlCell(
            StringBuilder html,
            String value) {

        html.append(
                "<td style='padding:8px;"
                        + "border:1px solid #ddd;"
                        + "vertical-align:top;'>"
                        + escapeHtml(
                        safeValue(value)
                )
                        + "</td>"
        );
    }

    private static boolean isOverallPassed(
            int customerApiStatus,
            String ocisReference,
            String cdpPartyId,
            List<FieldComparison> reconciliationResults,
            String failureReason) {

        boolean reconciliationPassed =
                reconciliationResults != null
                        && !reconciliationResults.isEmpty()
                        && reconciliationResults
                        .stream()
                        .allMatch(
                                FieldComparison::matched
                        );

        return isSuccessfulStatus(customerApiStatus)
                && isNotBlank(ocisReference)
                && isNotBlank(cdpPartyId)
                && reconciliationPassed
                && !isNotBlank(failureReason);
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