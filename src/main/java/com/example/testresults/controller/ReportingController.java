package com.example.testresults.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.testresults.dto.FlakyTestStat;
import com.example.testresults.dto.TestCaseEnvStats;
import com.example.testresults.model.PeriodType;
import com.example.testresults.service.ReportingService;

@RestController
@RequestMapping("/api")
public class ReportingController {
    private final ReportingService reportingService;

    public ReportingController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    @GetMapping("/flaky")
    public List<FlakyTestStat> flakyTests(
            @RequestParam(defaultValue = "DAY") PeriodType period,
            @RequestParam(defaultValue = "30") int count,
            @RequestParam(defaultValue = "10") long minRuns,
            @RequestParam(defaultValue = "0.05") double minFailRate,
            @RequestParam(defaultValue = "0.5") double maxFailRate,
            @RequestParam(required = false) String environment,
            @RequestParam(required = false) String stage) {
        return reportingService.getFlakyTests(period, count, minRuns, minFailRate, maxFailRate, environment, stage);
    }

    @GetMapping("/test-cases/cross-env")
    public List<TestCaseEnvStats> crossEnvironment(
            @RequestParam String fingerprint,
            @RequestParam(defaultValue = "WEEK") PeriodType period,
            @RequestParam(defaultValue = "8") int count) {
        return reportingService.getCrossEnvironmentStats(fingerprint, period, count);
    }
}
