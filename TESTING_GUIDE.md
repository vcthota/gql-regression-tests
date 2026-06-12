# GraphQL Regression Test Suite - Complete Testing Guide

## Quick Start

### 1. Setup Environment

```bash
# Clone repository
cd graphql-regression

# Build project
mvn clean install

# Verify MongoDB is running
mongosh --eval "db.adminCommand('ping')"
```

### 2. Configure Your Environment

Edit `src/test/resources/karate-config.js`:

```javascript
var config = {
    baseUrl: 'http://your-graphql-router:8080',
    mongoUri: 'mongodb://localhost:27017',
    mongoDb: 'graphql_operations',
    mongoCollection: 'payloads',
    timeout: 5000
};
```

### 3. Run Tests

```bash
# All tests
mvn test

# Specific feature
mvn test -Dtest=TestRunner -Dkarate.options="--tags @operations"

# With reports
mvn test -Dkarate.options="--plugin html:target/karate-reports"
```

## Testing Patterns

### Pattern 1: Simple GraphQL Query

```karate
Feature: GraphQL Queries

Scenario: Query operations
  Given url 'http://localhost:8080/graphql'
  And header Content-Type = 'application/json'
  And request 
    """
    {
      "query": "{ operations { id name status } }"
    }
    """
  When method POST
  Then status 200
  And match response.data.operations == '#[]'
```

### Pattern 2: Query with Variables

```karate
Scenario: Query with variables
  Given url 'http://localhost:8080/graphql'
  And header Content-Type = 'application/json'
  And request
    """
    {
      "operationName": "GetOperation",
      "query": "query GetOperation($id: ID!) { operation(id: $id) { id name } }",
      "variables": { "id": "op-123" }
    }
    """
  When method POST
  Then status 200
  And match response.data.operation.id == 'op-123'
```

### Pattern 3: Mutation

```karate
Scenario: Execute mutation
  Given url 'http://localhost:8080/graphql'
  And header Content-Type = 'application/json'
  And request
    """
    {
      "query": "mutation { retryOperation(id: \"op-123\") { id status } }"
    }
    """
  When method POST
  Then status 200
  And match response.data.retryOperation.status == 'PENDING'
```

### Pattern 4: Error Handling

```karate
Scenario: Handle GraphQL errors
  Given url 'http://localhost:8080/graphql'
  And request { "query": "{ invalidField }" }
  When method POST
  Then status 200  # GraphQL returns 200 even with errors
  And match response.errors == '#[]'
  And match response.errors[0].message contains 'Cannot query field'
```

### Pattern 5: MongoDB Verification

```karate
Scenario: Verify MongoDB payload
  # 1. Execute operation
  Given url 'http://localhost:8080/graphql'
  And request { "query": "{ operations { id } }" }
  When method POST
  Then status 200
  
  # 2. Verify in MongoDB
  * java com.graphql.regression.helpers.MongoDBHelper.initMongo(mongoUri)
  * def payload = java.util.Collections.emptyMap()
  * match payload.operationName == 'GetOperations'
  * java com.graphql.regression.helpers.MongoDBHelper.closeMongo()
```

## Test Data Management

### MongoDB Sample Documents

```javascript
// Successful operation payload
db.payloads.insertOne({
  operationName: "GetUser",
  query: "query GetUser($id: ID!) { user(id: $id) { id name email } }",
  variables: { id: "user-123" },
  response: {
    user: { id: "user-123", name: "John Doe", email: "john@example.com" }
  },
  timestamp: ISODate("2024-06-12T10:30:00Z"),
  status: "SUCCESS",
  duration: 145,
  errors: []
})

// Failed operation payload
db.payloads.insertOne({
  operationName: "GetUser",
  query: "query GetUser($id: ID!) { user(id: $id) { id name email } }",
  variables: { id: "invalid-id" },
  response: null,
  timestamp: ISODate("2024-06-12T10:35:00Z"),
  status: "ERROR",
  duration: 52,
  errors: [{
    message: "User not found",
    path: ["user"],
    extensions: { code: "NOT_FOUND" }
  }]
})
```

## Matching Techniques

### Exact Match
```karate
match response.status == 'SUCCESS'
```

### Type Match
```karate
match response.duration == '#number'
match response.name == '#string'
match response.active == '#boolean'
match response.items == '#array'
```

### Partial Match
```karate
match response == { id: '#string', name: '#string' }  # Only these fields
```

### Array Matching
```karate
match response.operations == '#[]'                     # Non-empty array
match response.operations == '#[1]'                    # Exactly 1 item
match response.operations == '#[2,5]'                 # 2-5 items
match each response.operations == { id: '#string', status: '#string' }
```

### Regex Match
```karate
match response.email == '#regex .+@.+\\..+'
```

### Null/Optional
```karate
match response.errors == '##array'  # Optional array
match response.metadata == '##object'  # Optional object
```

## Advanced Scenarios

### Scenario: Data-Driven Testing

```karate
Scenario Outline: Test multiple operations
  Given url 'http://localhost:8080/graphql'
  And request { "query": "<query>" }
  When method POST
  Then status 200
  And match response.data != null

  Examples:
    | query |
    | { operations { id } } |
    | { operations(limit: 10) { id name } } |
    | { operations(filter: { status: "SUCCESS" }) { id } } |
```

### Scenario: Loop and Iterate

```karate
Scenario: Verify all operations in batch
  Given url 'http://localhost:8080/graphql'
  And request { "query": "{ operations(limit: 100) { id name status } }" }
  When method POST
  Then status 200
  
  * def operations = response.data.operations
  * def verified = []
  
  * eval
    """
    for (let i = 0; i < operations.length; i++) {
      if (operations[i].id && operations[i].status) {
        verified.push(operations[i]);
      }
    }
    """
  
  * match verified.length == operations.length
```

### Scenario: Conditional Logic

```karate
Scenario: Conditional verification
  Given url 'http://localhost:8080/graphql'
  And request { "query": "{ operations { id status duration } }" }
  When method POST
  Then status 200
  
  * def operation = response.data.operations[0]
  
  * if (operation.status == 'SUCCESS')
    match operation.duration > 0
  
  * if (operation.status == 'ERROR')
    match operation.errors != null
```

## Performance Testing

### Load Test Command
```bash
# Run same test 100 times with 5 threads
mvn test -Dkarate.options="--threads 5 --repeat 100"
```

### Performance Assertions
```karate
Scenario: Performance validation
  Given url 'http://localhost:8080/graphql'
  And request { "query": "{ operations { id } }" }
  When method POST
  Then status 200
  And response time < 1000  # Less than 1 second
```

## CI/CD Integration

### GitHub Actions
```yaml
name: GraphQL Regression Tests

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]
  schedule:
    - cron: '0 2 * * *'  # Daily at 2 AM

jobs:
  test:
    runs-on: ubuntu-latest
    
    services:
      mongodb:
        image: mongo:5.0
        ports:
          - 27017:27017
      
      graphql-router:
        image: my-graphql-router:latest
        ports:
          - 8080:8080

    steps:
      - uses: actions/checkout@v2
      - uses: actions/setup-java@v2
        with:
          java-version: 11
      
      - name: Run tests
        run: mvn clean test -Dkarate.env=ci
      
      - name: Upload reports
        if: always()
        uses: actions/upload-artifact@v2
        with:
          name: karate-reports
          path: target/karate-reports
```

### GitLab CI
```yaml
test:
  image: maven:3.8-jdk-11
  services:
    - mongo:5.0
  script:
    - mvn clean test
  artifacts:
    paths:
      - target/karate-reports/
    when: always
```

## Debugging

### Enable Debug Logging
```bash
mvn test -Dlogback.configurationFile=logback-debug.xml
```

### Print Response
```karate
* print 'Response:', response
* print 'Response Status:', response.status
* print 'Response Data:', response.data
```

### Use Java Debugger
```bash
mvn -Dmaven.surefire.debug test
```

### Check MongoDB Directly
```bash
mongosh graphql_operations
db.payloads.findOne({ operationName: "GetUser" })
db.payloads.find().pretty()
```

## Troubleshooting

### Issue: MongoDB Connection Error
**Solution:**
```bash
# Check MongoDB is running
mongo --version
mongosh

# Verify URI in karate-config.js
# Check MongoDB is accessible
telnet localhost 27017
```

### Issue: GraphQL Endpoint Timeout
**Solution:**
```javascript
// Increase timeout in karate-config.js
karate.configure('connectTimeout', 10000);
karate.configure('readTimeout', 10000);
```

### Issue: Test Data Inconsistency
**Solution:**
```bash
# Clean MongoDB before tests
mongosh graphql_operations --eval "db.payloads.deleteMany({})"

# Add cleanup in feature file
Scenario: Clean before test
  * java com.graphql.regression.helpers.MongoDBHelper.initMongo(mongoUri)
  * java com.graphql.regression.helpers.MongoDBHelper.deleteOperationPayloads(mongoDb, mongoCollection, 'TestOp')
```

## Best Practices

1. **Organize Tests**
   - Group related scenarios
   - Use descriptive names
   - Tag tests appropriately

2. **Test Data**
   - Use fixtures
   - Keep data minimal
   - Clean up after tests

3. **Assertions**
   - Check all critical fields
   - Validate error cases
   - Test edge cases

4. **Performance**
   - Monitor response times
   - Set reasonable timeouts
   - Use parallel execution

5. **Documentation**
   - Comment complex scenarios
   - Document test data
   - Update README

## Resources

- [Karate GitHub](https://github.com/intuit/karate)
- [Karate Documentation](https://karatelabs.github.io/karate/)
- [GraphQL Best Practices](https://graphql.org/learn/best-practices/)
- [MongoDB Query Language](https://docs.mongodb.com/manual/crud/)
