package com.dominikdorn.javavienna.portal.adapter.out.email;

import org.springframework.stereotype.Component;

import com.dominikdorn.javavienna.portal.port.out.EmailPort;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Simple email adapter that logs emails to console. In production, this would be replaced with a
 * real email service.
 */
@Component
public class LoggingEmailAdapter implements EmailPort {

  private static final Logger log = LoggerFactory.getLogger(LoggingEmailAdapter.class);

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
