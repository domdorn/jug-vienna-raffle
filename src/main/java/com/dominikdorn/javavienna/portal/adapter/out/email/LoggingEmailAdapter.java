package com.dominikdorn.javavienna.portal.adapter.out.email;

import com.dominikdorn.javavienna.portal.port.out.EmailPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Simple email adapter that logs emails to console.
 * In production, this would be replaced with a real email service.
 */
@Slf4j
@Component
public class LoggingEmailAdapter implements EmailPort {
    
    @Override
    public void sendEmail(String to, String subject, String body) {
        log.info("=== EMAIL ===");
        log.info("To: {}", to);
        log.info("Subject: {}", subject);
        log.info("Body:\n{}", body);
        log.info("=============");
    }
    
    @Override
    public void sendHtmlEmail(String to, String subject, String htmlBody) {
        log.info("=== HTML EMAIL ===");
        log.info("To: {}", to);
        log.info("Subject: {}", subject);
        log.info("HTML Body:\n{}", htmlBody);
        log.info("==================");
    }
}