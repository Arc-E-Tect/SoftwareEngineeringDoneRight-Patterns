Feature: Answer when the microservice does not
  The adapter waits only so long for the microservice: a microservice that does not answer in time is a gateway timeout, and one that cannot be reached a bad gateway.
  No problem the adapter answers is stored, so that a stored problem never hides what changed since.

  Scenario: A microservice that answers too late is a gateway timeout
    Given the microservice answers too late
    When the micro-frontend asks for the persons called "Smit"
    Then the answer is 504
    And the answer is the problem "https://api.example.com/problems/gateway-timeout"
    And the answer is not stored

  Scenario: A microservice that cannot be reached is a bad gateway, which is not stored
    Given the microservice cannot be reached
    When the micro-frontend asks for the persons called "Smit"
    Then the answer is 502
    And the answer is not stored

  Scenario: A problem of the microservice's is not stored
    Given the microservice answers 404 without a body
    When the micro-frontend asks for the persons called "Smit"
    Then the answer is 404
    And the answer is not stored

  Scenario: A path the contract does not have is not found, which is not stored
    When the micro-frontend sends GET "/v1/familiebanden/onbekend"
    Then the answer is 404
    And the answer is not stored
