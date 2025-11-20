package com.smartjava.quartz.mail;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class MailSenderServiceImpl implements MailSenderService {
    private static final Logger log = LoggerFactory.getLogger(MailSenderServiceImpl.class);

    private final JavaMailSender mailSender;

    @Autowired
    public MailSenderServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendSimpleMessage(String to, String subject, String text) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(text);
            mailSender.send(msg);
            log.info("Simple email sent to {}", to);
        } catch (Exception ex) {
            log.error("Failed to send simple email to {}", to, ex);
        }
    }

    @Override
    public void sendAdvancedMessage(AdvancedMailRequest req) throws MessagingException {
        Objects.requireNonNull(req, "AdvancedMailRequest must not be null");
        MimeMessage message = mailSender.createMimeMessage();

        // true = multipart (for attachments); "UTF-8" recommended
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        // from (optional)
        if (req.getFrom() != null && !req.getFrom().isEmpty()) {
            helper.setFrom(req.getFrom());
        }

        // required fields
        helper.setTo(req.getTo());
        if (req.getCc() != null && req.getCc().length > 0) helper.setCc(req.getCc());
        if (req.getBcc() != null && req.getBcc().length > 0) helper.setBcc(req.getBcc());
        if (req.getReplyTo() != null && !req.getReplyTo().isEmpty()) helper.setReplyTo(req.getReplyTo());
        helper.setSubject(req.getSubject() != null ? req.getSubject() : "(no subject)");

        // body: allow HTML if requested
        helper.setText(req.getBody() != null ? req.getBody() : "", req.isHtml());

        // attachments
        List<String> attachments = req.getAttachmentPaths();
        if (attachments != null) {
            for (String path : attachments) {
                if (path == null || path.trim().isEmpty()) continue;
                File file = new File(path.trim());
                if (file.exists() && file.isFile()) {
                    FileSystemResource fr = new FileSystemResource(file);
                    helper.addAttachment(file.getName(), fr);
                    log.info("Added attachment: {}", path);
                } else {
                    log.warn("Attachment not found or not a file: {}", path);
                }
            }
        }

        // inline images (cid -> path)
        Map<String, String> inlineImages = req.getInlineImages();
        if (inlineImages != null) {
            for (Map.Entry<String, String> e : inlineImages.entrySet()) {
                String cid = e.getKey();
                String path = e.getValue();
                if (cid == null || path == null) continue;
                File file = new File(path.trim());
                if (file.exists() && file.isFile()) {
                    helper.addInline(cid, new FileSystemResource(file));
                    log.info("Added inline image cid={} -> {}", cid, path);
                } else {
                    log.warn("Inline image not found: {} -> {}", cid, path);
                }
            }
        }

        // custom headers (optional)
        Map<String, String> headers = req.getHeaders();
        if (headers != null) {
            headers.forEach((k, v) -> {
                try {
                    message.addHeader(k, v);
                } catch (Exception ex) {
                    log.warn("Could not add header {}: {}", k, ex.getMessage());
                }
            });
        }

        // send
        mailSender.send(message);
        log.info("Advanced email sent to {}", req.getTo());
    }
}
