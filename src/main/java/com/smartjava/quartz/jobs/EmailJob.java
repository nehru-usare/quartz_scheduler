package com.smartjava.quartz.jobs;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartjava.quartz.mail.AdvancedMailRequest;
import com.smartjava.quartz.mail.MailSenderService;

import jakarta.mail.MessagingException;

@DisallowConcurrentExecution
@Component("emailJobBean")
public class EmailJob implements Job {
    private static final Logger log = LoggerFactory.getLogger(EmailJob.class);

    @Autowired
    private MailSenderService mailService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void execute(JobExecutionContext context) {
        try {
            var data = context.getMergedJobDataMap();

            String to = data.getString("to");
            String subject = data.getString("subject");
            String body = data.getString("body");
            String simpleFlag = data.getString("simple"); // optional "true"/"false"
            String attachments = data.getString("attachments"); // CSV or JSON array
            String cc = data.getString("cc"); // comma separated
            String bcc = data.getString("bcc");
            String replyTo = data.getString("replyTo");
            String from = data.getString("from");
            String htmlFlag = data.getString("html"); // "true" to treat body as HTML
            String inlineImages = data.getString("inlineImages"); // format: cid=path;cid2=path2 or JSON map
            // custom headers could be passed as JSON in job data map
            String headersJson = data.getString("headers");

            boolean isSimple = "true".equalsIgnoreCase(simpleFlag) && (attachments == null || attachments.isEmpty());
            boolean isHtml = "true".equalsIgnoreCase(htmlFlag);

            if (isSimple) {
                // simple path: use SimpleMailMessage
                mailService.sendSimpleMessage(to != null ? to : "ops@example.com",
                        subject != null ? subject : "Quartz Email",
                        body != null ? body : "Scheduled message.");
                return;
            }

            // Build AdvancedMailRequest
            AdvancedMailRequest req = new AdvancedMailRequest();
            req.setTo(to != null ? to : "ops@example.com");
            req.setSubject(subject != null ? subject : "Quartz Email");
            req.setBody(body != null ? body : "");
            req.setHtml(isHtml);
            req.setFrom(from);

            if (cc != null && !cc.isEmpty()) {
                req.setCc(Arrays.stream(cc.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .toArray(String[]::new));
            }
            if (bcc != null && !bcc.isEmpty()) {
                req.setBcc(Arrays.stream(bcc.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .toArray(String[]::new));
            }
            if (replyTo != null && !replyTo.isEmpty()) {
                req.setReplyTo(replyTo);
            }

            // attachments: try parse as JSON array, otherwise treat as CSV
            List<String> attachmentList = parseListLike(attachments);
            req.setAttachmentPaths(attachmentList);

            // inline images: either JSON object or semicolon-separated pairs cid=path;...
            Map<String, String> inlineMap = parseInlineImages(inlineImages);
            req.setInlineImages(inlineMap);

            // headers: parse JSON if present
            if (headersJson != null && !headersJson.isBlank()) {
                try {
                    Map<String, String> map = objectMapper.readValue(headersJson, new TypeReference<>() {});
                    req.setHeaders(map);
                } catch (Exception ex) {
                    log.warn("Failed to parse headers JSON: {}", ex.getMessage());
                }
            }

            mailService.sendAdvancedMessage(req);

        } catch (MessagingException me) {
            log.error("Failed to send advanced email", me);
        } catch (Throwable t) {
            log.error("EmailJob failed", t);
        }
    }

    // Helper: parse CSV or JSON array string to list
    private List<String> parseListLike(String input) {
        if (input == null || input.isBlank()) return Collections.emptyList();
        input = input.trim();
        try {
            if (input.startsWith("[") && input.endsWith("]")) {
                // JSON array
                return objectMapper.readValue(input, new TypeReference<List<String>>() {});
            }
        } catch (Exception ex) {
            log.warn("Failed to parse attachments as JSON array, falling back to CSV: {}", ex.getMessage());
        }
        // CSV
        String[] parts = input.split(",");
        List<String> out = new ArrayList<>();
        for (String p : parts) {
            if (!p.isBlank()) out.add(p.trim());
        }
        return out;
    }

    // Helper: parse inline images from "cid=path;cid2=path2" OR JSON object
    private Map<String, String> parseInlineImages(String input) {
        if (input == null || input.isBlank()) return Collections.emptyMap();
        input = input.trim();
        try {
            if (input.startsWith("{") && input.endsWith("}")) {
                return objectMapper.readValue(input, new TypeReference<Map<String,String>>() {});
            }
        } catch (Exception ex) {
            log.warn("Failed to parse inlineImages JSON, falling back to simple parsing: {}", ex.getMessage());
        }

        Map<String,String> map = new LinkedHashMap<>();
        String[] pairs = input.split(";");
        for (String pair : pairs) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                String cid = kv[0].trim();
                String path = kv[1].trim();
                if (!cid.isEmpty() && !path.isEmpty()) {
                    map.put(cid, path);
                }
            }
        }
        return map;
    }
}
