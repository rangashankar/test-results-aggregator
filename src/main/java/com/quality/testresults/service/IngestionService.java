package com.quality.testresults.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.quality.testresults.dto.IngestRequest;
import com.quality.testresults.dto.IngestResponse;
import com.quality.testresults.dto.TestCaseResult;
import com.quality.testresults.model.TestResultItem;
import com.quality.testresults.model.TestRunItem;
import com.quality.testresults.repository.TestResultRepository;
import com.quality.testresults.repository.TestRunRepository;
import com.quality.testresults.util.HashingUtil;

@Service
public class IngestionService {
    private final TestRunRepository testRunRepository;
    private final TestResultRepository testResultRepository;
    private final AggregationService aggregationService;
    private final S3StorageService s3StorageService;

    public IngestionService(TestRunRepository testRunRepository,
            TestResultRepository testResultRepository,
            AggregationService aggregationService,
            S3StorageService s3StorageService) {
        this.testRunRepository = testRunRepository;
        this.testResultRepository = testResultRepository;
        this.aggregationService = aggregationService;
        this.s3StorageService = s3StorageService;
    }

    public IngestResponse ingest(IngestRequest request) {
        String idempotencyKey = buildIdempotencyKey(request);
        String runId = UUID.randomUUID().toString();
        Instant runAt = request.getRunAt();

        Optional<TestRunItem> existing = testRunRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return new IngestResponse(existing.get().getRunId(), "duplicate");
        }

        String s3Key = s3StorageService.storeRawPayload(request, runId, runAt);

        TestRunItem runItem = new TestRunItem();
        runItem.setIdempotencyKey(idempotencyKey);
        runItem.setRunId(runId);
        runItem.setRunIdGsi(runId);
        runItem.setEnvStage(envStageKey(request.getEnvironment(), request.getStage()));
        runItem.setRunAt(runAt.toString());
        runItem.setJobName(request.getJenkinsJobName());
        runItem.setBuildNumber(request.getJenkinsBuildNumber());
        runItem.setPipelineId(request.getPipelineId());
        runItem.setEnvironment(request.getEnvironment());
        runItem.setStage(request.getStage());
        runItem.setStatus(request.getSummary().getFailed() > 0 ? "failed" : "success");
        runItem.setTotalTests(request.getSummary().getTotal());
        runItem.setPassed(request.getSummary().getPassed());
        runItem.setFailed(request.getSummary().getFailed());
        runItem.setSkipped(request.getSummary().getSkipped());
        runItem.setDurationMs(request.getSummary().getDurationMs());
        runItem.setS3Key(s3Key);

        Optional<TestRunItem> stored = testRunRepository.saveIfAbsent(runItem);
        if (stored.isEmpty() || !stored.get().getRunId().equals(runId)) {
            String existingRunId = stored.map(TestRunItem::getRunId).orElse(runId);
            return new IngestResponse(existingRunId, "duplicate");
        }

        List<TestResultItem> results = new ArrayList<>(request.getTests().size());
        List<String> fingerprints = new ArrayList<>(request.getTests().size());

        for (TestCaseResult test : request.getTests()) {
            String fingerprint = HashingUtil.sha256(test.getSuite() + "|" + test.getClassName() + "|" + test.getName());
            fingerprints.add(fingerprint);

            TestResultItem resultItem = new TestResultItem();
            resultItem.setRunId(runId);
            resultItem.setTestCaseFingerprint(fingerprint);
            resultItem.setTestCaseFingerprintGsi(fingerprint);
            resultItem.setRunAt(runAt.toString());
            resultItem.setEnvStage(envStageKey(request.getEnvironment(), request.getStage()));
            resultItem.setRunAtEnv(runAt.toString());
            resultItem.setSuite(test.getSuite());
            resultItem.setClassName(test.getClassName());
            resultItem.setTestName(test.getName());
            resultItem.setStatus(test.getStatus());
            resultItem.setDurationMs(test.getDurationMs());
            resultItem.setErrorType(test.getErrorType());
            resultItem.setErrorMessage(test.getErrorMessage());
            resultItem.setStackTrace(test.getStackTrace());
            resultItem.setEnvironment(request.getEnvironment());
            resultItem.setStage(request.getStage());
            results.add(resultItem);
        }

        testResultRepository.saveAll(results);
        aggregationService.updateRunAggregates(request.getEnvironment(), request.getStage(), runAt, request.getSummary());
        aggregationService.updateTestCaseAggregates(request.getEnvironment(), request.getStage(), runAt,
                request.getTests(), fingerprints);

        return new IngestResponse(runId, "stored");
    }

    private String buildIdempotencyKey(IngestRequest request) {
        return request.getJenkinsJobName() + "|" + request.getJenkinsBuildNumber() + "|"
                + request.getEnvironment() + "|" + request.getStage();
    }

    private String envStageKey(String environment, String stage) {
        return "ENV#" + environment + "#STAGE#" + stage;
    }
}
