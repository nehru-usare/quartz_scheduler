package com.smartjava.quartz.jobs;


import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;

public class GenericQuartzJob implements Job, ApplicationContextAware {
    private static final Logger log = LoggerFactory.getLogger(GenericQuartzJob.class);

    public static final String BEAN_NAME = "beanName";
    public static final String METHOD_NAME = "methodName";
    public static final String JOB_CLASS = "jobClass";

    private ApplicationContext applicationContext;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        try {
            String beanName = context.getMergedJobDataMap().getString(BEAN_NAME);
            String methodName = context.getMergedJobDataMap().getString(METHOD_NAME);
            String jobClass = context.getMergedJobDataMap().getString(JOB_CLASS);

            if (beanName != null && methodName != null) {
                Object bean = applicationContext.getBean(beanName);
                Method m = bean.getClass().getMethod(methodName);
                log.info("GenericQuartzJob invoking {}.{}()", beanName, methodName);
                m.invoke(bean);
            } else if (jobClass != null) {
                Class<?> clazz = Class.forName(jobClass);
                Object bean = applicationContext.getBean(clazz);
                if (bean instanceof Runnable) {
                    ((Runnable) bean).run();
                } else if (bean instanceof Job) {
                    ((Job) bean).execute(context);
                } else {
                    log.warn("Bean {} is not Runnable or Job", jobClass);
                }
            } else {
                log.error("GenericQuartzJob misconfigured: missing beanName/methodName/jobClass");
            }
        } catch (Exception e) {
            log.error("Error in GenericQuartzJob", e);
            throw new JobExecutionException(e, false);
        }
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }
}
