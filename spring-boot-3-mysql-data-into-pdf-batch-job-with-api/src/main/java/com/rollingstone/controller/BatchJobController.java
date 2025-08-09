package com.rollingstone.controller;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/batch")
public class BatchJobController {

    @Autowired
    private JobLauncher jobLauncher;
    @Autowired private Job customerReportJob;

    @PostMapping("/run")
    public ResponseEntity<String> runReportJob(
            @RequestParam String query,
            @RequestParam(defaultValue = "/tmp") String outputPath) throws Exception {

        JobParameters jobParameters = new JobParametersBuilder()
                .addString("query", query)
                .addString("outputPath", outputPath)
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();

        JobExecution execution = jobLauncher.run(customerReportJob, jobParameters);

        return ResponseEntity.ok("Job Status: " + execution.getStatus());
    }
}

