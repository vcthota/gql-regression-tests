Feature: GraphQL Router Operations - Regression Test Suite
  Background:
    * url baseUrl
    * header Content-Type = 'application/json'
    * header Accept = 'application/json'

  Scenario: Verify GraphQL endpoint is accessible
    Given path '/graphql'
    When method OPTIONS
    Then status 200

  Scenario: Fetch top list operations info from GraphQL router
    Given path '/graphql'
    And request
      """
      {
        "query": "{ operations { id name status duration timestamp operationType } }"
      }
      """
    When method POST
    Then status 200
    And match response.data.operations == '#[].id'
    And match response.data.operations == '#[].name'
    And match response.data.operations == '#[].status'
    And match response.data.operations == '#[].duration'
    * print 'Operations retrieved:', response.data.operations

  Scenario: Verify operations list contains expected fields
    Given path '/graphql'
    And request
      """
      {
        "query": "{ operations(limit: 10) { id name status duration timestamp operationType errors } }"
      }
      """
    When method POST
    Then status 200
    And match response.data.operations[0] == { id: '#string', name: '#string', status: '#string', duration: '#number', timestamp: '#string', operationType: '#string', errors: '##array' }

  Scenario: Query specific operation by ID
    Given path '/graphql'
    And request
      """
      {
        "query": "{ operation(id: \"op-12345\") { id name status payload { query variables } } }"
      }
      """
    When method POST
    Then status 200
    And match response.data.operation.id == 'op-12345'
    And match response.data.operation.payload != null

  Scenario: Filter operations by status
    Given path '/graphql'
    And request
      """
      {
        "query": "{ operations(filter: { status: \"SUCCESS\" }) { id name status } }"
      }
      """
    When method POST
    Then status 200
    * def successOps = response.data.operations
    And match each successOps == { id: '#string', name: '#string', status: 'SUCCESS' }

  Scenario: Fetch operations with pagination
    Given path '/graphql'
    And request
      """
      {
        "query": "{ operations(limit: 5, offset: 0) { id name totalCount pageInfo { hasNextPage hasPreviousPage } } }"
      }
      """
    When method POST
    Then status 200
    And match response.data.operations == '#[]'
    And match response.data.pageInfo.hasNextPage == '#boolean'

  Scenario: Handle GraphQL errors gracefully
    Given path '/graphql'
    And request
      """
      {
        "query": "{ invalidField }"
      }
      """
    When method POST
    Then status 200
    And match response.errors == '#[]'
    And match response.errors[0].message == '#string'
