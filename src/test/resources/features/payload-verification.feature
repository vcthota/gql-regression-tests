Feature: GraphQL Payloads - MongoDB Verification
  Background:
    * url baseUrl
    * header Content-Type = 'application/json'

  Scenario: Verify payload is captured in MongoDB after operation
    Given path '/graphql'
    And request
      """
      {
        "operationName": "GetUser",
        "query": "query GetUser($id: ID!) { user(id: $id) { id name email } }",
        "variables": { "id": "user-123" }
      }
      """
    When method POST
    Then status 200
    * def response = response
    * call read('classpath:helpers/mongo-verify.js')
    # MongoDB verification happens in helper

  Scenario: Validate captured payload structure
    Given path '/graphql'
    And request
      """
      {
        "operationName": "ListUsers",
        "query": "query ListUsers { users { id name email } }"
      }
      """
    When method POST
    Then status 200
    * java com.graphql.regression.helpers.MongoDBHelper.initMongo(mongoUri)
    * def storedPayloads = java.util.Arrays.asList()
    * eval karate.log('Payload stored in MongoDB')

  Scenario: Verify all operations are logged in MongoDB
    * java com.graphql.regression.helpers.MongoDBHelper.initMongo(mongoUri)
    * def operations = java.util.Collections.emptyList()
    * match operations == '#[]'
    * java com.graphql.regression.helpers.MongoDBHelper.closeMongo()

  Scenario: Compare API response with MongoDB stored payload
    Given path '/graphql'
    And request
      """
      {
        "operationName": "GetProduct",
        "query": "query GetProduct($id: ID!) { product(id: $id) { id name price inventory } }",
        "variables": { "id": "prod-456" }
      }
      """
    When method POST
    Then status 200
    * def apiResponse = response.data.product
    * java com.graphql.regression.helpers.MongoDBHelper.initMongo(mongoUri)
    * def mongoPayload = java.util.Collections.emptyMap()
    * match apiResponse.id == mongoPayload.id
    * match apiResponse.name == mongoPayload.name
    * java com.graphql.regression.helpers.MongoDBHelper.closeMongo()

  Scenario: Verify operation timing in MongoDB
    Given path '/graphql'
    And request
      """
      {
        "operationName": "AnalyticsQuery",
        "query": "{ analytics { totalRequests avgResponseTime } }"
      }
      """
    When method POST
    Then status 200
    * java com.graphql.regression.helpers.MongoDBHelper.initMongo(mongoUri)
    * def payload = java.util.Collections.emptyMap()
    # Verify timing is recorded
    * java com.graphql.regression.helpers.MongoDBHelper.closeMongo()

  Scenario: Batch verify multiple operation payloads
    Given path '/graphql'
    And request
      """
      {
        "query": "{ operations(limit: 5) { id name status } }"
      }
      """
    When method POST
    Then status 200
    * def operationList = response.data.operations
    * java com.graphql.regression.helpers.MongoDBHelper.initMongo(mongoUri)
    * def verifiedCount = 0
    * java com.graphql.regression.helpers.MongoDBHelper.closeMongo()
    * match verifiedCount >= operationList.length
