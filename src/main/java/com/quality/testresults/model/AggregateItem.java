package com.quality.testresults.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

@DynamoDbBean
public class AggregateItem {
    private String aggKey;
    private String dimension;
    private Long totalRuns;
    private Long failedRuns;
    private Long totalTests;
    private Long failedTests;
    private Long passedTests;
    private Long skippedTests;
    private Long runCount;
    private Long failCount;
    private String updatedAt;
    private String entityPeriod;
    private String periodKey;

    @DynamoDbPartitionKey
    public String getAggKey() {
        return aggKey;
    }

    public void setAggKey(String aggKey) {
        this.aggKey = aggKey;
    }

    @DynamoDbSortKey
    public String getDimension() {
        return dimension;
    }

    public void setDimension(String dimension) {
        this.dimension = dimension;
    }

    public Long getTotalRuns() {
        return totalRuns;
    }

    public void setTotalRuns(Long totalRuns) {
        this.totalRuns = totalRuns;
    }

    public Long getFailedRuns() {
        return failedRuns;
    }

    public void setFailedRuns(Long failedRuns) {
        this.failedRuns = failedRuns;
    }

    public Long getTotalTests() {
        return totalTests;
    }

    public void setTotalTests(Long totalTests) {
        this.totalTests = totalTests;
    }

    public Long getFailedTests() {
        return failedTests;
    }

    public void setFailedTests(Long failedTests) {
        this.failedTests = failedTests;
    }

    public Long getPassedTests() {
        return passedTests;
    }

    public void setPassedTests(Long passedTests) {
        this.passedTests = passedTests;
    }

    public Long getSkippedTests() {
        return skippedTests;
    }

    public void setSkippedTests(Long skippedTests) {
        this.skippedTests = skippedTests;
    }

    public Long getRunCount() {
        return runCount;
    }

    public void setRunCount(Long runCount) {
        this.runCount = runCount;
    }

    public Long getFailCount() {
        return failCount;
    }

    public void setFailCount(Long failCount) {
        this.failCount = failCount;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getEntityPeriod() {
        return entityPeriod;
    }

    public void setEntityPeriod(String entityPeriod) {
        this.entityPeriod = entityPeriod;
    }

    public String getPeriodKey() {
        return periodKey;
    }

    public void setPeriodKey(String periodKey) {
        this.periodKey = periodKey;
    }
}
