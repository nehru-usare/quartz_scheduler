package com.smartjava.quartz.mail;

import jakarta.mail.MessagingException;

public interface MailSenderService {
    void sendSimpleMessage(String to, String subject, String text);
    void sendAdvancedMessage(AdvancedMailRequest request) throws MessagingException;
}
