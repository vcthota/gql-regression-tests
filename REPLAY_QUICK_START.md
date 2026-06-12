# GraphQL Replay - Quick Start Guide

## 5-Minute Setup

### 1. Start MongoDB
```bash
docker run -d -p 27017:27017 --name mongodb mongo:5.0

# Verify
mongosh --eval "db.adminCommand('ping')"
```

### 2. Initialize Database
```bash
mongosh < setup-mongodb.js
```

### 3. Run Replay
```bash
mvn test -Dtest=ReplayTestRunner \
  -Dtarget.graphql.url="http://localhost:4000/graphql"
```

### 4. View Results
```bash
# Open HTML report
open target/replay-reports/report.html

# Or view JSON
cat target/replay-reports/report.json
```

---

## What Happens During Replay?

```
1. Fetches all operations from Apollo Platform API
   └─> http://apollo.graphql.com/listoperations

2. For each operation:
   ├─ Looks up payload in MongoDB
   ├─ Builds complete request (headers + body)
   └─ Replays against http://localhost:4000/graphql

3. Collects results:
   ├─ HTTP status code
   ├─ Execution time
   └─ Success/failure

4. Generates reports:
   ├─ report.html    (Interactive UI)
   ├─ report.json    (Machine-readable)
   ├─ report.csv     (Spreadsheet)
   └─ summary.txt    (Text summary)
```

---

## Common Commands

### Run with Defaults
```bash
mvn test -Dtest=ReplayTestRunner
```

### Custom Target URL
```bash
mvn test -Dtest=ReplayTestRunner \
  -Dtarget.graphql.url="http://my-graphql:4000/graphql"
```

### Custom MongoDB
```bash
mvn test -Dtest=ReplayTestRunner \
  -Dmongo.uri="mongodb://my-mongo:27017" \
  -Dmongo.db="graphql_test" \
  -Dmongo.collection="operations"
```

### Custom Report Path
```bash
mvn test -Dtest=ReplayTestRunner \
  -Dreport.path="my-reports"
```

### All Options
```bash
mvn test -Dtest=ReplayTestRunner \
  -Dtarget.graphql.url="http://localhost:4000/graphql" \
  -Dmongo.uri="mongodb://localhost:27017" \
  -Dmongo.db="graphql_operations" \
  -Dmongo.collection="payloads" \
  -Dreport.path="target/replay-reports"
```

---

## Understanding the Reports

### HTML Report
**Location:** `target/replay-reports/report.html`

Shows:
- ✅ Summary (Total, Pass/Fail, Pass Rate)
- 📊 Statistics (By Type, Response Times)
- 📋 Detailed Results (All operations with status)
- 🔗 Clickable links to view responses

### JSON Report
**Location:** `target/replay-reports/report.json`

Perfect for:
- CI/CD integration
- Automated analysis
- Trend tracking
- Dashboard population

### CSV Report
**Location:** `target/replay-reports/report.csv`

Can be imported to:
- Excel / Google Sheets
- Grafana dashboards
- Data analysis tools

### Summary Report
**Location:** `target/replay-reports/summary.txt`

Quick overview with:
- Pass/fail counts
- Performance metrics
- Failed operations list

---

## Example Output

```
=== Starting GraphQL Operations Replay ===
Target GraphQL URL: http://localhost:4000/graphql
Apollo API: http://apollo.graphql.com/listoperations
Report Path: target/replay-reports

[1/4] Fetching operations from Apollo Platform API...
✓ Fetched 42 operations from Apollo

[2/4] Connecting to MongoDB...
✓ Connected to MongoDB: mongodb://localhost:27017

[3/4] Replaying operations...

  [1/42] Replaying: GetUser (QUERY)
         ✓ Status: 200 | Time: 145ms | Success
  [2/42] Replaying: ListUsers (QUERY)
         ✓ Status: 200 | Time: 234ms | Success
  [3/42] Replaying: CreateOrder (MUTATION)
         ✓ Status: 200 | Time: 350ms | Success
  ...
  [42/42] Replaying: DeleteProduct (MUTATION)
         ✓ Status: 200 | Time: 180ms | Success

[4/4] Generating reports...

=== Replay Summary ===
Total Operations: 42
Successful: 41
Failed: 1
Pass Rate: 97.62%

✓ Reports generated at: target/replay-reports
   - HTML Report: target/replay-reports/report.html
   - JSON Report: target/replay-reports/report.json
   - CSV Report: target/replay-reports/report.csv
=== Replay Completed ===
```

---

## Troubleshooting

### Problem: "Failed to fetch from Apollo API"
**Solution:**
```bash
# Check if Apollo API is accessible
curl http://apollo.graphql.com/listoperations

# If URL is different, update it in pom.xml or environment
```

### Problem: "Failed to connect to MongoDB"
**Solution:**
```bash
# Start MongoDB
docker run -d -p 27017:27017 mongo:5.0

# Or verify it's running
mongosh --eval "db.adminCommand('ping')"
```

### Problem: "Fetched 0 operations from Apollo"
**Solution:**
```bash
# Verify Apollo API has data
curl http://apollo.graphql.com/listoperations | jq '.operations | length'

# Check if operations are populated in Apollo
```

### Problem: "Target endpoint errors"
**Solution:**
```bash
# 1. Verify endpoint is running
curl http://localhost:4000/graphql -X POST -H "Content-Type: application/json" -d '{"query":"{ __typename }"}'

# 2. Check target endpoint logs
# 3. Verify MongoDB payloads are correct
mongosh graphql_operations --eval "db.payloads.findOne()"
```

---

## Configuration Reference

**Default Configuration** (`karate-config.js`):
```javascript
targetGraphqlUrl: 'http://localhost:4000/graphql'
apolloApiUrl: 'http://apollo.graphql.com/listoperations'
mongoUri: 'mongodb://localhost:27017'
mongoDb: 'graphql_operations'
mongoCollection: 'payloads'
reportPath: 'target/replay-reports'
```

**Override with Environment Variables:**
```bash
export TARGET_GRAPHQL_URL="http://my-server:4000/graphql"
export MONGO_URI="mongodb://my-mongo:27017"
export REPORT_PATH="my-reports"

mvn test -Dtest=ReplayTestRunner
```

---

## Integration Examples

### GitHub Actions
```yaml
- name: Run GraphQL Replay
  run: mvn test -Dtest=ReplayTestRunner

- name: Upload Reports
  if: always()
  uses: actions/upload-artifact@v2
  with:
    name: replay-reports
    path: target/replay-reports/
```

### GitLab CI
```yaml
test:replay:
  image: maven:3.8-jdk-11
  services:
    - mongo:5.0
  script:
    - mvn test -Dtest=ReplayTestRunner
  artifacts:
    paths:
      - target/replay-reports/
    when: always
```

---

## Workflow Lifecycle

```
START
  │
  ├─► Fetch Operations from Apollo API
  │     └─► Parse response into ApolloOperation objects
  │
  ├─► Loop through each operation
  │     │
  │     ├─► Look up payload in MongoDB
  │     │
  │     ├─► Build complete request
  │     │     ├─ Query
  │     │     ├─ Variables
  │     │     ├─ Headers
  │     │     └─ Operation Name
  │     │
  │     ├─► Execute against target endpoint
  │     │     ├─ Send HTTP POST request
  │     │     ├─ Capture response
  │     │     ├─ Record execution time
  │     │     └─ Determine success/failure
  │     │
  │     └─► Add to results collection
  │
  ├─► Generate reports
  │     ├─ HTML report
  │     ├─ JSON report
  │     ├─ CSV report
  │     └─ Summary report
  │
  └─► END
```

---

## Performance Tips

1. **Run during off-peak hours**
   - Minimize impact on production

2. **Monitor target endpoint**
   - Watch for resource usage spikes
   - Check response times

3. **Update payloads regularly**
   - Keep MongoDB data current
   - Re-capture after schema changes

4. **Analyze reports**
   - Identify slow operations
   - Fix errors before next run

---

## Key Components

| Component | Purpose |
|-----------|---------|
| `ApolloHelper` | Fetch operations from Apollo API |
| `RequestBuilder` | Build complete requests with headers/body |
| `ReplayOrchestrator` | Main replay execution engine |
| `ReportGenerator` | Generate HTML/JSON/CSV reports |
| `MongoDBHelper` | Lookup payloads and manage DB |

---

## Next Steps

- 📖 Read [REPLAY_GUIDE.md](REPLAY_GUIDE.md) for detailed documentation
- 🔧 Customize configuration for your endpoints
- 📊 Integrate reports into your dashboard
- 🚀 Add to CI/CD pipeline
- 📈 Track metrics over time

---

**Happy Replaying!** 🎉
