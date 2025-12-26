package com.quality.testresults.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;

import com.quality.testresults.dto.TestCaseResult;
import com.quality.testresults.dto.TestSummary;
import com.quality.testresults.repository.AggregateRepository;
import com.quality.testresults.util.PeriodKeyUtil;

@Service
public class AggregationService {
    private final AggregateRepository aggregateRepository;

    public AggregationService(AggregateRepository aggregateRepository) {
        this.aggregateRepository = aggregateRepository;
    }

    public void updateRunAggregates(String environment, String stage, Instant runAt, TestSummary summary) {
        String updatedAt = Instant.now().toString();
        String dimension = envStageDimension(environment, stage);

        updateRunAggregate("DAY", PeriodKeyUtil.dayKey(runAt), dimension, summary, updatedAt);
        updateRunAggregate("WEEK", PeriodKeyUtil.weekKey(runAt), dimension, summary, updatedAt);
        updateRunAggregate("MONTH", PeriodKeyUtil.monthKey(runAt), dimension, summary, updatedAt);
    }

    public void updateTestCaseAggregates(String environment, String stage, Instant runAt,
            List<TestCaseResult> tests, List<String> testFingerprints) {
        String updatedAt = Instant.now().toString();
        String dateKey = PeriodKeyUtil.dayKey(runAt);
        String weekKey = PeriodKeyUtil.weekKey(runAt);
        String monthKey = PeriodKeyUtil.monthKey(runAt);

        for (int i = 0; i < tests.size(); i++) {
            TestCaseResult test = tests.get(i);
            String fingerprint = testFingerprints.get(i);
            long failCount = "failed".equalsIgnoreCase(test.getStatus()) ? 1 : 0;

            updateTestAggregate("DAY", dateKey, fingerprint, environment, stage, updatedAt, failCount);
            updateTestAggregate("WEEK", weekKey, fingerprint, environment, stage, updatedAt, failCount);
            updateTestAggregate("MONTH", monthKey, fingerprint, environment, stage, updatedAt, failCount);
        }
    }

    private void updateRunAggregate(String period, String periodKey, String dimension, TestSummary summary,
            String updatedAt) {
        String aggKey = "RUNS#" + period + "#" + periodKey;
        String entityPeriod = "RUNS#" + period;
        aggregateRepository.addRunAggregate(
                aggKey,
                dimension,
                1,
                summary.getFailed() > 0 ? 1 : 0,
                summary.getTotal(),
                summary.getFailed(),
                summary.getPassed(),
                summary.getSkipped(),
                updatedAt,
                entityPeriod,
                periodKey
        );
    }

    private void updateTestAggregate(String period, String periodKey, String fingerprint, String environment,
            String stage, String updatedAt, long failCount) {
        String aggKey = "TEST#" + fingerprint + "#" + period;
        String dimension = "DATE#" + periodKey + "#" + envStageDimension(environment, stage);
        String entityPeriod = "TEST#" + period;
        aggregateRepository.addTestCaseAggregate(aggKey, dimension, 1, failCount, updatedAt, entityPeriod, periodKey);
    }

    private String envStageDimension(String environment, String stage) {
        return "ENV#" + environment + "#STAGE#" + stage;
    }
}
