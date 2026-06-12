# GraphQL Regression Test Suite - Skills & Capabilities

## 🎯 Core Skills

### 1. **Dynamic Operation Fetching**
Automatically retrieve all GraphQL operations from Apollo Platform API without manual maintenance.

**What It Does:**
- Connects to Apollo Platform API endpoint
- Fetches complete operation metadata (name, type, query, variables, headers)
- Parses JSON response into structured objects
- Caches operations for the test run

**Usage:**
```bash
mvn test -Dtest=ReplayTestRunner
```

**Configuration:**
```javascript
// karate-config.js
apolloApiUrl: 'http://apollo.graphql.com/listoperations'
```

**Example Output:**
```
[1/4] Fetching operations from Apollo Platform API...
✓ Fetched 42 operations from Apollo
```

---

### 2. **MongoDB Payload Lookup**
Retrieve historical request/response payloads from MongoDB to build realistic test requests.

**What It Does:**
- Connects to MongoDB database
- Queries payloads collection by operation name
- Retrieves latest payload for each operation
- Handles missing payloads gracefully

**Usage:**
```java
Document payload = MongoDBHelper.getLatestPayload(
    mongoDb,
    mongoCollection,
    operationName
)
```

**MongoDB Schema:**
```json
{
  "operationName": "GetUser",
  "query": "query GetUser($id: ID!) { user(id: $id) { id name } }",
  "variables": {"id": "123"},
  "response": {...},
  "timestamp": "2024-06-12T10:30:00Z",
  "headers": {...}
}
```

**Configuration:**
```bash
-Dmongo.uri="mongodb://localhost:27017"
-Dmongo.db="graphql_operations"
-Dmongo.collection="payloads"
```

---

### 3. **Intelligent Request Building**
Merge Apollo operation data with MongoDB payloads to construct complete GraphQL requests.

**What It Does:**
- Combines Apollo operation metadata with MongoDB payload data
- Merges HTTP headers from both sources
- Validates request structure
- Builds proper GraphQL POST body
- Preserves variables and operation context

**Components Merged:**
```
Apollo Operation          MongoDB Payload
├─ query                  ├─ variables
├─ variables              ├─ request headers
├─ operationName          ├─ historical context
└─ headers                └─ timing info

         ↓ RequestBuilder.buildRequest()

Complete GraphQL Request
├─ query
├─ variables
├─ operationName
└─ headers (merged)
```

**Usage:**
```java
GraphQLRequest request = RequestBuilder.buildRequest(
    mongoPayload,
    apolloOperation
)
```

**Validation:**
- Checks query exists
- Validates variables are JSON-compatible
- Ensures headers are properly formatted

---

### 4. **Target Endpoint Replay**
Execute replayed requests against your GraphQL endpoint and capture responses.

**What It Does:**
- Creates HTTP POST requests with complete headers
- Sends requests to target GraphQL endpoint
- Captures HTTP status codes
- Records response body
- Measures execution time
- Distinguishes success from errors

**Supports:**
- ✅ Standard GraphQL queries
- ✅ Mutations
- ✅ Custom HTTP headers
- ✅ Subscriptions (setup)
- ✅ Batch requests

**Execution Details:**
```
Request → HTTP POST → Target GraphQL Endpoint
                           ↓
            ┌──────────────┼──────────────┐
            │              │              │
         Status 200     Status 4xx      Status 5xx
            ↓              ↓              ↓
        Check for      Error            Error
        GraphQL        Response         Response
        errors           ↓              ↓
            │              │              │
            ↓              ↓              ↓
        Success         Failed         Failed
```

**Configuration:**
```bash
-Dtarget.graphql.url="http://localhost:4000/graphql"
```

---

### 5. **Multi-Format Report Generation**
Generate comprehensive reports in multiple formats for analysis and integration.

#### 5.1 **Interactive HTML Report**
Rich, browser-based dashboard with interactive UI.

**Includes:**
- ✅ Pass/fail summary with visual indicators
- ✅ Performance statistics
- ✅ Distribution charts
- ✅ Detailed results table
- ✅ Clickable response viewer
- ✅ Search and filter
- ✅ Color-coded status

**Example Structure:**
```html
┌─ Header
│  └─ GraphQL Regression Test Report
├─ Summary Section
│  ├─ Total: 42
│  ├─ Passed: 41 ✓
│  ├─ Failed: 1 ✗
│  ├─ Pass Rate: 97.62%
│  └─ Avg Time: 234ms
├─ Statistics
│  ├─ By Type (QUERY/MUTATION)
│  ├─ Response Distribution
│  └─ Performance Breakdown
└─ Detailed Results
   └─ Searchable table with modal viewer
```

#### 5.2 **Machine-Readable JSON Report**
Structured data for programmatic analysis and CI/CD integration.

**Example:**
```json
{
  "timestamp": "2024-06-12T10:30:00Z",
  "version": "1.0",
  "environment": "production",
  "summary": {
    "totalTests": 42,
    "passed": 41,
    "failed": 1,
    "passRate": 97.62,
    "avgExecutionTime": 234.5,
    "minExecutionTime": 45,
    "maxExecutionTime": 500
  },
  "results": [
    {
      "timestamp": "2024-06-12T10:30:01Z",
      "operationName": "GetUser",
      "operationType": "QUERY",
      "statusCode": 200,
      "executionTime": 145,
      "success": true,
      "error": null,
      "headers": {...},
      "requestBody": {...},
      "responseBody": {...}
    }
    // ... more results
  ],
  "statistics": {
    "byType": {
      "QUERY": {
        "total": 30,
        "passed": 29,
        "failed": 1,
        "passRate": 96.67,
        "avgTime": 210
      },
      "MUTATION": {
        "total": 12,
        "passed": 12,
        "failed": 0,
        "passRate": 100,
        "avgTime": 280
      }
    },
    "responseDistribution": {
      "200": 41,
      "500": 1,
      "400": 0
    }
  }
}
```

#### 5.3 **Spreadsheet-Compatible CSV Report**
Easy import into Excel, Google Sheets, or data analysis tools.

**Columns:**
```csv
Timestamp,Operation Name,Type,Status Code,Execution Time (ms),Success,Error
2024-06-12 10:30:01,GetUser,QUERY,200,145,PASS,
2024-06-12 10:30:02,ListUsers,QUERY,200,234,PASS,
2024-06-12 10:30:03,CreateOrder,MUTATION,200,350,PASS,
2024-06-12 10:30:04,UpdateProduct,MUTATION,500,180,FAIL,Internal Server Error
```

**Perfect For:**
- Trend analysis
- Performance tracking
- Data visualization
- Historical comparison

#### 5.4 **Summary Text Report**
Quick overview in plain text format.

**Example:**
```
═════════════════════════════════════════════
    GraphQL Regression Test - Replay Summary
═════════════════════════════════════════════

Test Summary
────────────
Total Operations:    42
Successful:         41
Failed:              1
Pass Rate:       97.62%

Performance Metrics
────────────────────
Min Execution Time:   45 ms
Max Execution Time:  500 ms
Avg Execution Time:  234 ms

Response Code Distribution
────────────────────────────
200 OK:              41
500 Internal Error:   1
400 Bad Request:      0

Failed Operations
──────────────────
1. GetUser (QUERY)
   Status: 500
   Error: Internal Server Error

═════════════════════════════════════════════
```

**Output Locations:**
```bash
target/replay-reports/
├── report.html          # Interactive HTML (primary)
├── report.json          # Machine-readable JSON
├── report.csv           # Spreadsheet format
└── summary.txt          # Plain text summary
```

---

### 6. **Performance Metrics Collection**
Automatically capture and report execution performance data.

**Captured Metrics:**
- ✅ Individual operation execution time (ms)
- ✅ Minimum time across all operations
- ✅ Maximum time across all operations
- ✅ Average execution time
- ✅ Performance distribution
- ✅ Trend analysis (over time)

**Usage:**
```java
ReplayResult result = replayOperation(operation);
// result.executionTimeMs contains the metric

// Reports include performance breakdown
ReportGenerator.generateHtmlReport();
// Generates performance statistics section
```

**Aggregation:**
```
Operation Times:
├─ GetUser: 145ms
├─ ListUsers: 234ms
├─ CreateOrder: 350ms
├─ UpdateProduct: 180ms
└─ DeleteItem: 89ms

Aggregate:
├─ Min: 89ms
├─ Max: 350ms
├─ Avg: 199.6ms
└─ Median: 180ms
```

---

### 7. **Error Tracking & Reporting**
Comprehensive error capture with context for debugging.

**Captures:**
- ✅ HTTP status codes
- ✅ GraphQL error responses
- ✅ Network errors
- ✅ Malformed responses
- ✅ Timeout errors
- ✅ Connection errors

**Error Categories:**
```
Network Errors
├─ Connection timeout
├─ Read timeout
└─ Connection refused

HTTP Errors
├─ 4xx Client errors
│  ├─ 400 Bad Request
│  ├─ 401 Unauthorized
│  └─ 404 Not Found
└─ 5xx Server errors
   ├─ 500 Internal Server Error
   └─ 503 Service Unavailable

GraphQL Errors
├─ Parse errors
├─ Query validation errors
├─ Execution errors
└─ Custom resolver errors
```

**Error Report:**
```json
{
  "operationName": "GetUser",
  "statusCode": 500,
  "success": false,
  "error": "Internal Server Error",
  "errorDetails": {
    "message": "User not found",
    "path": ["user"],
    "locations": [{"line": 2, "column": 3}]
  },
  "timestamp": "2024-06-12T10:30:04Z",
  "executionTime": 180,
  "requestBody": {...},
  "responseBody": {...}
}
```

---

### 8. **Environment-Specific Testing**
Support multiple environments with different configurations.

**Environments:**
```javascript
// Local Development
baseUrl: 'http://localhost:8080'
targetGraphqlUrl: 'http://localhost:4000/graphql'
mongoUri: 'mongodb://localhost:27017'

// Staging
baseUrl: 'https://staging-graphql-router.example.com'
targetGraphqlUrl: 'https://staging-graphql-router.example.com/graphql'
mongoUri: 'mongodb://staging-mongo.example.com:27017'

// Production
baseUrl: 'https://graphql-router.example.com'
targetGraphqlUrl: 'https://graphql-router.example.com/graphql'
mongoUri: 'mongodb://prod-mongo.example.com:27017'
```

**Usage:**
```bash
# Local testing
mvn test -Dkarate.env=local

# Staging validation
mvn test -Dkarate.env=staging -Dtest=ReplayTestRunner

# Production verification
mvn test -Dkarate.env=production -Dtest=ReplayTestRunner
```

---

### 9. **Batch Operation Execution**
Process multiple operations efficiently in a single run.

**Execution Flow:**
```
Operation 1 → Fetch from Apollo → Lookup MongoDB → Build Request → Replay → Record Result
Operation 2 → Fetch from Apollo → Lookup MongoDB → Build Request → Replay → Record Result
...
Operation N → Fetch from Apollo → Lookup MongoDB → Build Request → Replay → Record Result

All Results → Aggregate Statistics → Generate Reports
```

**Scalability:**
- ✅ Sequential processing (current)
- ✅ Ready for parallel execution (future enhancement)
- ✅ Handles 100+ operations efficiently
- ✅ Memory-efficient streaming of results

**Example Output:**
```
[3/42] Replaying: CreateOrder (MUTATION)
       ✓ Status: 200 | Time: 350ms | Success
[4/42] Replaying: ListProducts (QUERY)
       ✓ Status: 200 | Time: 234ms | Success
```

---

### 10. **CI/CD Integration**
Designed for automated testing in continuous integration pipelines.

**GitHub Actions Example:**
```yaml
- name: Run GraphQL Regression Tests
  run: |
    mvn test -Dtest=ReplayTestRunner \
      -Dtarget.graphql.url="${{ secrets.GRAPHQL_URL }}" \
      -Dmongo.uri="${{ secrets.MONGO_URI }}"
    
- name: Upload Reports
  uses: actions/upload-artifact@v2
  with:
    name: replay-reports
    path: target/replay-reports/

- name: Fail if tests failed
  run: |
    grep -q '"passed": false' target/replay-reports/report.json && exit 1
    exit 0
```

**GitLab CI Example:**
```yaml
regression_tests:
  script:
    - mvn test -Dtest=ReplayTestRunner
  artifacts:
    paths:
      - target/replay-reports/
    reports:
      junit: target/replay-reports/report.json
```

**Exit Codes:**
- `0` - All tests passed
- `1` - One or more tests failed
- `2` - Configuration error
- `3` - MongoDB connection error

---

## 🎨 Traditional BDD Testing (Karate)

Beyond replay, the suite includes 17 traditional BDD tests:

### Operations Testing (6 scenarios)
- ✅ Endpoint accessibility
- ✅ Fetch operations list
- ✅ Field structure validation
- ✅ Query by operation ID
- ✅ Status filtering
- ✅ Pagination

### MongoDB Integration (6 scenarios)
- ✅ Payload capture
- ✅ Structure validation
- ✅ Batch verification
- ✅ API vs MongoDB comparison
- ✅ Timing metrics
- ✅ Error handling

### Performance Testing (5 scenarios)
- ✅ Single operation timing
- ✅ Bulk query performance
- ✅ Complex query timing
- ✅ Concurrent load testing
- ✅ Data consistency

---

## 🔧 Configuration & Customization

### Configurable Parameters

**Endpoint Configuration:**
```javascript
baseUrl: 'http://your-graphql-router:8080'
targetGraphqlUrl: 'http://your-target:4000/graphql'
apolloApiUrl: 'http://apollo.graphql.com/listoperations'
```

**MongoDB Configuration:**
```bash
-Dmongo.uri="mongodb://your-mongo:27017"
-Dmongo.db="your_database"
-Dmongo.collection="your_collection"
```

**Report Configuration:**
```bash
-Dreport.path="target/replay-reports"
```

**Timeout Configuration:**
```javascript
timeout: 30000  // 30 second timeout
```

---

## 📊 Reporting Capabilities

### Real-Time Feedback
- Console output with progress indicators
- Immediate error notification
- Live status updates

### Historical Tracking
- Timestamped results
- Trend analysis potential
- Report archiving

### Data Portability
- JSON for programmatic access
- CSV for spreadsheet analysis
- HTML for human review
- Text for quick reference

---

## 🚀 Advanced Features

### Header Management
- Extracts headers from Apollo operations
- Merges headers from MongoDB payloads
- Applies headers to HTTP requests
- Validates header format

### Variable Handling
- Preserves GraphQL variables
- Merges variable sets
- Validates JSON compatibility
- Handles null/undefined values

### Response Validation
- Checks HTTP status codes
- Validates response schema
- Detects GraphQL errors
- Captures full response body

---

## ✨ Key Differentiators

| Feature | Traditional | Replay |
|---------|-------------|--------|
| Operation Management | Manual | Dynamic (Apollo) |
| Payload Data | Hardcoded | MongoDB Lookup |
| Request Building | Template | Intelligent Merge |
| Scalability | Limited | High |
| Reporting | HTML only | HTML/JSON/CSV/Text |
| Error Tracking | Basic | Comprehensive |
| Performance Metrics | Manual | Automatic |
| CI/CD Ready | Yes | Yes |

---

## 🎯 Use Cases

### 1. Regression Testing
Execute all operations against new builds to detect breaking changes.

### 2. Performance Monitoring
Track operation execution times and identify performance regressions.

### 3. Compliance Verification
Ensure all operations respond correctly with proper headers.

### 4. Data Validation
Verify responses match expected schema and data format.

### 5. Integration Testing
Test complete flow from operation definition to execution.

### 6. Production Monitoring
Schedule regular replay runs to monitor production health.

### 7. Capacity Planning
Use performance data to identify scalability constraints.

### 8. Debugging
Replay operations locally to reproduce and fix issues.

---

## 📈 Metrics & Analytics

### Aggregated Metrics
- Total operations tested
- Pass/fail counts and rates
- Average execution time
- Performance distribution
- Error frequency

### Per-Operation Metrics
- Individual execution time
- Success/failure status
- Error messages
- Response codes
- Header validation

### Trend Metrics (with archival)
- Pass rate over time
- Performance trending
- Error trend analysis
- Regression detection

---

## 🔒 Security Considerations

- No credentials stored in code
- Environment variables for sensitive data
- Supports HTTPS endpoints
- Header security preservation
- Response body sanitization (in logs)

---

## 🎓 Learning Resources

All features are documented in:
- **REPLAY_QUICK_START.md** - Quick start
- **REPLAY_GUIDE.md** - Complete workflow
- **TESTING_GUIDE.md** - Test patterns (50+)
- **Examples** - Working code samples

---

## 🚀 Summary

This suite provides **10 core skills**:

1. ✅ Dynamic operation fetching (Apollo API)
2. ✅ MongoDB payload lookup
3. ✅ Intelligent request building
4. ✅ Target endpoint replay
5. ✅ Multi-format reporting (4 formats)
6. ✅ Performance metrics collection
7. ✅ Comprehensive error tracking
8. ✅ Environment-specific testing
9. ✅ Batch operation execution
10. ✅ CI/CD integration

**Plus 17 traditional BDD tests** covering operations, verification, and performance.

**Result:** A production-ready GraphQL regression testing system with zero manual operation maintenance.

---

**Ready to use. Zero setup required beyond Docker + MongoDB.**
