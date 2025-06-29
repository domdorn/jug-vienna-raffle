package com.dominikdorn.javavienna.portal.port.out;

public interface EmailPort {
    void sendEmail(String to, String subject, String body);
    void sendHtmlEmail(String to, String subject, String htmlBody);
}