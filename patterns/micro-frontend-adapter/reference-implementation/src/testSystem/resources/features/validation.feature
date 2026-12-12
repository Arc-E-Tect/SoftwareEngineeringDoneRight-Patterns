Feature: Refuse a request that breaks the contract
  The adapter checks every request against the contract it implements, before it asks the microservice anything.
  A request that breaks the contract is answered by the adapter, with the problem the contract declares for it.
  The adapter checks only what the contract says, and leaves every business rule to the microservice.

  Background:
    Given the microservice answers 200

  Scenario: A person without a member the contract requires is an invalid request
    When the micro-frontend posts to "/v1/familiebanden":
      """
      {"voornaam": "Jan"}
      """
    Then the answer is 400
    And the answer is the problem "https://api.example.com/problems/invalid-request"
    And the answer's title is "Invalid Request"
    And the answer names the error "must not be null" at "/achternaam"
    And the microservice is not asked anything

  Scenario: A member the contract does not declare is an invalid request
    When the micro-frontend posts to "/v1/familiebanden":
      """
      {"voornaam": "Jan", "achternaam": "Smit", "geboortedatum": "1970-01-01"}
      """
    Then the answer is 400
    And the answer names the error "is not a member the contract declares" at "/geboortedatum"
    And the microservice is not asked anything

  Scenario Outline: A parameter that breaks the contract is an invalid request
    When the micro-frontend sends <method> "<path>"
    Then the answer is 400
    And the answer is the problem "https://api.example.com/problems/invalid-request"
    And the answer names the error "<message>" at "<parameter>"
    And the microservice is not asked anything

    Examples:
      | method | path                                         | message                          | parameter |
      | GET    | /v1/familiebanden/achternamen/Smit?grootte=51 | must be less than or equal to 50 | grootte   |
      | DELETE | /v1/familiebanden/achternamen/Smit            | is required                      | voornaam  |

  Scenario: A body that is not JSON has an unsupported media type
    When the micro-frontend posts to "/v1/familiebanden" as "text/plain":
      """
      Jan Smit
      """
    Then the answer is 415
    And the answer is the problem "https://api.example.com/problems/unsupported-media-type"
    And the microservice is not asked anything

  Scenario: A request that accepts neither JSON nor Problem Details is not acceptable
    When the micro-frontend asks for the persons called "Smit", with the header "Accept" set to "text/html"
    Then the answer is 406
    And the microservice is not asked anything
