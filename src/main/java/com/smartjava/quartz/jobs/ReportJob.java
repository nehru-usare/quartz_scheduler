package com.smartjava.quartz.jobs;


import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.io.FileOutputStream;
import java.io.OutputStream;

@DisallowConcurrentExecution
@Component("reportJobBean")
public class ReportJob implements Job {
    private static final Logger log = LoggerFactory.getLogger(ReportJob.class);

    @Autowired
    private DataSource dataSource;

    @Override
    public void execute(JobExecutionContext context) {
        String reportKey = context.getMergedJobDataMap().getString("reportKey");
        log.info("ReportJob start: {}", reportKey);
        long start = System.currentTimeMillis();
        try (Connection conn = dataSource.getConnection()) {
            // stream query and write result to file (avoid buffering)
            PreparedStatement ps = conn.prepareStatement("SELECT COL1, COL2 FROM MY_TABLE WHERE ROWNUM <= 1000");
            try (ResultSet rs = ps.executeQuery();
                 OutputStream out = new FileOutputStream("/tmp/report-" + System.currentTimeMillis() + ".csv")) {
                // write CSV in streaming fashion
                while (rs.next()) {
                    String line = rs.getString(1) + "," + rs.getString(2) + "\n";
                    out.write(line.getBytes());
                }
            }
            log.info("ReportJob finished: {} in {} ms", reportKey, System.currentTimeMillis() - start);
        } catch (Throwable t) {
            log.error("ReportJob failed", t);
        }
    }
}
