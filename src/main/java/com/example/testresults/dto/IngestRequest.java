package com.example.testresults.dto;

import java.time.Instant;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class IngestRequest {
    @NotBlank
    private String jenkinsJobName;

    @NotNull
    private Long jenkinsBuildNumber;

    @NotBlank
    private String pipelineId;

    @NotBlank
    private String environment;

    @NotBlank
    private String stage;

    @NotNull
    private Instant runAt;

    @NotNull
    @Valid
    private TestSummary summary;

    @NotNull
    @Valid
    private List<TestCaseResult> tests;

    public String getJenkinsJobName() {
        return jenkinsJobName;
    }

    public void setJenkinsJobName(String jenkinsJobName) {
        this.jenkinsJobName = jenkinsJobName;
    }

    public Long getJenkinsBuildNumber() {
        return jenkinsBuildNumber;
    }

    public void setJenkinsBuildNumber(Long jenkinsBuildNumber) {
        this.jenkinsBuildNumber = jenkinsBuildNumber;
    }

    public String getPipelineId() {
        return pipelineId;
    }

    public void setPipelineId(String pipelineId) {
        this.pipelineId = pipelineId;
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

    public Instant getRunAt() {
        return runAt;
    }

    public void setRunAt(Instant runAt) {
        this.runAt = runAt;
    }

    public TestSummary getSummary() {
        return summary;
    }

    public void setSummary(TestSummary summary) {
        this.summary = summary;
    }

    public List<TestCaseResult> getTests() {
        return tests;
    }

    public void setTests(List<TestCaseResult> tests) {
        this.tests = tests;
    }
}
