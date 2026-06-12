# GraphQL Operations Replay - Apollo Platform Integration

## Overview

This workflow dynamically fetches all GraphQL operations from your Apollo Platform API, looks up their captured payloads in MongoDB, builds complete requests with all headers and body content, and replays them against your target GraphQL endpoint (http://localhost:4000).

## Workflow Architecture

```
┌─────────────────────────────────────────────────────┐
│         Apollo Platform API                         │
│  http://apollo.graphql.com/listoperations          │
│  (Fetch all operations with metadata)               │
└────────────────────┬────────────────────────────────┘
                     │ Returns: operationName, query, variables,
                     │          headers, executionCount, errorRate
                     ↓
┌─────────────────────────────────────────────────────┐
│      ApolloHelper.fetchOperationsFromApollo()       │
│  - Connects to Apollo API                           │
│  - Parses response                                  │
│  - Returns List<ApolloOperation>                    │
└────────────────────┬────────────────────────────────┘
                     │
                     ↓ For each operation
┌─────────────────────────────────────────────────────┐
│            MongoDB Payload Lookup                   │
│  MongoDBHelper.getLatestPayload(                    │
│    operationName                                    │
│  )                                                  │
│  - Retrieves stored payload                         │
│  - Includes captured request/response               │
└────────────────────┬────────────────────────────────┘
                     │
                     ↓
┌─────────────────────────────────────────────────────┐
│      RequestBuilder.buildRequest()                  │
│  - Merges Apollo + MongoDB data                     │
│  - Builds complete HTTP request                     │
│  - Includes all headers                             │
│  - Sets query, variables, operationName             │
└────────────────────┬────────────────────────────────┘
                     │\n                    ↓
┌─────────────────────────────────────────────────────┐
│   Replay Against Target Endpoint                    │
│  POST http://localhost:4000/graphql                 │
│  - Sends built request                              │
│  - Captures response                                │
│  - Records execution time                           │
│  - Determines success/failure                       │
└────────────────────┬────────────────────────────────┘
                     │
                     ↓
┌─────────────────────────────────────────────────────┐
│     ReplayOrchestrator & ReportGenerator            │
│  - Collects all results                             │
│  - Generates HTML report                            │
│  - Generates JSON report                            │
│  - Generates CSV report                             │
│  - Generates summary report                         │
└─────────────────────────────────────────────────────┘
```

## Components

### 1. ApolloHelper
**Purpose:** Fetch operations from Apollo Platform API

**Key Methods:**
```java
// Fetch all operations
List<ApolloOperation> fetchOperationsFromApollo()

// Get operations by type
List<ApolloOperation> getOperationsByType(String type)

// Get operations by error rate
List<ApolloOperation> getOperationsByErrorRate(double threshold)

// Get total count
int getTotalOperationCount()
```

**ApolloOperation Data:**
```java
id                  - Unique operation ID
name                - Operation name
type                - QUERY, MUTATION, SUBSCRIPTION
query               - GraphQL query string
variables           - Operation variables
headers             - Custom headers
executionCount      - Total executions
errorRate           - Error percentage
avgDuration         - Average execution time
lastExecuted        - Last execution timestamp
```

### 2. RequestBuilder
**Purpose:** Build complete GraphQL requests from Apollo + MongoDB data

**Key Methods:**
```java
// Build from both sources
GraphQLRequest buildRequest(Document mongoPayload, ApolloOperation apolloOp)

// Build from Apollo only
GraphQLRequest buildRequestFromApollo(ApolloOperation apolloOp)

// Validate request
boolean isValidRequest(GraphQLRequest request)
```

**GraphQLRequest Structure:**
```java
body                - JsonObject with query/variables/operationName
headers             - Map<String, Object> with HTTP headers
operationName       - Operation name
operationType       - Query/Mutation/Subscription
statusCode          - HTTP response status
responseBody        - API response
executionTimeMs     - Execution time
success             - Request succeeded
error               - Error message if failed
```

### 3. ReplayOrchestrator
**Purpose:** Main orchestration engine for replay workflow

**Key Methods:**
```java
// Main entry point
void executeReplay()

// Replay single operation
ReplayResult replayOperation(ApolloOperation apolloOperation)

// Build HTTP request
HttpRequest buildHttpRequest(GraphQLRequest graphqlRequest)

// Generate reports
void generateReports()
```

### 4. ReportGenerator
**Purpose:** Generate comprehensive test reports

**Output Formats:**
- **HTML Report** - Interactive UI with pass/fail summary, performance metrics
- **JSON Report** - Machine-readable results for CI/CD integration
- **CSV Report** - Spreadsheet format for analysis
- **Summary Report** - Text summary with key metrics

## Running the Replay

### Method 1: Maven Command

```bash
# Run replay with defaults
mvn test -Dtest=ReplayTestRunner

# Run replay with custom target URL
mvn test -Dtest=ReplayTestRunner \
  -Dtarget.graphql.url="http://localhost:4000/graphql"

# Run replay with custom MongoDB
mvn test -Dtest=ReplayTestRunner \
  -Dmongo.uri="mongodb://your-mongo:27017" \
  -Dmongo.db="graphql_operations" \
  -Dmongo.collection="payloads"

# Run replay with custom report path
mvn test -Dtest=ReplayTestRunner \
  -Dreport.path="target/my-replay-reports"

# Full command with all options
mvn test -Dtest=ReplayTestRunner \
  -Dtarget.graphql.url="http://localhost:4000/graphql" \
  -Dmongo.uri="mongodb://localhost:27017" \
  -Dmongo.db="graphql_operations" \
  -Dmongo.collection="payloads" \
  -Dreport.path="target/replay-reports"
```

### Method 2: Java Direct Execution

```java
ReplayOrchestrator orchestrator = new ReplayOrchestrator(
    "http://localhost:4000/graphql",
    "mongodb://localhost:27017",
    "graphql_operations",
    "payloads",
    "target/replay-reports"
);

orchestrator.executeReplay();
```

## Configuration

Edit `src/test/resources/karate-config.js`:

```javascript
var config = {
    // Target GraphQL endpoint for replay
    targetGraphqlUrl: 'http://localhost:4000/graphql',
    
    // Apollo Platform API
    apolloApiUrl: 'http://apollo.graphql.com/listoperations',
    
    // MongoDB configuration
    mongoUri: 'mongodb://localhost:27017',
    mongoDb: 'graphql_operations',
    mongoCollection: 'payloads',
    
    // Report path
    reportPath: 'target/replay-reports'
};
```

## Report Structure

### HTML Report (`report.html`)
```
├── Header with timestamp
├── Summary Section
│   ├── Total Tests
│   ├── Passed/Failed count
│   ├── Pass Rate
│   └── Avg Execution Time
├── Statistics
│   ├── Operations by Type
│   └── Response Time Distribution
└── Detailed Results
    └── Table with all operations and responses
```

### JSON Report (`report.json`)
```json
{
  "timestamp": "2024-06-12T10:30:00Z",
  "totalTests": 150,
  "passed": 145,
  "failed": 5,
  "passRate": 96.67,
  "avgExecutionTime": 234.5,
  "results": [
    {
      "timestamp": "...",
      "operationName": "GetUser",
      "operationType": "QUERY",
      "statusCode": 200,
      "executionTime": 150,
      "success": true,
      "error": null
    }
  ]
}
```

### CSV Report (`report.csv`)
```
Timestamp,Operation Name,Operation Type,Status Code,Execution Time (ms),Success,Error
2024-06-12 10:30:00,GetUser,QUERY,200,150,PASS,
2024-06-12 10:30:05,CreateOrder,MUTATION,200,350,PASS,
```

### Summary Report (`summary.txt`)
```
GraphQL Regression Test - Replay Summary
==========================================

Date: 2024-06-12 10:30:00
Target: http://localhost:4000/graphql

Results:
--------
Total Operations: 150
Successful: 145
Failed: 5
Pass Rate: 96.67%

Performance:
------------
Min Time: 45 ms
Max Time: 500 ms
Avg Time: 234 ms

Failed Operations:
------------------
- GetUser (QUERY): HTTP Status: 500
- CreateOrder (MUTATION): GraphQL errors in response
```

## Example Workflow

### Step 1: Setup
```bash
# Start MongoDB
docker run -d -p 27017:27017 mongo:5.0

# Initialize with sample data
mongosh < setup-mongodb.js

# Build project
mvn clean compile
```

### Step 2: Configure Target
```bash
# Start your target GraphQL endpoint
# e.g., http://localhost:4000/graphql
```

### Step 3: Run Replay
```bash
mvn test -Dtest=ReplayTestRunner \
  -Dtarget.graphql.url="http://localhost:4000/graphql"
```

### Step 4: Review Reports
```bash
# Open HTML report
open target/replay-reports/report.html

# View JSON results
cat target/replay-reports/report.json

# Import CSV to spreadsheet
open target/replay-reports/report.csv
```

## Output Example

```
=== Starting GraphQL Operations Replay ===
Target GraphQL URL: http://localhost:4000/graphql
Apollo API: http://apollo.graphql.com/listoperations
Report Path: target/replay-reports

[1/4] Fetching operations from Apollo Platform API...
✓ Fetched 150 operations from Apollo

[2/4] Connecting to MongoDB...
✓ Connected to MongoDB: mongodb://localhost:27017

[3/4] Replaying operations...

  [1/150] Replaying: GetUser (QUERY)
         ✓ Status: 200 | Time: 145ms | Success
  [2/150] Replaying: ListUsers (QUERY)
         ✓ Status: 200 | Time: 234ms | Success
  [3/150] Replaying: CreateOrder (MUTATION)
         ✓ Status: 200 | Time: 350ms | Success
  [4/150] Replaying: GetUser (QUERY)
         ✗ Status: 500 | Error: HTTP Status: 500
  ...
  [150/150] Replaying: DeleteProduct (MUTATION)
         ✓ Status: 200 | Time: 180ms | Success

[4/4] Generating reports...

=== Replay Summary ===
Total Operations: 150
Successful: 145
Failed: 5
Pass Rate: 96.67%

✓ Reports generated at: target/replay-reports
   - HTML Report: target/replay-reports/report.html
   - JSON Report: target/replay-reports/report.json
   - CSV Report: target/replay-reports/report.csv
=== Replay Completed ===
```

## Apollo API Response Format

The replay expects Apollo Platform to return operations in this format:

```json
{
  "operations": [
    {
      "id": "op-123",
      "operationName": "GetUser",
      "operationType": "QUERY",
      "query": "query GetUser($id: ID!) { user(id: $id) { id name email } }",
      "variables": {
        "id": "user-123"
      },
      "headers": {
        "Authorization": "Bearer token",
        "X-Custom-Header": "value"
      },
      "executionCount": 1000,
      "errorRate": 0.02,
      "avgDuration": 145.5,
      "lastExecuted": "2024-06-12T10:30:00Z"
    },
    ...
  ]
}
```

## MongoDB Payload Format

Payloads stored in MongoDB should follow this structure:

```json
{
  "operationName": "GetUser",
  "query": "query GetUser($id: ID!) { user(id: $id) { id name email } }",
  "variables": {
    "id": "user-123"
  },
  "headers": {
    "Authorization": "Bearer token"
  },
  "response": {
    "user": {
      "id": "user-123",
      "name": "John Doe",
      "email": "john@example.com"
    }
  },
  "timestamp": ISODate("2024-06-12T10:30:00Z"),
  "status": "SUCCESS"
}
```

## Troubleshooting

### Apollo API Connection Failed
```
Error: Failed to fetch from Apollo API. Status: 404

Solution:
- Verify Apollo API endpoint: http://apollo.graphql.com/listoperations
- Check network connectivity
- Verify API credentials if required
```

### MongoDB Connection Failed
```
Error: Failed to connect to MongoDB

Solution:
- Start MongoDB: docker run -d -p 27017:27017 mongo:5.0
- Verify URI in configuration
- Check MongoDB is accessible on configured port
```

### Target Endpoint Errors
```
Error: HTTP Status: 500

Solution:
- Verify target endpoint is running
- Check target endpoint logs for errors
- Verify request payload is valid
- Check target endpoint can handle the operation
```

### No Operations Found
```
Error: Fetched 0 operations from Apollo

Solution:
- Verify Apollo API is returning data
- Check Apollo API endpoint configuration
- Verify API has operations configured
```

## Performance Optimization

### Parallel Processing (Future Enhancement)
```bash
# Run operations in parallel (when implemented)
mvn test -Dtest=ReplayTestRunner -Dthreads=5
```

### Filtering Operations
```java
// Replay only QUERY operations
List<ApolloOperation> queries = ApolloHelper.getOperationsByType("QUERY");

// Replay only high-error operations
List<ApolloOperation> errors = ApolloHelper.getOperationsByErrorRate(0.05);
```

## Integration with CI/CD

### GitHub Actions Example
```yaml
- name: Run GraphQL Replay Tests
  run: |
    mvn test -Dtest=ReplayTestRunner \
      -Dtarget.graphql.url="https://staging.example.com/graphql"
      
- name: Upload Reports
  if: always()
  uses: actions/upload-artifact@v2
  with:
    name: replay-reports
    path: target/replay-reports/
```

## Best Practices

1. **Run Before Deployment**
   - Verify all operations work before deploying
   
2. **Monitor Trends**
   - Compare pass rates across different versions
   - Track response time improvements
   
3. **Investigate Failures**
   - Review HTML report for failed operations
   - Check target endpoint logs
   - Verify Apollo API data is current
   
4. **Update Payloads**
   - Keep MongoDB payloads up-to-date
   - Re-capture when API changes
   - Archive old payloads for comparison

## Resources

- [Apollo Platform GraphQL API](http://apollo.graphql.com)
- [MongoDB Query Language](https://docs.mongodb.com/manual/crud/)
- [GraphQL Over HTTP](https://graphql.org/learn/)
