Feature: Translate between the micro-frontend's contract and the microservice's
  The adapter translates each request body from the micro-frontend's Dutch contract into the microservice's English one, and each answer back.
  An error of the microservice reaches the micro-frontend as the problem its contract declares for the status, with the microservice's message as the detail below 500.
  An answer the adapter cannot translate is a bad gateway.

  Scenario: Adding a person is translated both ways
    Given the microservice answers 201 with:
      """
      {"id": "3f2c8a4e-6b1d-4c7a-9e5f-2a8b7c6d5e41", "firstName": "Jan", "lastName": "Smit"}
      """
    When the micro-frontend adds the person "Jan" "Smit"
    Then the microservice is sent:
      """
      {"firstName": "Jan", "lastName": "Smit"}
      """
    And the answer is 201
    And the answer is:
      """
      {"id": "3f2c8a4e-6b1d-4c7a-9e5f-2a8b7c6d5e41", "voornaam": "Jan", "achternaam": "Smit"}
      """

  Scenario: Adding a relationship is translated both ways
    Given the microservice answers 201 with:
      """
      {"id": "7a1b2c3d-4e5f-4a6b-8c7d-9e0f1a2b3c4d", "fromPersonId": "3f2c8a4e-6b1d-4c7a-9e5f-2a8b7c6d5e41",
       "toPersonId": "9c8b7a6d-5e4f-4d3c-8b2a-1f0e9d8c7b6a", "type": "PARENT"}
      """
    When the micro-frontend adds that "Jan" "Smit" is a "parent" of "Marie" "Smit"
    Then the microservice is sent:
      """
      {"fromFirstName": "Jan", "fromLastName": "Smit", "toFirstName": "Marie", "toLastName": "Smit", "type": "parent"}
      """
    And the answer is 201
    And the answer is:
      """
      {"id": "7a1b2c3d-4e5f-4a6b-8c7d-9e0f1a2b3c4d", "vanPersoonId": "3f2c8a4e-6b1d-4c7a-9e5f-2a8b7c6d5e41",
       "naarPersoonId": "9c8b7a6d-5e4f-4d3c-8b2a-1f0e9d8c7b6a", "soort": "PARENT"}
      """

  Scenario: Finding persons is translated, without the members the micro-frontend's contract does not declare
    Given the microservice answers 200 with:
      """
      [{"id": "3f2c8a4e-6b1d-4c7a-9e5f-2a8b7c6d5e41", "firstName": "Jan", "lastName": "Smit", "birthDate": "1970-01-01"}]
      """
    When the micro-frontend asks for the persons called "Smit"
    Then the answer is 200
    And the answer is:
      """
      [{"id": "3f2c8a4e-6b1d-4c7a-9e5f-2a8b7c6d5e41", "voornaam": "Jan", "achternaam": "Smit"}]
      """

  Scenario: An error of the microservice is its problem, with its message as the detail
    Given the microservice answers 409 with:
      """
      {"timestamp": "2026-12-13T10:15:30Z", "message": "Person already exists: Jan Smit", "path": "/v1/familyties"}
      """
    When the micro-frontend adds the person "Jan" "Smit"
    Then the answer is 409
    And the answer is the problem "https://api.example.com/problems/conflict"
    And the answer's detail is "Person already exists: Jan Smit"

  Scenario: An error of the microservice without a body is its problem, with a detail of the adapter's
    Given the microservice answers 404 without a body
    When the micro-frontend asks for the persons called "Smit"
    Then the answer is 404
    And the answer is the problem "https://api.example.com/problems/not-found"
    And the answer's detail is "The service behind this API refused the request."

  Scenario: A server error of the microservice does not reach the micro-frontend's detail
    Given the microservice answers 500 with:
      """
      {"timestamp": "2026-12-13T10:15:30Z", "status": 500, "error": "Internal Server Error", "message": "NullPointerException in PersonService", "path": "/v1/familyties/lastnames/Smit"}
      """
    When the micro-frontend asks for the persons called "Smit"
    Then the answer is 500
    And the answer is the problem "https://api.example.com/problems/internal-server-error"
    And the answer's detail is "An unexpected error occurred while processing the request."

  Scenario: A status the contract has no problem type for keeps its status
    Given the microservice answers 503 without a body
    When the micro-frontend asks for the persons called "Smit"
    Then the answer is 503
    And the answer is the problem "about:blank"

  Scenario: An answer that breaks the microservice's contract is a bad gateway
    Given the microservice answers 200 with:
      """
      [{"firstName": "Jan", "lastName": "Smit"}]
      """
    When the micro-frontend asks for the persons called "Smit"
    Then the answer is 502
    And the answer is the problem "https://api.example.com/problems/bad-gateway"
