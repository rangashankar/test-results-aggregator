package com.quality.testresults.dto;

public class FlakyTestStat {
    private String testCaseFingerprint;
    private long runCount;
    private long failCount;
    private double failRate;

    public FlakyTestStat() {
    }

    public FlakyTestStat(String testCaseFingerprint, long runCount, long failCount, double failRate) {
        this.testCaseFingerprint = testCaseFingerprint;
        this.runCount = runCount;
        this.failCount = failCount;
        this.failRate = failRate;
    }

    public String getTestCaseFingerprint() {
        return testCaseFingerprint;
    }

    public void setTestCaseFingerprint(String testCaseFingerprint) {
        this.testCaseFingerprint = testCaseFingerprint;
    }

    public long getRunCount() {
        return runCount;
    }

    public void setRunCount(long runCount) {
        this.runCount = runCount;
    }

    public long getFailCount() {
        return failCount;
    }

    public void setFailCount(long failCount) {
        this.failCount = failCount;
    }

    public double getFailRate() {
        return failRate;
    }

    public void setFailRate(double failRate) {
        this.failRate = failRate;
    }
}
