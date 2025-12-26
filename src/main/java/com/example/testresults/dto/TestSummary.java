package com.example.testresults.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class TestSummary {
    @NotNull
    @Min(0)
    private Integer total;

    @NotNull
    @Min(0)
    private Integer passed;

    @NotNull
    @Min(0)
    private Integer failed;

    @NotNull
    @Min(0)
    private Integer skipped;

    @NotNull
    @Min(0)
    private Long durationMs;

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public Integer getPassed() {
        return passed;
    }

    public void setPassed(Integer passed) {
        this.passed = passed;
    }

    public Integer getFailed() {
        return failed;
    }

    public void setFailed(Integer failed) {
        this.failed = failed;
    }

    public Integer getSkipped() {
        return skipped;
    }

    public void setSkipped(Integer skipped) {
        this.skipped = skipped;
    }

    public Long getDurationMs() {
        return durationMs;
    }

    public void setDurationMs(Long durationMs) {
        this.durationMs = durationMs;
    }
}
