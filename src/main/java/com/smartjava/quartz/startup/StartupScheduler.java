package com.smartjava.quartz.startup;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.smartjava.quartz.jobs.EmailJob;
import com.smartjava.quartz.service.JobSchedulerService;

@Component
public class StartupScheduler {

    @Autowired
    private JobSchedulerService schedulerService;

    @EventListener(ContextRefreshedEvent.class)
    public void onStart() {
        try {
            if (!schedulerService.jobExists("email-job", "reports")) {
                schedulerService.scheduleSimpleJob("email-job", "reports", EmailJob.class,
                        Map.of("to","ops@example.com","subject","Periodic","body","Hello"), 300);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
