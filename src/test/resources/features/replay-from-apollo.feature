Feature: GraphQL Operations Replay from Apollo Platform
  Background:
    * url targetGraphqlUrl

  Scenario: Fetch operations from Apollo and replay all
    # Fetch all operations from Apollo Platform
    * java com.graphql.regression.helpers.ApolloHelper apolloHelper = new com.graphql.regression.helpers.ApolloHelper()
    * def apolloOperations = java.util.Collections.emptyList()
    
    # Initialize Report Generator
    * java com.graphql.regression.helpers.ReportGenerator reportGen = new com.graphql.regression.helpers.ReportGenerator(reportPath)
    
    # Initialize MongoDB
    * java com.graphql.regression.helpers.MongoDBHelper.initMongo(mongoUri)
    
    # Counter variables
    * def totalCount = 0
    * def successCount = 0
    * def failureCount = 0
    * def results = []
    
    # Log start
    * print '=== Starting GraphQL Operations Replay ==='
    * print 'Target GraphQL URL:', targetGraphqlUrl
    * print 'Apollo API URL:', 'http://apollo.graphql.com/listoperations'

  Scenario Outline: Replay each Apollo operation against target GraphQL endpoint
    # Setup
    * url targetGraphqlUrl
    
    # Build request from Apollo operation
    * def operation = karate.get('operation')
    * def mongoPayload = karate.get('mongoPayload')
    
    # Build complete request with headers
    * def requestBuilder = karate.eval('new com.graphql.regression.helpers.RequestBuilder()')
    * def graphqlRequest = karate.eval('requestBuilder.buildRequest(mongoPayload, operation)')
    
    # Verify request is valid
    * assert karate.eval('requestBuilder.isValidRequest(graphqlRequest)')
    
    # Execute the GraphQL request
    * header Content-Type = 'application/json'
    * if (graphqlRequest.headers != null && graphqlRequest.headers.size() > 0)
      * eval karate.eval('graphqlRequest.headers').forEach((key, value) => karate.set('header ' + key, value))
    
    * request graphqlRequest.body
    * method POST
    
    # Capture execution metrics
    * def executionTime = responseTime
    * def statusCode = status
    
    # Determine if test passed
    * def testPassed = (status == 200 || status == 201) && !responseHeaders.contains('error')
    
    # Add to results
    * def result = { operation: operation.name, type: operation.type, status: status, time: executionTime, success: testPassed }
    * eval karate.get('results').push(result)
    
    # Log result
    * print '\nOperation:', operation.name, '| Type:', operation.type, '| Status:', status, '| Time:', executionTime + 'ms'
    
    # Report the result
    * def responseStr = response
    * eval karate.eval('reportGen.addResult(graphqlRequest, operation, responseStr, testPassed)')
    
    Then status 200
    And print 'Replay completed for:', operation.name

  Scenario: Generate final report
    # Log completion
    * print '\n=== Replay Summary ==='
    * print 'Total Operations Tested:', totalCount
    * print 'Successful:', successCount
    * print 'Failed:', failureCount
    
    # Generate reports
    * java com.graphql.regression.helpers.ReportGenerator.generateHtmlReport()
    * java com.graphql.regression.helpers.ReportGenerator.generateJsonReport()
    * java com.graphql.regression.helpers.ReportGenerator.generateCsvReport()
    
    # Close MongoDB
    * java com.graphql.regression.helpers.MongoDBHelper.closeMongo()
    
    * print 'Reports generated at:', reportPath
    * print '=== Replay Completed ==='
