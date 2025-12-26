# Test Results Aggregator

Spring Boot service that ingests Jenkins test results, persists them in DynamoDB, stores raw payloads in S3, and maintains daily/weekly/monthly aggregates for reporting.

## Architecture
- Jenkins → POST results → Ingestion API
- API writes:
  - Raw payload to S3
  - Test run + test results to DynamoDB
  - Aggregate counters for trends
- UI/Reporting → Query APIs (daily/weekly/monthly trends, flaky tests, env comparisons)

## DynamoDB Tables

### test_runs
Primary key:
- PK: `idempotencyKey`

Attributes (partial):
- `jobName`, `buildNumber`, `pipelineId`
- `environment`, `stage`
- `runAt` (ISO-8601 UTC)
- `status`, `totalTests`, `passed`, `failed`, `skipped`
- `durationMs`, `s3Key`

Indexes:
- GSI1: `runId` (PK)
- GSI2: `envStage` (PK), `runAt` (SK)

### test_results
Primary key:
- PK: `runId`
- SK: `testCaseFingerprint`

Attributes:
- `suite`, `className`, `testName`
- `status`, `durationMs`
- `errorType`, `errorMessage`, `stackTrace`
- `environment`, `stage`, `runAt`

Indexes:
- GSI1: `testCaseFingerprint` (PK), `runAt` (SK)
- GSI2: `envStage` (PK), `runAt` (SK)

### test_aggregates
Primary key:
- PK: `aggKey` (e.g., `RUNS#DAY#2025-02-10`)
- SK: `dimension` (e.g., `ENV#stage#STAGE#integration`)

Attributes:
- `totalRuns`, `failedRuns`, `totalTests`, `failedTests`, `passedTests`, `skippedTests`
- `entityPeriod`, `periodKey`

Indexes:
- GSI1: `entityPeriod` (PK), `periodKey` (SK)

Also stores test-case aggregates using:
- PK: `TEST#<fingerprint>#<period>`
- SK: `DATE#<date>#ENV#<env>#STAGE#<stage>`
- Attributes: `runCount`, `failCount`

## API

### Ingest
`POST /api/test-runs`

Payload:
```json
{
  "jenkinsJobName": "nightly-regression",
  "jenkinsBuildNumber": 3492,
  "pipelineId": "regression-pipeline",
  "environment": "stage",
  "stage": "integration",
  "runAt": "2025-02-10T12:43:00Z",
  "summary": {
    "total": 250,
    "passed": 240,
    "failed": 8,
    "skipped": 2,
    "durationMs": 900000
  },
  "tests": [
    {
      "suite": "Payments",
      "className": "PaymentsTest",
      "name": "testCardDecline",
      "status": "failed",
      "durationMs": 1200,
      "errorType": "AssertionError",
      "errorMessage": "Expected 200 got 500",
      "stackTrace": "..."
    }
  ]
}
```

### Auth
Set an API key in `application.yml`:
```
app.security.apiKey=change-me
```

Send requests with the configured header (default `X-API-Key`).

### Queries
- `GET /api/trends?period=DAY&count=30&environment=stage&stage=integration`
- `GET /api/test-cases/{fingerprint}/environments?period=WEEK&count=12&environment=stage&stage=integration`
- `GET /api/test-cases/cross-env?fingerprint=<hash>&period=WEEK&count=8`
- `GET /api/flaky?period=DAY&count=30&minRuns=10&minFailRate=0.05&maxFailRate=0.5`

## Local config
Set DynamoDB and S3 via `application.yml`.

If using DynamoDB Local or LocalStack, set:
```
app.dynamodb.endpoint=http://localhost:8000
```

For LocalStack S3, keep `app.s3.region=us-east-1` and set:
```
app.s3.endpoint=http://localhost:4566
```

## Local dev stack (Docker)
Start DynamoDB Local + LocalStack:
```
docker compose up -d
```

Create DynamoDB tables:
```
./scripts/create-tables.sh
```

LocalStack auto-creates the S3 bucket on startup.

## Provisioning (AWS CLI)
Create DynamoDB tables:
```
./scripts/create-tables.sh
```

Create the S3 bucket referenced in `app.s3.bucket` before ingesting data.

## Running
```
./gradlew bootRun
```

You can also run with local Gradle:
```
gradle bootRun
```

## API Docs
Swagger UI:
```
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON:
```
http://localhost:8080/v3/api-docs
```

## UI Stub
Simple HTML dashboard:
```
http://localhost:8080/
```
If API key auth is enabled, provide the key in the UI inputs.

## Jenkins Integration
Groovy parser + Bash uploader:
```
groovy scripts/jenkins/ingest.groovy <junitXmlDir> <apiUrl> <apiKey> <env> <stage> <pipelineId> <jobName> <buildNumber>
./scripts/jenkins/post-results.sh <apiUrl> <apiKey> test-results-payload.json
```

Pipeline example:
```
scripts/jenkins/Jenkinsfile.snippet
```

## Tests
Integration tests use Testcontainers with LocalStack (DynamoDB + S3).
