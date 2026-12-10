Feature: Payment API

  # Safe to run against an instance that already holds data.

  Background:
    * url karate.properties['baseUrl']

  Scenario: the service is healthy
    Given path 'actuator', 'health'
    When method get
    Then status 200
    And match response.status == 'UP'

  Scenario: create, read and capture a payment
    Given path 'api', 'payments'
    And request { amount: 49.99, currency: 'USD', reference: 'ORDER-100', description: 'with Karate' }
    When method post
    Then status 201
    And match response == { id: '#number', amount: 49.99, currency: 'USD', reference: 'ORDER-100', description: 'with Karate', status: 'PENDING', createdAt: '#string', updatedAt: '#string' }
    And match responseHeaders['Location'][0] contains '/api/payments/' + response.id
    * def created = response

    Given path 'api', 'payments', created.id
    When method get
    Then status 200
    And match response == created

    Given path 'api', 'payments', created.id, 'capture'
    And request ''
    When method post
    Then status 200
    And match response.status == 'CAPTURED'

    Given path 'api', 'payments', created.id, 'cancel'
    And request ''
    When method post
    Then status 409

  Scenario: a cancelled payment cannot be captured
    Given path 'api', 'payments'
    And request { amount: 5, currency: 'EUR', reference: 'ORDER-101' }
    When method post
    Then status 201
    * def id = response.id

    Given path 'api', 'payments', id, 'cancel'
    And request ''
    When method post
    Then status 200
    And match response.status == 'CANCELLED'

    Given path 'api', 'payments', id, 'capture'
    And request ''
    When method post
    Then status 409

  Scenario: invalid input is rejected and names the field
    Given path 'api', 'payments'
    And request { amount: -1, currency: 'USD', reference: 'ORDER-102' }
    When method post
    Then status 400
    And match response.errors.amount == '#string'

  Scenario: an unknown payment is not found
    Given path 'api', 'payments', 999999999
    When method get
    Then status 404
