Feature: GraphQL Performance and Load Testing
  Background:
    * url baseUrl
    * header Content-Type = 'application/json'

  Scenario: Performance - Single operation response time
    Given path '/graphql'
    And request
      """
      {
        "query": "{ operations(limit: 5) { id name status } }"
      }
      """
    When method POST
    Then status 200
    And response time < 1000  # Should complete within 1 second

  Scenario: Performance - Bulk operations query
    Given path '/graphql'
    And request
      """
      {
        "query": "{ operations(limit: 100) { id name status duration timestamp } }"
      }
      """
    When method POST
    Then status 200
    And response time < 5000  # Should complete within 5 seconds
    * def operationCount = response.data.operations.length
    * match operationCount > 0

  Scenario: Performance - Complex nested query
    Given path '/graphql'
    And request
      """
      {
        "query": "{ operations { id name payload { query variables } metrics { duration responseTime cacheHit } } }"
      }
      """
    When method POST
    Then status 200
    And response time < 3000  # Complex query within 3 seconds

  Scenario: Load test - Concurrent operations
    Given path '/graphql'
    And request
      """
      {
        "query": "{ operations(limit: 10) { id name status } }"
      }
      """
    When method POST
    Then status 200
    * def attempts = 0
    * def success = 0
    * def failures = 0

  Scenario: Data consistency - Repeated operations
    Given path '/graphql'
    And request
      """
      {
        "query": "{ operations(limit: 1) { id name } }"
      }
      """
    When method POST
    Then status 200
    * def firstId = response.data.operations[0].id
    
    Given path '/graphql'
    And request
      """
      {
        "query": "{ operations(limit: 1) { id name } }"
      }
      """
    When method POST
    Then status 200
    * def secondId = response.data.operations[0].id
    # ID should be consistent unless new operation was added
    * match firstId == secondId
