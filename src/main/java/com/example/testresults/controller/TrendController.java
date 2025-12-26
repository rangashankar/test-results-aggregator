package com.example.testresults.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.testresults.dto.TestCaseEnvStats;
import com.example.testresults.dto.TrendPoint;
import com.example.testresults.model.PeriodType;
import com.example.testresults.service.TrendQueryService;

@RestController
@RequestMapping("/api")
public class TrendController {
    private final TrendQueryService trendQueryService;

    public TrendController(TrendQueryService trendQueryService) {
        this.trendQueryService = trendQueryService;
    }

    @GetMapping("/trends")
    public List<TrendPoint> trends(
            @RequestParam(defaultValue = "DAY") PeriodType period,
            @RequestParam(defaultValue = "30") int count,
            @RequestParam String environment,
            @RequestParam String stage) {
        return trendQueryService.getRunTrends(period, count, environment, stage);
    }

    @GetMapping("/test-cases/{fingerprint}/environments")
    public List<TestCaseEnvStats> testCaseEnvironments(
            @PathVariable String fingerprint,
            @RequestParam(defaultValue = "WEEK") PeriodType period,
            @RequestParam(defaultValue = "12") int count,
            @RequestParam String environment,
            @RequestParam String stage) {
        return trendQueryService.getTestCaseAggregates(fingerprint, period, count, environment, stage);
    }
}
