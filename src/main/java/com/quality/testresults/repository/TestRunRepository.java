package com.quality.testresults.repository;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.quality.testresults.config.AppProperties;
import com.quality.testresults.model.TestRunItem;

import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.PutItemEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;

@Repository
public class TestRunRepository {
    private final DynamoDbTable<TestRunItem> table;

    public TestRunRepository(DynamoDbEnhancedClient enhancedClient, AppProperties properties) {
        this.table = enhancedClient.table(properties.getDynamodb().getTestRunsTable(),
                TableSchema.fromBean(TestRunItem.class));
    }

    public Optional<TestRunItem> saveIfAbsent(TestRunItem item) {
        try {
            PutItemEnhancedRequest<TestRunItem> request = PutItemEnhancedRequest.builder(TestRunItem.class)
                    .item(item)
                    .conditionExpression(Expression.builder().expression("attribute_not_exists(idempotencyKey)").build())
                    .build();
            table.putItem(request);
            return Optional.of(item);
        } catch (ConditionalCheckFailedException e) {
            return findByIdempotencyKey(item.getIdempotencyKey());
        }
    }

    public Optional<TestRunItem> findByIdempotencyKey(String idempotencyKey) {
        TestRunItem item = table.getItem(Key.builder()
                .partitionValue(idempotencyKey)
                .build());
        return Optional.ofNullable(item);
    }
}
