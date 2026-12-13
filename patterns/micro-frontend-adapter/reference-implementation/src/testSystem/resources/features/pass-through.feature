Feature: Pass a request through to the microservice
  The adapter forwards every request for /v1/familiebanden to the family-ties microservice, and
  answers the micro-frontend with the status the microservice answers.
  Only the headers the contract declares cross the adapter, in either direction.

  Scenario Outline: The micro-frontend receives the microservice's status
    Given the microservice answers <status>
    When the micro-frontend asks for the persons called "Smit"
    Then the answer is <status>

    Examples:
      | status |
      | 200    |
      | 400    |
      | 404    |
      | 500    |

  Scenario: The microservice is not told a header the contract does not declare
    Given the microservice answers 200
    When the micro-frontend asks for the persons called "Smit", with the header "X-Session-Id" set to "4b7e"
    Then the microservice is not told the header "X-Session-Id"

  Scenario: The micro-frontend is not told a header the contract does not declare
    Given the microservice answers 200 with the header "X-Trace-Id" set to "a1b2"
    When the micro-frontend asks for the persons called "Smit"
    Then the answer does not carry the header "X-Trace-Id"

  Scenario: A microservice that cannot be reached is a bad gateway
    Given the microservice cannot be reached
    When the micro-frontend asks for the persons called "Smit"
    Then the answer is 502
    And the answer is the problem "https://api.example.com/problems/bad-gateway"
