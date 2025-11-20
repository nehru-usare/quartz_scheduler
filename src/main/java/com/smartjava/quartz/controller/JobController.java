package com.smartjava.quartz.controller;


import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.smartjava.quartz.jobs.EmailJob;
import com.smartjava.quartz.service.JobSchedulerService;

@RestController
@RequestMapping("/internal/jobs")
public class JobController {

    @Autowired
    private JobSchedulerService schedulerService;

    @PostMapping("/cron")
    public ResponseEntity<?> createCron(@RequestBody Map<String,String> payload) throws Exception {
        // payload: jobId, group, beanName, methodName, cron
        schedulerService.scheduleCronJob(payload.get("jobId"), payload.get("group"),
                                         payload.get("beanName"), payload.get("methodName"),
                                         payload.get("cron"));
        return ResponseEntity.ok("scheduled");
    }

    @PostMapping("/simple")
    public ResponseEntity<?> createSimple(@RequestBody Map<String,String> payload) throws Exception {
        // payload: jobId, group, jobClass, repeatIntervalSeconds (and optional params prefixed param.)
        // For simplicity handle EmailJob specially:
        if ("EmailJob".equals(payload.get("jobClass"))) {
            schedulerService.scheduleSimpleJob(payload.get("jobId"), payload.get("group"),
                    EmailJob.class, Map.of(
                            "to", payload.get("to"),
                            "subject", payload.get("subject"),
                            "body", payload.get("body")
                    ), Integer.parseInt(payload.get("repeatIntervalSeconds")));
            return ResponseEntity.ok("scheduled email job");
        }
        return ResponseEntity.badRequest().body("unsupported jobClass");
    }

    @DeleteMapping("/{group}/{jobId}")
    public ResponseEntity<?> delete(@PathVariable String group, @PathVariable String jobId) throws Exception {
        boolean ok = schedulerService.unscheduleJob(jobId, group);
        return ok ? ResponseEntity.ok("deleted") : ResponseEntity.notFound().build();
    }
}
