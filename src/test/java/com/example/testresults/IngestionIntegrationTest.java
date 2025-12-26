package com.example.testresults;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.LocalStackContainer;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import com.example.testresults.dto.IngestRequest;
import com.example.testresults.dto.IngestResponse;
import com.example.testresults.dto.TestCaseResult;
import com.example.testresults.dto.TestSummary;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.BillingMode;
import software.amazon.awssdk.services.dynamodb.model.CreateTableRequest;
import software.amazon.awssdk.services.dynamodb.model.DescribeTableRequest;
import software.amazon.awssdk.services.dynamodb.model.DescribeTableResponse;
import software.amazon.awssdk.services.dynamodb.model.GlobalSecondaryIndex;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.Projection;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;
import software.amazon.awssdk.services.dynamodb.model.ResourceNotFoundException;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;
import software.amazon.awssdk.services.dynamodb.model.TableStatus;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;
import software.amazon.awssdk.services.s3.model.S3Exception;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(IngestionIntegrationTest.TestAwsConfig.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class IngestionIntegrationTest {
    private static final DockerImageName LOCALSTACK_IMAGE = DockerImageName.parse("localstack/localstack:3.8");

    @org.testcontainers.junit.jupiter.Container
    private static final LocalStackContainer LOCALSTACK = new LocalStackContainer(LOCALSTACK_IMAGE)
            .withServices(LocalStackContainer.Service.DYNAMODB, LocalStackContainer.Service.S3);

    @Autowired
    private TestRestTemplate restTemplate;

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("app.security.apiKey", () -> "test-key");
        registry.add("app.security.header", () -> "X-API-Key");
        registry.add("app.s3.bucket", () -> "test-results-raw");
        registry.add("app.s3.region", LOCALSTACK::getRegion);
        registry.add("app.s3.endpoint", () -> LOCALSTACK.getEndpointOverride(LocalStackContainer.Service.S3).toString());
        registry.add("app.dynamodb.region", LOCALSTACK::getRegion);
        registry.add("app.dynamodb.endpoint", () -> LOCALSTACK.getEndpointOverride(LocalStackContainer.Service.DYNAMODB).toString());
    }

    @BeforeAll
    void setupAws() {
        DynamoDbClient dynamoDbClient = dynamoDbClient();
        createTableIfMissing(dynamoDbClient, "test_runs", List.of(
                AttributeDefinition.builder().attributeName("idempotencyKey").attributeType(ScalarAttributeType.S).build(),
                AttributeDefinition.builder().attributeName("runIdGsi").attributeType(ScalarAttributeType.S).build(),
                AttributeDefinition.builder().attributeName("envStage").attributeType(ScalarAttributeType.S).build(),
                AttributeDefinition.builder().attributeName("runAt").attributeType(ScalarAttributeType.S).build()
        ), List.of(
                KeySchemaElement.builder().attributeName("idempotencyKey").keyType(KeyType.HASH).build()
        ), List.of(
                GlobalSecondaryIndex.builder()
                        .indexName("gsi_run_id")
                        .keySchema(KeySchemaElement.builder().attributeName("runIdGsi").keyType(KeyType.HASH).build())
                        .projection(Projection.builder().projectionType(ProjectionType.ALL).build())
                        .build(),
                GlobalSecondaryIndex.builder()
                        .indexName("gsi_env_stage")
                        .keySchema(
                                KeySchemaElement.builder().attributeName("envStage").keyType(KeyType.HASH).build(),
                                KeySchemaElement.builder().attributeName("runAt").keyType(KeyType.RANGE).build())
                        .projection(Projection.builder().projectionType(ProjectionType.ALL).build())
                        .build()
        ));

        createTableIfMissing(dynamoDbClient, "test_results", List.of(
                AttributeDefinition.builder().attributeName("runId").attributeType(ScalarAttributeType.S).build(),
                AttributeDefinition.builder().attributeName("testCaseFingerprint").attributeType(ScalarAttributeType.S).build(),
                AttributeDefinition.builder().attributeName("testCaseFingerprintGsi").attributeType(ScalarAttributeType.S).build(),
                AttributeDefinition.builder().attributeName("runAt").attributeType(ScalarAttributeType.S).build(),
                AttributeDefinition.builder().attributeName("envStage").attributeType(ScalarAttributeType.S).build(),
                AttributeDefinition.builder().attributeName("runAtEnv").attributeType(ScalarAttributeType.S).build()
        ), List.of(
                KeySchemaElement.builder().attributeName("runId").keyType(KeyType.HASH).build(),
                KeySchemaElement.builder().attributeName("testCaseFingerprint").keyType(KeyType.RANGE).build()
        ), List.of(
                GlobalSecondaryIndex.builder()
                        .indexName("gsi_test_case")
                        .keySchema(
                                KeySchemaElement.builder().attributeName("testCaseFingerprintGsi").keyType(KeyType.HASH).build(),
                                KeySchemaElement.builder().attributeName("runAt").keyType(KeyType.RANGE).build())
                        .projection(Projection.builder().projectionType(ProjectionType.ALL).build())
                        .build(),
                GlobalSecondaryIndex.builder()
                        .indexName("gsi_env_stage")
                        .keySchema(
                                KeySchemaElement.builder().attributeName("envStage").keyType(KeyType.HASH).build(),
                                KeySchemaElement.builder().attributeName("runAtEnv").keyType(KeyType.RANGE).build())
                        .projection(Projection.builder().projectionType(ProjectionType.ALL).build())
                        .build()
        ));

        createTableIfMissing(dynamoDbClient, "test_aggregates", List.of(
                AttributeDefinition.builder().attributeName("aggKey").attributeType(ScalarAttributeType.S).build(),
                AttributeDefinition.builder().attributeName("dimension").attributeType(ScalarAttributeType.S).build(),
                AttributeDefinition.builder().attributeName("entityPeriod").attributeType(ScalarAttributeType.S).build(),
                AttributeDefinition.builder().attributeName("periodKey").attributeType(ScalarAttributeType.S).build()
        ), List.of(
                KeySchemaElement.builder().attributeName("aggKey").keyType(KeyType.HASH).build(),
                KeySchemaElement.builder().attributeName("dimension").keyType(KeyType.RANGE).build()
        ), List.of(
                GlobalSecondaryIndex.builder()
                        .indexName("gsi_entity_period")
                        .keySchema(
                                KeySchemaElement.builder().attributeName("entityPeriod").keyType(KeyType.HASH).build(),
                                KeySchemaElement.builder().attributeName("periodKey").keyType(KeyType.RANGE).build())
                        .projection(Projection.builder().projectionType(ProjectionType.ALL).build())
                        .build()
        ));

        S3Client s3Client = s3Client();
        try {
            s3Client.headBucket(HeadBucketRequest.builder().bucket("test-results-raw").build());
        } catch (NoSuchBucketException | S3Exception e) {
            s3Client.createBucket(CreateBucketRequest.builder().bucket("test-results-raw").build());
        }
    }

    @Test
    void ingestRequiresApiKey() {
        ResponseEntity<String> response = restTemplate.postForEntity("/api/test-runs", new IngestRequest(), String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void ingestStoresRun() {
        IngestRequest request = new IngestRequest();
        request.setJenkinsJobName("nightly-regression");
        request.setJenkinsBuildNumber(42L);
        request.setPipelineId("regression-pipeline");
        request.setEnvironment("stage");
        request.setStage("integration");
        request.setRunAt(Instant.now());

        TestSummary summary = new TestSummary();
        summary.setTotal(2);
        summary.setPassed(1);
        summary.setFailed(1);
        summary.setSkipped(0);
        summary.setDurationMs(1200L);
        request.setSummary(summary);

        TestCaseResult test = new TestCaseResult();
        test.setSuite("Payments");
        test.setClassName("PaymentsTest");
        test.setName("testCardDecline");
        test.setStatus("failed");
        test.setDurationMs(600L);
        test.setErrorType("AssertionError");
        test.setErrorMessage("Expected 200 got 500");
        request.setTests(List.of(test));

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-API-Key", "test-key");
        HttpEntity<IngestRequest> entity = new HttpEntity<>(request, headers);

        ResponseEntity<IngestResponse> response = restTemplate.exchange(
                "/api/test-runs",
                HttpMethod.POST,
                entity,
                IngestResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo("stored");
    }

    private DynamoDbClient dynamoDbClient() {
        return DynamoDbClient.builder()
                .endpointOverride(LOCALSTACK.getEndpointOverride(LocalStackContainer.Service.DYNAMODB))
                .region(Region.of(LOCALSTACK.getRegion()))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(LOCALSTACK.getAccessKey(), LOCALSTACK.getSecretKey())))
                .build();
    }

    private S3Client s3Client() {
        return S3Client.builder()
                .endpointOverride(LOCALSTACK.getEndpointOverride(LocalStackContainer.Service.S3))
                .region(Region.of(LOCALSTACK.getRegion()))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(LOCALSTACK.getAccessKey(), LOCALSTACK.getSecretKey())))
                .build();
    }

    private void createTableIfMissing(DynamoDbClient client, String tableName,
            List<AttributeDefinition> attributes, List<KeySchemaElement> keySchema,
            List<GlobalSecondaryIndex> gsis) {
        if (tableExists(client, tableName)) {
            return;
        }

        CreateTableRequest request = CreateTableRequest.builder()
                .tableName(tableName)
                .attributeDefinitions(attributes)
                .keySchema(keySchema)
                .globalSecondaryIndexes(gsis)
                .billingMode(BillingMode.PAY_PER_REQUEST)
                .build();

        client.createTable(request);
    }

    private boolean tableExists(DynamoDbClient client, String tableName) {
        try {
            DescribeTableResponse response = client.describeTable(DescribeTableRequest.builder()
                    .tableName(tableName)
                    .build());
            return response.table().tableStatus() == TableStatus.ACTIVE;
        } catch (ResourceNotFoundException e) {
            return false;
        }
    }

    @TestConfiguration
    static class TestAwsConfig {
        @Bean
        @Primary
        DynamoDbClient testDynamoDbClient() {
            return DynamoDbClient.builder()
                    .endpointOverride(LOCALSTACK.getEndpointOverride(LocalStackContainer.Service.DYNAMODB))
                    .region(Region.of(LOCALSTACK.getRegion()))
                    .credentialsProvider(StaticCredentialsProvider.create(
                            AwsBasicCredentials.create(LOCALSTACK.getAccessKey(), LOCALSTACK.getSecretKey())))
                    .build();
        }

        @Bean
        @Primary
        software.amazon.awssdk.services.dynamodb.enhanced.DynamoDbEnhancedClient testEnhancedClient(
                DynamoDbClient dynamoDbClient) {
            return software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient.builder()
                    .dynamoDbClient(dynamoDbClient)
                    .build();
        }

        @Bean
        @Primary
        S3Client testS3Client() {
            return S3Client.builder()
                    .endpointOverride(LOCALSTACK.getEndpointOverride(LocalStackContainer.Service.S3))
                    .region(Region.of(LOCALSTACK.getRegion()))
                    .credentialsProvider(StaticCredentialsProvider.create(
                            AwsBasicCredentials.create(LOCALSTACK.getAccessKey(), LOCALSTACK.getSecretKey())))
                    .build();
        }
    }
}
