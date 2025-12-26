package com.quality.testresults.repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.springframework.stereotype.Repository;

import com.quality.testresults.config.AppProperties;
import com.quality.testresults.model.AggregateItem;

import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.UpdateItemRequest;

@Repository
public class AggregateRepository {
    private final DynamoDbClient dynamoDbClient;
    private final DynamoDbTable<AggregateItem> table;
    private final String tableName;

    public AggregateRepository(DynamoDbClient dynamoDbClient, DynamoDbEnhancedClient enhancedClient,
            AppProperties properties) {
        this.dynamoDbClient = dynamoDbClient;
        this.table = enhancedClient.table(properties.getDynamodb().getAggregatesTable(),
                TableSchema.fromBean(AggregateItem.class));
        this.tableName = properties.getDynamodb().getAggregatesTable();
    }

    public void addRunAggregate(String aggKey, String dimension, long totalRuns, long failedRuns,
            long totalTests, long failedTests, long passedTests, long skippedTests, String updatedAt,
            String entityPeriod, String periodKey) {
        Map<String, AttributeValue> key = new HashMap<>();
        key.put("aggKey", AttributeValue.builder().s(aggKey).build());
        key.put("dimension", AttributeValue.builder().s(dimension).build());

        Map<String, AttributeValue> values = new HashMap<>();
        values.put(":one", AttributeValue.builder().n(String.valueOf(totalRuns)).build());
        values.put(":failedRuns", AttributeValue.builder().n(String.valueOf(failedRuns)).build());
        values.put(":totalTests", AttributeValue.builder().n(String.valueOf(totalTests)).build());
        values.put(":failedTests", AttributeValue.builder().n(String.valueOf(failedTests)).build());
        values.put(":passedTests", AttributeValue.builder().n(String.valueOf(passedTests)).build());
        values.put(":skippedTests", AttributeValue.builder().n(String.valueOf(skippedTests)).build());
        values.put(":updatedAt", AttributeValue.builder().s(updatedAt).build());
        values.put(":entityPeriod", AttributeValue.builder().s(entityPeriod).build());
        values.put(":periodKey", AttributeValue.builder().s(periodKey).build());

        UpdateItemRequest request = UpdateItemRequest.builder()
                .tableName(tableName)
                .key(key)
                .updateExpression("ADD totalRuns :one, failedRuns :failedRuns, totalTests :totalTests, "
                        + "failedTests :failedTests, passedTests :passedTests, skippedTests :skippedTests "
                        + "SET updatedAt = :updatedAt, entityPeriod = :entityPeriod, periodKey = :periodKey")
                .expressionAttributeValues(values)
                .build();

        dynamoDbClient.updateItem(request);
    }

    public void addTestCaseAggregate(String aggKey, String dimension, long runCount, long failCount, String updatedAt,
            String entityPeriod, String periodKey) {
        Map<String, AttributeValue> key = new HashMap<>();
        key.put("aggKey", AttributeValue.builder().s(aggKey).build());
        key.put("dimension", AttributeValue.builder().s(dimension).build());

        Map<String, AttributeValue> values = new HashMap<>();
        values.put(":runCount", AttributeValue.builder().n(String.valueOf(runCount)).build());
        values.put(":failCount", AttributeValue.builder().n(String.valueOf(failCount)).build());
        values.put(":updatedAt", AttributeValue.builder().s(updatedAt).build());
        values.put(":entityPeriod", AttributeValue.builder().s(entityPeriod).build());
        values.put(":periodKey", AttributeValue.builder().s(periodKey).build());

        UpdateItemRequest request = UpdateItemRequest.builder()
                .tableName(tableName)
                .key(key)
                .updateExpression("ADD runCount :runCount, failCount :failCount "
                        + "SET updatedAt = :updatedAt, entityPeriod = :entityPeriod, periodKey = :periodKey")
                .expressionAttributeValues(values)
                .build();

        dynamoDbClient.updateItem(request);
    }

    public Optional<AggregateItem> getAggregate(String aggKey, String dimension) {
        AggregateItem item = table.getItem(Key.builder()
                .partitionValue(aggKey)
                .sortValue(dimension)
                .build());
        return Optional.ofNullable(item);
    }

    public java.util.List<AggregateItem> queryByAggKeyAndDimensionPrefix(String aggKey, String dimensionPrefix) {
        return StreamSupport.stream(
                table.query(r -> r.queryConditional(software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional
                        .sortBeginsWith(Key.builder().partitionValue(aggKey).sortValue(dimensionPrefix).build())))
                        .spliterator(),
                false)
                .flatMap(page -> page.items().stream())
                .collect(Collectors.toList());
    }

    public java.util.List<AggregateItem> queryByEntityPeriod(String entityPeriod, String startKey, String endKey) {
        return StreamSupport.stream(
                table.index("gsi_entity_period")
                        .query(r -> r.queryConditional(software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional
                                .sortBetween(
                                        Key.builder().partitionValue(entityPeriod).sortValue(startKey).build(),
                                        Key.builder().partitionValue(entityPeriod).sortValue(endKey).build())))
                        .spliterator(),
                false)
                .flatMap(page -> page.items().stream())
                .collect(Collectors.toList());
    }
}
