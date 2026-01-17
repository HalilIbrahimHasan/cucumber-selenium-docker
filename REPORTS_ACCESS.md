# How to Access Reports in Docker Containers

## Report Locations

### Inside the Container
- **HTML Report**: `/app/target/cucumber-reports/html/index.html`
- **JSON Report**: `/app/target/cucumber-reports/cucumber.json`

### On Host Machine (via volume mount)
- **HTML Report**: `./reports/html/index.html`
- **JSON Report**: `./reports/cucumber.json`

---

## Method 1: Access Reports While Container is Running

### Step 1: Find the container name/ID
```bash
docker ps
# Look for container named: cucumber-selenium-docker-tests-1
```

### Step 2: Execute into the container
```bash
docker exec -it cucumber-selenium-docker-tests-1 sh
```

### Step 3: Navigate to reports directory
```bash
cd /app/target/cucumber-reports
ls -la
```

### Step 4: View reports
```bash
# List files
ls -lh

# View JSON report
cat cucumber.json

# Check HTML report exists
ls -lh html/
```

---

## Method 2: Copy Reports from Container (After Tests Complete)

### Copy reports from stopped container
```bash
# Find container ID
docker ps -a | grep tests

# Copy HTML report
docker cp cucumber-selenium-docker-tests-1:/app/target/cucumber-reports/html/index.html ./reports/html/index.html

# Copy JSON report
docker cp cucumber-selenium-docker-tests-1:/app/target/cucumber-reports/cucumber.json ./reports/cucumber.json

# Or copy entire directory
docker cp cucumber-selenium-docker-tests-1:/app/target/cucumber-reports ./reports-from-container
```

---

## Method 3: View Reports Directly (One-liner)

### View JSON report
```bash
docker exec cucumber-selenium-docker-tests-1 cat /app/target/cucumber-reports/cucumber.json
```

### List report files
```bash
docker exec cucumber-selenium-docker-tests-1 ls -lh /app/target/cucumber-reports/
```

### Check if HTML report exists
```bash
docker exec cucumber-selenium-docker-tests-1 ls -lh /app/target/cucumber-reports/html/
```

---

## Method 4: Keep Container Running After Tests

To keep the container running after tests complete, modify `docker-compose.yml`:

```yaml
command:
  - sh
  - -c
  - |
    echo 'Verifying Selenium is ready...'
    sleep 2
    HTTP_CODE=$$(curl -s -o /dev/null -w '%{http_code}' http://chrome:4444/status 2>/dev/null || echo '000')
    if [ "$$HTTP_CODE" != '200' ]; then
      echo "WARNING: Selenium status check returned HTTP $$HTTP_CODE, but proceeding anyway..."
      curl -v http://chrome:4444/status || true
    else
      echo 'Selenium is ready ✅'
    fi
    mvn test
    echo 'Tests completed. Container will stay running for 5 minutes...'
    sleep 300  # Keep container alive for 5 minutes
```

Then run:
```bash
docker compose up --build
# In another terminal:
docker exec -it cucumber-selenium-docker-tests-1 sh
```

---

## Method 5: Access Reports via Volume Mount (Current Setup)

Since you have a volume mount configured, reports are **automatically** available on your host:

```bash
# View reports on host (no need to access container)
ls -lh reports/
cat reports/cucumber.json
open reports/html/index.html  # macOS
```

The volume mount in `docker-compose.yml`:
```yaml
volumes:
  - ./reports:/app/target/cucumber-reports
```

This means:
- Reports generated at `/app/target/cucumber-reports` inside container
- Are automatically available at `./reports` on your host machine
- **No need to copy files manually!**

---

## Quick Reference Commands

```bash
# 1. List all containers
docker ps -a

# 2. Execute into tests container
docker exec -it cucumber-selenium-docker-tests-1 sh

# 3. View reports inside container
docker exec cucumber-selenium-docker-tests-1 ls -lh /app/target/cucumber-reports/

# 4. Copy reports from container
docker cp cucumber-selenium-docker-tests-1:/app/target/cucumber-reports ./reports-from-container

# 5. View JSON report content
docker exec cucumber-selenium-docker-tests-1 cat /app/target/cucumber-reports/cucumber.json

# 6. Check if reports exist
docker exec cucumber-selenium-docker-tests-1 test -f /app/target/cucumber-reports/cucumber.json && echo "JSON report exists" || echo "JSON report not found"
```

---

## Troubleshooting

### Container already stopped?
```bash
# Find stopped container
docker ps -a | grep tests

# Copy files from stopped container
docker cp <container-id>:/app/target/cucumber-reports ./reports-from-container
```

### Reports not found?
```bash
# Check if reports directory exists in container
docker exec cucumber-selenium-docker-tests-1 ls -la /app/target/

# Check Maven target directory
docker exec cucumber-selenium-docker-tests-1 find /app/target -name "*.json" -o -name "*.html"
```

