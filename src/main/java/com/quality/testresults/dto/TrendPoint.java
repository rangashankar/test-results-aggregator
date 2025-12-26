package com.quality.testresults.dto;

public class TrendPoint {
    private String period;
    private long totalRuns;
    private long failedRuns;
    private long totalTests;
    private long failedTests;

    public TrendPoint() {
    }

    public TrendPoint(String period, long totalRuns, long failedRuns, long totalTests, long failedTests) {
        this.period = period;
        this.totalRuns = totalRuns;
        this.failedRuns = failedRuns;
        this.totalTests = totalTests;
        this.failedTests = failedTests;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public long getTotalRuns() {
        return totalRuns;
    }

    public void setTotalRuns(long totalRuns) {
        this.totalRuns = totalRuns;
    }

    public long getFailedRuns() {
        return failedRuns;
    }

    public void setFailedRuns(long failedRuns) {
        this.failedRuns = failedRuns;
    }

    public long getTotalTests() {
        return totalTests;
    }

    public void setTotalTests(long totalTests) {
        this.totalTests = totalTests;
    }

    public long getFailedTests() {
        return failedTests;
    }

    public void setFailedTests(long failedTests) {
        this.failedTests = failedTests;
    }
}
