package com.quality.testresults;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import com.quality.testresults.config.AppProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class TestResultsAggregatorApplication {
    public static void main(String[] args) {
        SpringApplication.run(TestResultsAggregatorApplication.class, args);
    }
}
