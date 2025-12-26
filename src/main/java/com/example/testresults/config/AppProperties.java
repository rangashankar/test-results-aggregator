package com.example.testresults.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private DynamoDb dynamodb = new DynamoDb();
    private S3 s3 = new S3();
    private Security security = new Security();

    public DynamoDb getDynamodb() {
        return dynamodb;
    }

    public void setDynamodb(DynamoDb dynamodb) {
        this.dynamodb = dynamodb;
    }

    public S3 getS3() {
        return s3;
    }

    public void setS3(S3 s3) {
        this.s3 = s3;
    }

    public Security getSecurity() {
        return security;
    }

    public void setSecurity(Security security) {
        this.security = security;
    }

    public static class DynamoDb {
        private String region;
        private String endpoint;
        private String testRunsTable;
        private String testResultsTable;
        private String aggregatesTable;

        public String getRegion() {
            return region;
        }

        public void setRegion(String region) {
            this.region = region;
        }

        public String getEndpoint() {
            return endpoint;
        }

        public void setEndpoint(String endpoint) {
            this.endpoint = endpoint;
        }

        public String getTestRunsTable() {
            return testRunsTable;
        }

        public void setTestRunsTable(String testRunsTable) {
            this.testRunsTable = testRunsTable;
        }

        public String getTestResultsTable() {
            return testResultsTable;
        }

        public void setTestResultsTable(String testResultsTable) {
            this.testResultsTable = testResultsTable;
        }

        public String getAggregatesTable() {
            return aggregatesTable;
        }

        public void setAggregatesTable(String aggregatesTable) {
            this.aggregatesTable = aggregatesTable;
        }
    }

    public static class S3 {
        private String region;
        private String bucket;
        private String prefix;
        private String endpoint;

        public String getRegion() {
            return region;
        }

        public void setRegion(String region) {
            this.region = region;
        }

        public String getBucket() {
            return bucket;
        }

        public void setBucket(String bucket) {
            this.bucket = bucket;
        }

        public String getPrefix() {
            return prefix;
        }

        public void setPrefix(String prefix) {
            this.prefix = prefix;
        }

        public String getEndpoint() {
            return endpoint;
        }

        public void setEndpoint(String endpoint) {
            this.endpoint = endpoint;
        }
    }

    public static class Security {
        private String apiKey;
        private String header = "X-API-Key";

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public String getHeader() {
            return header;
        }

        public void setHeader(String header) {
            this.header = header;
        }
    }
}
