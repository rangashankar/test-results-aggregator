package com.example.testresults.service;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.testresults.dto.TestCaseEnvStats;
import com.example.testresults.dto.TrendPoint;
import com.example.testresults.model.AggregateItem;
import com.example.testresults.model.PeriodType;
import com.example.testresults.repository.AggregateRepository;
import com.example.testresults.util.PeriodKeyUtil;

@Service
public class TrendQueryService {
    private final AggregateRepository aggregateRepository;

    public TrendQueryService(AggregateRepository aggregateRepository) {
        this.aggregateRepository = aggregateRepository;
    }

    public List<TrendPoint> getRunTrends(PeriodType periodType, int count, String environment, String stage) {
        List<TrendPoint> points = new ArrayList<>();
        String dimension = envStageDimension(environment, stage);
        LocalDate today = LocalDate.now(ZoneOffset.UTC);

        for (int i = count - 1; i >= 0; i--) {
            String periodKey = periodKey(periodType, today, i);
            String aggKey = "RUNS#" + periodType + "#" + periodKey;
            AggregateItem item = aggregateRepository.getAggregate(aggKey, dimension).orElse(null);
            if (item == null) {
                points.add(new TrendPoint(periodKey, 0, 0, 0, 0));
            } else {
                points.add(new TrendPoint(
                        periodKey,
                        valueOrZero(item.getTotalRuns()),
                        valueOrZero(item.getFailedRuns()),
                        valueOrZero(item.getTotalTests()),
                        valueOrZero(item.getFailedTests())));
            }
        }

        return points;
    }

    public List<TestCaseEnvStats> getTestCaseAggregates(String fingerprint, PeriodType periodType, int count,
            String environment, String stage) {
        List<TestCaseEnvStats> points = new ArrayList<>();
        LocalDate today = LocalDate.now(ZoneOffset.UTC);

        for (int i = count - 1; i >= 0; i--) {
            String periodKey = periodKey(periodType, today, i);
            String aggKey = "TEST#" + fingerprint + "#" + periodType;
            String dimension = "DATE#" + periodKey;
            if (environment != null && stage != null) {
                dimension = dimension + "#" + envStageDimension(environment, stage);
            }

            AggregateItem item = aggregateRepository.getAggregate(aggKey, dimension).orElse(null);
            if (item == null) {
                points.add(new TestCaseEnvStats(periodKey, environment, stage, 0, 0));
            } else {
                points.add(new TestCaseEnvStats(
                        periodKey,
                        environment,
                        stage,
                        valueOrZero(item.getRunCount()),
                        valueOrZero(item.getFailCount())));
            }
        }

        return points;
    }

    private String periodKey(PeriodType periodType, LocalDate today, int offset) {
        if (periodType == PeriodType.DAY) {
            return PeriodKeyUtil.dayKey(today.minusDays(offset));
        }
        if (periodType == PeriodType.WEEK) {
            return PeriodKeyUtil.weekKey(today.minusWeeks(offset));
        }
        return PeriodKeyUtil.monthKey(today.minusMonths(offset));
    }

    private String envStageDimension(String environment, String stage) {
        return "ENV#" + environment + "#STAGE#" + stage;
    }

    private long valueOrZero(Long value) {
        return value == null ? 0 : value;
    }
}
