package com.example.testresults.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.testresults.dto.IngestRequest;
import com.example.testresults.dto.IngestResponse;
import com.example.testresults.service.IngestionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/test-runs")
@Validated
public class IngestionController {
    private final IngestionService ingestionService;

    public IngestionController(IngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @PostMapping
    public ResponseEntity<IngestResponse> ingest(@Valid @RequestBody IngestRequest request) {
        IngestResponse response = ingestionService.ingest(request);
        if ("duplicate".equalsIgnoreCase(response.getStatus())) {
            return ResponseEntity.status(HttpStatus.OK).body(response);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
