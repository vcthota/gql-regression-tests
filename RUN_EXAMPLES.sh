#!/bin/bash

# GraphQL Regression Test Suite - Run Examples
# Examples of different ways to run the test suite

echo "=== GraphQL Regression Test Suite - Run Examples ==="
echo ""

# Color codes
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 1. Basic test run
echo -e "${BLUE}1. Run all tests${NC}"
echo "Command: mvn test"
echo "Usage: Execute all feature files"
echo ""

# 2. Run specific feature
echo -e "${BLUE}2. Run specific feature file${NC}"
echo "Command: mvn test -Dkarate.options=\"classpath:features/operations.feature\""
echo "Usage: Run only operations.feature"
echo ""

# 3. Run with tags
echo -e "${BLUE}3. Run tests with tags${NC}"
echo "Command: mvn test -Dkarate.options=\"--tags @operations\""
echo "Usage: Run tests tagged with @operations"
echo ""
echo "Command: mvn test -Dkarate.options=\"--tags ~@slow\""
echo "Usage: Run tests excluding @slow tag"
echo ""

# 4. Parallel execution
echo -e "${BLUE}4. Parallel test execution${NC}"
echo "Command: mvn test -Dkarate.options=\"--threads 5\""
echo "Usage: Run tests with 5 threads"
echo ""

# 5. Repeat tests (load test)
echo -e "${BLUE}5. Load testing - repeat tests${NC}"
echo "Command: mvn test -Dkarate.options=\"--threads 5 --repeat 100\""
echo "Usage: Run each test 100 times across 5 threads"
echo ""

# 6. Environment-specific
echo -e "${BLUE}6. Run with specific environment${NC}"
echo "Command: mvn test -Dkarate.env=staging"
echo "Usage: Run with staging configuration"
echo ""
echo "Command: mvn test -Dkarate.env=production"
echo "Usage: Run with production configuration"
echo ""

# 7. Generate reports
echo -e "${BLUE}7. Generate HTML reports${NC}"
echo "Command: mvn test -Dkarate.options=\"--plugin html:target/karate-reports\""
echo "Usage: Generate detailed HTML report"
echo ""

# 8. Dry run (no execution)
echo -e "${BLUE}8. Dry run - validate without execution${NC}"
echo "Command: mvn test -Dkarate.options=\"--dryrun\""
echo "Usage: Validate syntax without running"
echo ""

# 9. Debug mode
echo -e "${BLUE}9. Debug mode${NC}"
echo "Command: mvn -Dmaven.surefire.debug test"
echo "Usage: Debug with Java debugger"
echo ""

# 10. Verbose output
echo -e "${BLUE}10. Verbose test output${NC}"
echo "Command: mvn test -X"
echo "Usage: Show detailed Maven output"
echo ""

# 11. Specific test scenarios
echo -e "${BLUE}11. Run specific scenario${NC}"
echo "Command: mvn test -Dkarate.options=\"classpath:features/operations.feature -l 'Verify operations list'\""
echo "Usage: Run specific scenario by name"
echo ""

# 12. Custom report location
echo -e "${BLUE}12. Custom report location${NC}"
echo "Command: mvn test -Dkarate.options=\"--plugin html:/path/to/reports\""
echo "Usage: Generate reports in custom directory"
echo ""

# 13. MongoDB specific
echo -e "${BLUE}13. Setup MongoDB for tests${NC}"
echo "Command: mongosh < setup-mongodb.js"
echo "Usage: Initialize MongoDB with sample data"
echo ""

# 14. Verify MongoDB
echo -e "${BLUE}14. Verify MongoDB setup${NC}"
echo "Command: mongosh graphql_operations --eval \"db.getCollectionNames()\""
echo "Usage: Check if collections are created"
echo ""

# 15. Clean MongoDB
echo -e "${BLUE}15. Clean MongoDB payloads${NC}"
echo "Command: mongosh graphql_operations --eval \"db.payloads.deleteMany({})\""
echo "Usage: Clear all test payloads"
echo ""

# 16. Maven clean
echo -e "${BLUE}16. Clean build artifacts${NC}"
echo "Command: mvn clean"
echo "Usage: Remove target directory"
echo ""

# 17. Build without running tests
echo -e "${BLUE}17. Build without tests${NC}"
echo "Command: mvn clean package -DskipTests"
echo "Usage: Build project without test execution"
echo ""

# 18. Install dependencies
echo -e "${BLUE}18. Install dependencies${NC}"
echo "Command: mvn dependency:resolve"
echo "Usage: Download all project dependencies"
echo ""

# 19. View test reports
echo -e "${BLUE}19. View test reports${NC}"
echo "Command: open target/karate-reports/index.html"
echo "Usage: Open HTML report in browser"
echo ""

# 20. Check project structure
echo -e "${BLUE}20. Verify project structure${NC}"
echo "Command: find src -type f | head -20"
echo "Usage: List project files"
echo ""

echo ""
echo -e "${GREEN}=== Common Usage Patterns ===${NC}"
echo ""

echo -e "${YELLOW}Quick Test Run:${NC}"
echo "  mvn clean test"
echo ""

echo -e "${YELLOW}Full Test Suite with Reports:${NC}"
echo "  mvn clean test -Dkarate.options=\"--plugin html:target/karate-reports\""
echo ""

echo -e "${YELLOW}Load Testing (100 requests, 5 threads):${NC}"
echo "  mvn test -Dkarate.options=\"--threads 5 --repeat 100\""
echo ""

echo -e "${YELLOW}Staging Environment:${NC}"
echo "  mvn test -Dkarate.env=staging"
echo ""

echo -e "${YELLOW}CI/CD Pipeline:${NC}"
echo "  mvn clean test -DskipITs=false"
echo ""

echo -e "${GREEN}For more information, see:${NC}"
echo "  - README.md - Complete documentation"
echo "  - TESTING_GUIDE.md - Testing patterns"
echo "  - QUICK_REFERENCE.md - Quick commands"
echo ""
