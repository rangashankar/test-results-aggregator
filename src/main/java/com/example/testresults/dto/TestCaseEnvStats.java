package com.example.testresults.dto;

public class TestCaseEnvStats {
    private String period;
    private String environment;
    private String stage;
    private long runCount;
    private long failCount;

    public TestCaseEnvStats() {
    }

    public TestCaseEnvStats(String period, String environment, String stage, long runCount, long failCount) {
        this.period = period;
        this.environment = environment;
        this.stage = stage;
        this.runCount = runCount;
        this.failCount = failCount;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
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
}
