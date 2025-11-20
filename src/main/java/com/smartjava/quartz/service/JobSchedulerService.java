package com.smartjava.quartz.service;

import java.util.Date;
import java.util.Map;

import org.quartz.CronScheduleBuilder;
import org.quartz.Job;
import org.quartz.JobBuilder;
import org.quartz.JobDataMap;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.SimpleScheduleBuilder;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.smartjava.quartz.jobs.GenericQuartzJob;
 
@Service
public class JobSchedulerService {

    @Autowired
    private Scheduler scheduler;

    public void scheduleCronJob(String jobId, String group, String beanName, String methodName, String cron) throws SchedulerException {
        JobDetail jobDetail = JobBuilder.newJob(GenericQuartzJob.class)
                .withIdentity(jobId, group)
                .usingJobData(GenericQuartzJob.BEAN_NAME, beanName)
                .usingJobData(GenericQuartzJob.METHOD_NAME, methodName)
                .build();

        CronScheduleBuilder csb = CronScheduleBuilder.cronSchedule(cron).withMisfireHandlingInstructionDoNothing();

        Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity(jobId + "-trigger", group)
                .withSchedule(csb)
                .startNow()
                .build();

        scheduler.scheduleJob(jobDetail, trigger);
    }

    public void scheduleSimpleJob(String jobId, String group, Class<? extends Job> jobClass, Map<String, String> params, int repeatIntervalSeconds) throws SchedulerException {
        JobDataMap data = new JobDataMap();
        data.putAll(params);
        JobDetail jobDetail = JobBuilder.newJob(jobClass).withIdentity(jobId, group).setJobData(data).build();

        SimpleScheduleBuilder ssb = SimpleScheduleBuilder.simpleSchedule()
                .withIntervalInSeconds(repeatIntervalSeconds)
                .repeatForever()
                .withMisfireHandlingInstructionNextWithExistingCount();

        Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity(jobId + "-trigger", group)
                .startAt(new Date())
                .withSchedule(ssb)
                .build();

        scheduler.scheduleJob(jobDetail, trigger);
    }

    public boolean unscheduleJob(String jobId, String group) throws SchedulerException {
        JobKey key = JobKey.jobKey(jobId, group);
        return scheduler.deleteJob(key);
    }

    public boolean jobExists(String jobId, String group) throws SchedulerException {
        return scheduler.checkExists(JobKey.jobKey(jobId, group));
    }
}

