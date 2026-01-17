# Cucumber Selenium Docker Framework

A test automation framework using Java, Maven, Cucumber, Selenium, and Docker with Selenium Grid.

## Structure

```
cucumber-selenium-docker/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── src
│   └── test
│       ├── java
│       │   ├── runners
│       │   │   └── TestRunner.java
│       │   ├── steps
│       │   │   └── LoginSteps.java
│       │   └── utils
│       │       └── DriverFactory.java
│       └── resources
│           └── features
│               └── login.feature
└── README.md
```

## Prerequisites

- Docker and Docker Compose installed
- Java 17 (for local development)

## Running Tests

### Using Docker Compose (Recommended)

```bash
docker-compose up --build
```

This will:
1. Start Selenium Hub on port 4444
2. Start Chrome node
3. Build and run the test container

### Local Development

1. Start Selenium Grid:
```bash
docker-compose up selenium-hub chrome
```

2. Run tests locally:
```bash
mvn test
```

## Test Execution

Tests are executed via the `TestRunner` class which runs all feature files in the `src/test/resources/features` directory.

## Environment Variables

- `SELENIUM_REMOTE_URL`: Selenium Grid hub URL (default: `http://localhost:4444/wd/hub`)

