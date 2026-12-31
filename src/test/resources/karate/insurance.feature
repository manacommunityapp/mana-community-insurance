Feature: Insurance microservice catalogue and admin partner RBAC

  Background:
    * url baseUrl

  Scenario: Unauthenticated calls fail and insurance admin partners guard residents
    * configure headers = null
    Given path '/api/insurance/catalogue'
    And param category = 'HEALTH'
    When method GET
    Then match [401, 403] contains responseStatus

    Given path '/api/insurance/catalogue'
    And param category = 'HEALTH'
    And header Authorization = 'Bearer ' + residentToken
    When method GET
    Then status 200

    Given path '/api/insurance/admin/partners'
    And header Authorization = 'Bearer ' + residentToken
    When method GET
    Then status 403

    Given path '/api/insurance/admin/partners'
    And header Authorization = 'Bearer ' + adminToken
    When method GET
    Then status 200
