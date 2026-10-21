@runAllTests
Feature: Customer Party propagation from OCIS to CDP

  Scenario: Individual created through Customer API is propagated to CDP
    Given a valid Individual customer request is available
    When the Individual is created through Customer API
    Then an OCIS party reference should be returned
    And the corresponding party should eventually be available in CDP
    And the core customer attributes should match in CDP
