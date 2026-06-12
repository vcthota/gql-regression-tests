# GraphQL Regression Test Suite - Karate DSL

A comprehensive regression testing framework for GraphQL router operations with MongoDB payload capture, verification, and Apollo Platform integration for dynamic operation replay testing.

## Features

✅ **GraphQL Native Testing**
- BDD-style test scenarios without step definitions boilerplate
- Built-in GraphQL query and mutation support
- Dynamic variable substitution

✅ **MongoDB Integration**
- Automatic payload capture after each operation
- Payload verification against stored data
- Query historical operation data

✅ **Apollo Platform Integration**
- Fetch operations dynamically from Apollo Platform API
- Loop through all operations
- Replay against target GraphQL endpoint
- Build requests with complete headers and payloads

✅ **Performance Testing**
- Built-in performance metrics capture
- Response time validation
- Load test integration ready

✅ **CI/CD Ready**
- Parallel test execution
- HTML report generation
- JUnit XML output for integrations
- Multi-format reports (HTML, JSON, CSV, Summary)

## Project Structure

```
graphql-regression/
├── pom.xml                                    # Maven configuration
├── src/
│   └── test/
│       ├── java/
│       │   └── com/graphql/regression/
│       │       ├── TestRunner.java           # Main test runner
│       │       └── helpers/
│       │           ├── MongoDBHelper.java    # MongoDB operations
│       │           └── GraphQLHelper.java    # GraphQL utilities
│       └── resources/
│           ├── karate-config.js              # Karate configuration
│           ├── features/
│           │   ├── operations.feature        # GraphQL operations tests
│           │   └── payload-verification.feature # MongoDB tests
│           └── helpers/
│               └── mongo-verify.js           # MongoDB helper script
└── README.md
```

## Prerequisites

- Java 11+
- Maven 3.6+
- MongoDB 4.0+
- GraphQL Router instance running

## Installation

1. Clone the repository
```bash
cd graphql-regression
```

2. Install dependencies
```bash
mvn clean install
```

3. Configure MongoDB connection in `karate-config.js`
```javascript
mongoUri: 'mongodb://localhost:27017'
mongoDb: 'graphql_operations'
mongoCollection: 'payloads'
```

4. Configure GraphQL Router endpoint
```javascript
baseUrl: 'http://localhost:8080'
```

## Running Tests

### Run all tests
```bash
mvn test
```

### Run specific test file
```bash
mvn test -Dtest=TestRunner -Dkarate.options="--tags @operations"
```

### Run with specific environment
```bash
mvn test -Dkarate.env=staging
```

### Run in parallel
```bash
mvn test -Dkarate.env=parallel
```

### Generate HTML reports
```bash
mvn test -Dkarate.options="--plugin html:target/karate-reports"
```

## Test Scenarios

### 1. Operations Tests (`operations.feature`)

**Scenario: Fetch top list operations info**
- Queries GraphQL router for all operations
- Validates response structure
- Verifies operation fields (id, name, status, duration, timestamp)

**Scenario: Filter operations by status**
- Filters operations by status (SUCCESS, FAILED, PENDING)
- Validates filtered results

**Scenario: Query specific operation**
- Retrieves operation by ID
- Validates operation details and payload

**Scenario: Pagination handling**
- Tests pagination parameters (limit, offset)
- Validates hasNextPage and hasPreviousPage flags

### 2. Payload Verification Tests (`payload-verification.feature`)

**Scenario: Verify payload capture in MongoDB**
- Executes GraphQL operation
- Verifies payload is stored in MongoDB
- Validates payload structure

**Scenario: Compare API response with MongoDB**
- Fetches operation response from API
- Retrieves stored payload from MongoDB
- Validates data consistency

**Scenario: Batch verify payloads**
- Tests multiple operations
- Verifies all payloads are captured
- Validates batch verification logic

## Test Scenarios Reference

### GraphQL Query Examples

#### Get all operations
```graphql
query {
  operations {
    id
    name
    status
    duration
    timestamp
    operationType
  }
}
```

#### Get operation with filters
```graphql
query {
  operations(limit: 10, filter: { status: "SUCCESS" }) {
    id
    name
    status
    payload {
      query
      variables
    }
  }
}
```

#### Get specific operation
```graphql
query GetOperation($id: ID!) {
  operation(id: $id) {
    id
    name
    status
    duration
    errors
    payload {
      query
      variables
      response
    }
  }
}
```

## MongoDB Payload Schema

Each captured payload is stored with the following schema:

```json
{
  "_id": ObjectId,
  "operationName": "string",
  "query": "string",
  "variables": {
    // operation variables
  },
  "response": {
    // graphql response data
  },
  "timestamp": ISODate,
  "status": "SUCCESS|ERROR",
  "duration": number,
  "errors": [
    {
      "message": "string",
      "path": ["array"],
      "extensions": {}
    }
  ]
}
```

## Java Helper Methods

### MongoDBHelper

```java
// Get all payloads for operation
List<Document> getPayloads(String dbName, String collectionName, String operationName)

// Get latest payload
Document getLatestPayload(String dbName, String collectionName, String operationName)

// Get all operation names
List<String> getAllOperationNames(String dbName, String collectionName)

// Verify payload matches expected data
boolean verifyPayload(String dbName, String collectionName, String operationName, JsonObject expectedData)

// Insert new payload
Document insertPayload(String dbName, String collectionName, Document payload)

// Delete operation payloads
long deleteOperationPayloads(String dbName, String collectionName, String operationName)
```

### GraphQLHelper

```java
// Create GraphQL request
JsonObject createGraphQLRequest(String query, JsonObject variables, String operationName)

// Check for errors
boolean hasErrors(JsonObject response)

// Get error message
String getErrorMessage(JsonObject response)

// Extract data from response
JsonObject getDataFromResponse(JsonObject response)

// Validate response schema
boolean validateResponseSchema(JsonObject response, JsonObject expectedSchema)

// Get operations list
JsonArray getOperationsList(JsonObject response)
```

## Configuration

### karate-config.js

```javascript
{
  baseUrl: 'http://localhost:8080',           // GraphQL Router URL
  mongoUri: 'mongodb://localhost:27017',      // MongoDB connection
  mongoDb: 'graphql_operations',              // Database name
  mongoCollection: 'payloads',                // Collection name
  timeout: 5000                              // Request timeout (ms)
}
```

### Environment-specific configs
- **dev**: Local development setup
- **staging**: Staging environment
- **production**: Production environment

## Karate Syntax Tips

### Match statements
```karate
# Exact match
match response.status == 200

# Type match
match response.data == '#string'

# Array match
match response.operations == '#[]'

# Partial object match
match response.data == { id: '#string', name: '#string' }

# Each element match
match each response.operations == { id: '#string', status: '#string' }
```

### Variables and functions
```karate
* def myVar = 'value'
* def myJson = { key: 'value' }
* def result = karate.env
* def now = java.time.LocalDateTime.now()
```

### Java interop
```karate
* java com.graphql.regression.helpers.MongoDBHelper.initMongo(mongoUri)
* def helper = new com.graphql.regression.helpers.GraphQLHelper()
```

## CI/CD Integration

### GitHub Actions Example

```yaml
name: Regression Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    services:
      mongodb:
        image: mongo:5.0
        options: >-
          --health-cmd mongosh
          --health-interval 10s
          --health-timeout 5s
          --health-retries 5
        ports:
          - 27017:27017

    steps:
      - uses: actions/checkout@v2
      - uses: actions/setup-java@v2
        with:
          java-version: '11'
      - run: mvn clean test
      - uses: actions/upload-artifact@v2
        if: always()
        with:
          name: karate-reports
          path: target/karate-reports
```

## Performance Testing

Karate tests can be reused as k6-style load tests:

```bash
mvn test -Dkarate.options="--threads 5 --repeat 100"
```

This runs each scenario 100 times across 5 threads for performance testing.

## Reporting

After test execution, HTML reports are generated:

```
target/karate-reports/index.html
```

Reports include:
- ✅ Passed/failed tests
- 📊 Response times
- 📈 Performance metrics
- 🔍 Detailed request/response logs
- 📸 Screenshots and traces

## Troubleshooting

### MongoDB connection failed
- Verify MongoDB is running: `mongosh`
- Check connection URI in `karate-config.js`
- Verify database and collection exist

### Timeout errors
- Increase timeout in `karate-config.js`
- Check GraphQL Router is running
- Verify network connectivity

### GraphQL errors
- Check query syntax
- Verify operation name exists
- Check variables match schema
- Review error message in test report

## Best Practices

1. **Test organization**
   - Group related scenarios in feature files
   - Use descriptive scenario names
   - Add tags for test categorization

2. **Test data**
   - Use realistic test data
   - Maintain separate test collections in MongoDB
   - Clean up test data after execution

3. **Assertions**
   - Validate critical fields
   - Check response structure
   - Verify error handling

4. **Performance**
   - Monitor response times
   - Set appropriate timeouts
   - Use parallel execution for CI/CD

## Advanced Features

### Custom Java Step Definitions

Create custom step definitions by extending Karate's Java API:

```java
public class CustomSteps {
    public static Object customFunction() {
        // Custom logic here
        return result;
    }
}
```

### Data-driven tests

Use CSV or JSON for parameterized testing:

```karate
Scenario Outline: Test multiple operations
    Given request { operationName: '<operation>' }
    When method POST
    Then status 200

    Examples:
      | operation |
      | GetUser   |
      | GetProduct |
```

### Reusable Scenarios

Use `call` to reuse scenarios:

```karate
* call read('classpath:helpers/setup.feature')
```

## Resources

- [Karate Official Documentation](https://karatelabs.github.io/karate/)
- [GraphQL Testing Guide](https://graphql.org/learn/)
- [MongoDB Java Driver](https://mongodb.com/docs/drivers/java/)
- [BDD Testing Patterns](https://cucumber.io/)

## License

MIT

## Support

For issues and questions:
1. Check test reports in `target/karate-reports/`
2. Review Karate logs in test output
3. Verify MongoDB data structure
4. Check GraphQL Router health
