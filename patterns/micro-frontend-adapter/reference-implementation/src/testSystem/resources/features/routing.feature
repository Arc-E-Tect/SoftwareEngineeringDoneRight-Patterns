Feature: Route a request to the microservice's operation
  The adapter answers the micro-frontend's Dutch paths by asking the microservice for its own.
  Every operation of the contract has one route, which also renames the query parameters the
  operation declares and drops any other.
  A request that matches no operation is answered by the adapter, without asking the microservice.

  Background:
    Given the microservice answers 200

  Scenario: Adding a person asks the microservice to add one
    When the micro-frontend adds the person "Jan" "Smit"
    Then the microservice is asked POST "/v1/familyties"

  Scenario: Adding a relationship asks the microservice to add one
    When the micro-frontend adds that "Jan" "Smit" is a "parent" of "Marie" "Smit"
    Then the microservice is asked POST "/v1/familyties/relationships"

  Scenario Outline: Finding and deleting persons asks the microservice's paths, with its parameter names
    When the micro-frontend sends <method> "<path>"
    Then the microservice is asked <method> "<target>"

    Examples:
      | method | path                                                  | target                                             |
      | GET    | /v1/familiebanden/achternamen/Smit?pagina=1&grootte=5 | /v1/familyties/lastnames/Smit?page=1&size=5        |
      | DELETE | /v1/familiebanden/achternamen/Smit?voornaam=Jan       | /v1/familyties/lastnames/Smit?firstname=Jan        |
      | GET    | /v1/familiebanden/relaties/parent/achternamen/Smit    | /v1/familyties/relationships/parent/lastnames/Smit |

  Scenario: A query parameter the operation does not declare is dropped
    When the micro-frontend sends GET "/v1/familiebanden/achternamen/Smit?pagina=0&bron=web"
    Then the microservice is asked GET "/v1/familyties/lastnames/Smit?page=0"

  Scenario: A path the contract does not have is not found
    When the micro-frontend sends GET "/v1/familiebanden/onbekend"
    Then the answer is 404
    And the answer is the problem "https://api.example.com/problems/not-found"
    And the microservice is not asked anything

  Scenario: A method the path does not offer is not allowed
    When the micro-frontend sends PUT "/v1/familiebanden/achternamen/Smit"
    Then the answer is 405
    And the answer is the problem "https://api.example.com/problems/method-not-allowed"
    And the answer allows "GET, DELETE"
    And the microservice is not asked anything
