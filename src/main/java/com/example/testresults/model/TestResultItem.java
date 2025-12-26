package com.example.testresults.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondarySortKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

@DynamoDbBean
public class TestResultItem {
    private String runId;
    private String testCaseFingerprint;
    private String testCaseFingerprintGsi;
    private String runAt;
    private String envStage;
    private String runAtEnv;
    private String suite;
    private String className;
    private String testName;
    private String status;
    private Long durationMs;
    private String errorType;
    private String errorMessage;
    private String stackTrace;
    private String environment;
    private String stage;

    @DynamoDbPartitionKey
    public String getRunId() {
        return runId;
    }

    public void setRunId(String runId) {
        this.runId = runId;
    }

    @DynamoDbSortKey
    public String getTestCaseFingerprint() {
        return testCaseFingerprint;
    }

    public void setTestCaseFingerprint(String testCaseFingerprint) {
        this.testCaseFingerprint = testCaseFingerprint;
    }

    @DynamoDbSecondaryPartitionKey(indexNames = "gsi_test_case")
    public String getTestCaseFingerprintGsi() {
        return testCaseFingerprintGsi;
    }

    public void setTestCaseFingerprintGsi(String testCaseFingerprintGsi) {
        this.testCaseFingerprintGsi = testCaseFingerprintGsi;
    }

    @DynamoDbSecondarySortKey(indexNames = "gsi_test_case")
    public String getRunAt() {
        return runAt;
    }

    public void setRunAt(String runAt) {
        this.runAt = runAt;
    }

    @DynamoDbSecondaryPartitionKey(indexNames = "gsi_env_stage")
    public String getEnvStage() {
        return envStage;
    }

    public void setEnvStage(String envStage) {
        this.envStage = envStage;
    }

    @DynamoDbSecondarySortKey(indexNames = "gsi_env_stage")
    public String getRunAtEnv() {
        return runAtEnv;
    }

    public void setRunAtEnv(String runAtEnv) {
        this.runAtEnv = runAtEnv;
    }

    public String getSuite() {
        return suite;
    }

    public void setSuite(String suite) {
        this.suite = suite;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getTestName() {
        return testName;
    }

    public void setTestName(String testName) {
        this.testName = testName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getDurationMs() {
        return durationMs;
    }

    public void setDurationMs(Long durationMs) {
        this.durationMs = durationMs;
    }

    public String getErrorType() {
        return errorType;
    }

    public void setErrorType(String errorType) {
        this.errorType = errorType;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getStackTrace() {
        return stackTrace;
    }

    public void setStackTrace(String stackTrace) {
        this.stackTrace = stackTrace;
    }

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }
}
