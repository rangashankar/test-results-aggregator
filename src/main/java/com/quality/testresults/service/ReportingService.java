package com.quality.testresults.service;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.quality.testresults.dto.FlakyTestStat;
import com.quality.testresults.dto.TestCaseEnvStats;
import com.quality.testresults.model.AggregateItem;
import com.quality.testresults.model.PeriodType;
import com.quality.testresults.repository.AggregateRepository;
import com.quality.testresults.util.PeriodKeyUtil;

@Service
public class ReportingService {
    private final AggregateRepository aggregateRepository;

    public ReportingService(AggregateRepository aggregateRepository) {
        this.aggregateRepository = aggregateRepository;
    }

    public List<FlakyTestStat> getFlakyTests(PeriodType periodType, int count, long minRuns,
            double minFailRate, double maxFailRate, String environment, String stage) {
        String entityPeriod = "TEST#" + periodType;
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        String startKey = periodKey(periodType, today, count - 1);
        String endKey = periodKey(periodType, today, 0);

        List<AggregateItem> items = aggregateRepository.queryByEntityPeriod(entityPeriod, startKey, endKey);
        Map<String, long[]> stats = new HashMap<>();
        String envStageToken = null;
        if (environment != null && stage != null) {
            envStageToken = "ENV#" + environment + "#STAGE#" + stage;
        }

        for (AggregateItem item : items) {
            if (envStageToken != null && (item.getDimension() == null || !item.getDimension().contains(envStageToken))) {
                continue;
            }
            String aggKey = item.getAggKey();
            if (aggKey == null || !aggKey.startsWith("TEST#")) {
                continue;
            }
            String fingerprint = extractFingerprint(aggKey);
            long[] counts = stats.computeIfAbsent(fingerprint, key -> new long[2]);
            counts[0] += valueOrZero(item.getRunCount());
            counts[1] += valueOrZero(item.getFailCount());
        }

        List<FlakyTestStat> results = new ArrayList<>();
        for (Map.Entry<String, long[]> entry : stats.entrySet()) {
            long runs = entry.getValue()[0];
            long fails = entry.getValue()[1];
            if (runs < minRuns) {
                continue;
            }
            double rate = runs == 0 ? 0 : (double) fails / (double) runs;
            if (rate >= minFailRate && rate <= maxFailRate) {
                results.add(new FlakyTestStat(entry.getKey(), runs, fails, rate));
            }
        }

        return results;
    }

    public List<TestCaseEnvStats> getCrossEnvironmentStats(String fingerprint, PeriodType periodType, int count) {
        List<TestCaseEnvStats> results = new ArrayList<>();
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        String aggKey = "TEST#" + fingerprint + "#" + periodType;
        Set<String> periodKeys = new HashSet<>();

        for (int i = 0; i < count; i++) {
            periodKeys.add(periodKey(periodType, today, i));
        }

        for (String periodKey : periodKeys) {
            List<AggregateItem> items = aggregateRepository.queryByAggKeyAndDimensionPrefix(aggKey, "DATE#" + periodKey);
            for (AggregateItem item : items) {
                EnvStage envStage = parseEnvStage(item.getDimension());
                if (envStage == null) {
                    continue;
                }
                results.add(new TestCaseEnvStats(
                        periodKey,
                        envStage.environment,
                        envStage.stage,
                        valueOrZero(item.getRunCount()),
                        valueOrZero(item.getFailCount())));
            }
        }

        return results;
    }

    private String extractFingerprint(String aggKey) {
        String[] parts = aggKey.split("#", 3);
        if (parts.length < 3) {
            return aggKey;
        }
        return parts[1];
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

    private long valueOrZero(Long value) {
        return value == null ? 0 : value;
    }

    private EnvStage parseEnvStage(String dimension) {
        if (dimension == null) {
            return null;
        }
        int envIndex = dimension.indexOf("ENV#");
        if (envIndex < 0) {
            return null;
        }
        String[] parts = dimension.substring(envIndex).split("#");
        if (parts.length < 4) {
            return null;
        }
        return new EnvStage(parts[1], parts[3]);
    }

    private static class EnvStage {
        private final String environment;
        private final String stage;

        private EnvStage(String environment, String stage) {
            this.environment = environment;
            this.stage = stage;
        }
    }
}
