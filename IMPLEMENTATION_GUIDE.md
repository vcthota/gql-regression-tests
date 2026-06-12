# GraphQL Regression Test Suite - Implementation Guide

## Overview

This guide helps you implement a comprehensive regression test suite for your GraphQL router using Karate with MongoDB payload verification.

## Architecture

```
┌─────────────────────────────────────────────────────────┐
│                   Test Scenarios                        │
│  ┌─────────────────┐  ┌────────────────────────────┐   │
│  │  GraphQL Tests  │  │  Payload Verification      │   │
│  │  - Operations   │  │  - MongoDB Queries         │   │
│  │  - Mutations    │  │  - Data Consistency        │   │
│  │  - Errors       │  │  - Performance Metrics     │   │
│  └─────────────────┘  └────────────────────────────┘   │
└─────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────┐
│               Karate DSL Layer                          │
│  - BDD-style test syntax                               │
│  - GraphQL request/response handling                   │
│  - Built-in assertions and matchers                    │
│  - Parallel execution support                          │
└─────────────────────────────────────────────────────────┘
                          ↓
          ┌──────────────┴──────────────┐
          ↓                             ↓
┌──────────────────────┐    ┌──────────────────────┐
│  GraphQL Router      │    │  MongoDB             │
│  POST /graphql       │    │  graphql_operations  │
│  - Query operations  │    │  - payloads          │
│  - Mutations         │    │  - operations        │
│  - Subscriptions     │    │  - audit logs        │
└──────────────────────┘    └──────────────────────┘
```

## Step 1: Environment Setup

### 1.1 Install Java 11+
```bash
java -version
# Expected: java version "11.0.x" or higher
```

### 1.2 Install Maven 3.6+
```bash
mvn -version
# Expected: Maven 3.6.0 or higher
```

### 1.3 Start MongoDB
```bash
# Using Docker
docker run -d -p 27017:27017 --name mongodb mongo:5.0

# Using Homebrew (macOS)
brew services start mongodb-community

# Using system MongoDB
mongod --dbpath /data/db
```

### 1.4 Verify MongoDB Connection
```bash
mongosh
> db.adminCommand('ping')
{ ok: 1 }
```

## Step 2: Project Setup

### 2.1 Initialize MongoDB
```bash
# Navigate to project directory
cd graphql-regression

# Run setup script
mongosh < setup-mongodb.js

# Verify collections created
mongosh graphql_operations
> db.getCollectionNames()
[ "operations", "payloads" ]
```

### 2.2 Build Project
```bash
# Compile project
mvn clean compile

# Download dependencies
mvn dependency:resolve

# Full build
mvn clean package
```

### 2.3 Verify Installation
```bash
mvn test -Dtest=TestRunner -Dkarate.options="--dryrun"
```

## Step 3: Configure for Your GraphQL Router

### 3.1 Update karate-config.js

Edit `src/test/resources/karate-config.js`:

```javascript
function() {
    var config = {
        baseUrl: 'http://your-router-host:your-port',
        mongoUri: 'mongodb://your-mongo-host:27017',
        mongoDb: 'graphql_operations',
        mongoCollection: 'payloads',
        timeout: 5000
    };

    // Environment configs
    if (karate.env === 'staging') {
        config.baseUrl = 'https://staging.example.com/graphql';
        config.mongoUri = 'mongodb://staging-mongo:27017';
    } else if (karate.env === 'production') {
        config.baseUrl = 'https://prod.example.com/graphql';
        config.mongoUri = 'mongodb://prod-mongo:27017';
    }

    return config;
}
```

### 3.2 Verify GraphQL Endpoint

```bash
# Test connectivity
curl -X POST http://localhost:8080/graphql \
  -H "Content-Type: application/json" \
  -d '{"query":"{ __typename }"}'

# Expected response:
# { "data": { "__typename": "Query" } }
```

## Step 4: Create Test Scenarios

### 4.1 Identify Operations to Test

List all GraphQL operations you want to test:

```bash
# Example operations:
- GetUser (Query)
- GetProduct (Query)
- ListOrders (Query with pagination)
- CreateOrder (Mutation)
- UpdateUser (Mutation)
- DeleteProduct (Mutation)
```

### 4.2 Create Feature File

Create `src/test/resources/features/my-operations.feature`:

```karate
Feature: My Custom GraphQL Operations

Background:
  * url baseUrl
  * header Content-Type = 'application/json'

Scenario: Test GetUser operation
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
  And match response.data.user.id == 'user-123'
  And match response.data.user == { id: '#string', name: '#string', email: '#string' }
  And response time < 1000
```

### 4.3 Add Payload Verification

Extend scenario with MongoDB verification:

```karate
Scenario: GetUser - Verify payload in MongoDB
  # Execute operation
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
  
  # Verify in MongoDB
  * java com.graphql.regression.helpers.MongoDBHelper.initMongo(mongoUri)
  * def payload = java.util.Collections.emptyMap()
  # Custom verification logic here
  * java com.graphql.regression.helpers.MongoDBHelper.closeMongo()
```

## Step 5: Test Execution

### 5.1 Run All Tests
```bash
mvn test
```

### 5.2 Run Specific Feature
```bash
mvn test -Dkarate.options="classpath:features/operations.feature"
```

### 5.3 Run with Tags
```bash
# Run tests tagged with @operations
mvn test -Dkarate.options="--tags @operations"

# Run excluding tags
mvn test -Dkarate.options="--tags ~@slow"
```

### 5.4 Run with Specific Environment
```bash
mvn test -Dkarate.env=staging
mvn test -Dkarate.env=production
```

### 5.5 Parallel Execution
```bash
# Run with 5 threads
mvn test -Dkarate.options="--threads 5"

# Run with repeat
mvn test -Dkarate.options="--threads 5 --repeat 100"
```

## Step 6: Monitor and Report

### 6.1 View HTML Reports
```bash
# Reports generated at
open target/karate-reports/index.html

# Contains:
# - Passed/failed tests
# - Response times
# - Request/response logs
# - Performance metrics
```

### 6.2 MongoDB Query Audits
```bash
mongosh graphql_operations

# View all payloads
db.payloads.find().pretty()

# View by operation
db.payloads.find({ operationName: "GetUser" }).pretty()

# View statistics
db.payloads.aggregate([
  { $group: { _id: "$status", count: { $sum: 1 } } }
])

# View performance
db.payloads.aggregate([
  { $match: { status: "SUCCESS" } },
  { $group: { 
      _id: "$operationName", 
      avgDuration: { $avg: "$duration" },
      maxDuration: { $max: "$duration" }
    } 
  }
])
```

### 6.3 Continuous Monitoring
```bash
# Watch for errors
db.payloads.watch([
  { $match: { status: "ERROR" } }
])

# Get recent errors
db.payloads.find({ status: "ERROR" }).sort({ timestamp: -1 }).limit(10)
```

## Step 7: CI/CD Integration

### 7.1 GitHub Actions

Create `.github/workflows/regression-tests.yml`:

```yaml
name: GraphQL Regression Tests

on:
  push:
    branches: [main, develop]
  pull_request:
  schedule:
    - cron: '0 2 * * *'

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
      - uses: actions/checkout@v3
      
      - name: Setup Java
        uses: actions/setup-java@v3
        with:
          java-version: '11'
          distribution: 'temurin'
      
      - name: Run tests
        run: mvn clean test -Dkarate.env=ci
      
      - name: Upload reports
        if: always()
        uses: actions/upload-artifact@v3
        with:
          name: karate-reports
          path: target/karate-reports/
```

### 7.2 GitLab CI

Create `.gitlab-ci.yml`:

```yaml
stages:
  - test

test:graphql:
  stage: test
  image: maven:3.8-jdk-11
  services:
    - mongo:5.0
  variables:
    MONGO_URL: "mongodb://mongo:27017"
  script:
    - mvn clean test -Dkarate.env=ci
  artifacts:
    paths:
      - target/karate-reports/
    when: always
```

## Step 8: Advanced Configuration

### 8.1 Custom Java Steps

Create `src/test/java/com/graphql/regression/CustomSteps.java`:

```java
package com.graphql.regression;

public class CustomSteps {
    
    public static String generateOperationId() {
        return "op-" + System.currentTimeMillis();
    }
    
    public static boolean validateSchema(Object data, Object schema) {
        // Custom validation logic
        return true;
    }
}
```

Use in feature files:

```karate
* def opId = java.com.graphql.regression.CustomSteps.generateOperationId()
```

### 8.2 Data Tables

Create `src/test/resources/data/test-data.csv`:

```csv
operationName,query,variables,expectedStatus
GetUser,query GetUser($id: ID!) { user(id: $id) { id } },"{""id"": ""user-123""}",200
GetProduct,query GetProduct($id: ID!) { product(id: $id) { id } },"{""id"": ""prod-789""}",200
```

Use in tests:

```karate
Scenario Outline: Test operations
  Given path '/graphql'
  And request { "query": "<query>" }
  When method POST
  Then status <expectedStatus>
  
  Examples:
    | operationName | query | expectedStatus |
    | GetUser | query { user(id: "user-123") { id } } | 200 |
```

### 8.3 Performance Baselines

Create performance thresholds:

```karate
* def performanceBaselines = {
    'GetUser': 500,
    'ListUsers': 1000,
    'CreateOrder': 2000
  }

# In your test
* def threshold = performanceBaselines[operationName]
* match responseTime < threshold
```

## Troubleshooting

### Problem: Tests fail to connect to GraphQL endpoint

**Solution:**
```bash
# 1. Verify endpoint is running
curl http://localhost:8080/graphql

# 2. Check firewall
telnet localhost 8080

# 3. Update baseUrl in karate-config.js
```

### Problem: MongoDB connection refused

**Solution:**
```bash
# 1. Verify MongoDB is running
mongosh --eval "db.adminCommand('ping')"

# 2. Check MongoDB URI in karate-config.js
# 3. Verify network connectivity
telnet localhost 27017
```

### Problem: Slow test execution

**Solution:**
```bash
# 1. Use parallel execution
mvn test -Dkarate.options="--threads 5"

# 2. Reduce test data size
# 3. Optimize MongoDB indexes
# 4. Check network latency
```

## Next Steps

1. **Expand Test Coverage** - Add more operation scenarios
2. **Set Performance Baselines** - Establish SLAs
3. **Integrate with CI/CD** - Automate test runs
4. **Create Custom Reports** - Beyond HTML reports
5. **Scale Testing** - Load and stress testing
6. **Monitor Production** - Real-time test execution

## Resources

- [Karate Documentation](https://karatelabs.github.io/karate/)
- [GraphQL Testing Best Practices](https://www.apollographql.com/docs/apollo-server/testing/)
- [MongoDB Testing Patterns](https://www.mongodb.com/docs/manual/reference/database-references/)
- [Performance Testing Guide](https://k6.io/docs/)
