package com.quality.testresults.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.quality.testresults.config.AppProperties;
import com.quality.testresults.model.TestResultItem;

import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.BatchWriteItemEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.WriteBatch;

@Repository
public class TestResultRepository {
    private final DynamoDbEnhancedClient enhancedClient;
    private final DynamoDbTable<TestResultItem> table;

    public TestResultRepository(DynamoDbEnhancedClient enhancedClient, AppProperties properties) {
        this.enhancedClient = enhancedClient;
        this.table = enhancedClient.table(properties.getDynamodb().getTestResultsTable(),
                TableSchema.fromBean(TestResultItem.class));
    }

    public void saveAll(List<TestResultItem> items) {
        if (items.isEmpty()) {
            return;
        }

        WriteBatch.Builder<TestResultItem> batchBuilder = WriteBatch.builder(TestResultItem.class)
                .mappedTableResource(table);

        for (TestResultItem item : items) {
            batchBuilder.addPutItem(builder -> builder.item(item));
        }

        enhancedClient.batchWriteItem(BatchWriteItemEnhancedRequest.builder()
                .writeBatches(batchBuilder.build())
                .build());
    }
}
