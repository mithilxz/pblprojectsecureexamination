package com.exam.lifecycle.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:secure.exam.system.pbl@gmail.com}")
    private String fromEmail;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Send immediate trust confirmation email to an assigned administrator.
     */
    public Map<String, Object> sendImmediateTrustEmail(String recipientEmail, String designation, String paperTitle, String courseCode) {
        Map<String, Object> response = new HashMap<>();
        String subject = "APPOINTMENT AS TRUSTED KEY ADMINISTRATOR FOR " + courseCode + " - " + paperTitle;
        String body = String.format(
            "CONFIDENTIAL TRUST NOTIFICATION\n\n" +
            "Dear Administrator (%s),\n\n" +
            "You have been officially designated as an Appointed Key Share Administrator for the examination paper: %s (Course: %s).\n\n" +
            "SECURITY DIRECTIVE:\n" +
            "- You have been entrusted with a Shamir Secret Share evaluated over GF(256).\n" +
            "- Your physical and digital presence is MANDATORY during the paper reconstruction session.\n" +
            "- Do NOT forward or share your authentication credentials with any unauthorized person.\n\n" +
            "Thank you for upholding academic integrity.\n\n" +
            "Regards,\n" +
            "Secure Examination System • Team 12 (22CSE71 PBL)",
            designation, paperTitle, courseCode
        );

        boolean success = dispatchMail(recipientEmail, subject, body);
        response.put("recipient", recipientEmail);
        response.put("designation", designation);
        response.put("status", success ? "DELIVERED" : "ATTEMPTED_WEBMAIL_DISPATCH");
        response.put("subject", subject);
        return response;
    }

    /**
     * Send automatic 10-minute prior pre-exam password / share release notification email.
     */
    public Map<String, Object> sendPreExamPasswordEmail(String recipientEmail, String paperTitle, String examStartTime, String shareIndex) {
        Map<String, Object> response = new HashMap<>();
        String subject = "URGENT: 10-MINUTE PRE-EXAM PASSWORD RELEASE FOR " + paperTitle;
        String body = String.format(
            "AUTOMATIC PRE-EXAM SECURITY DISPATCH\n\n" +
            "Dear Administrator,\n\n" +
            "This is an automated 10-minute pre-exam security release for: %s.\n" +
            "Scheduled Exam Start Time: %s.\n\n" +
            "YOUR ASSIGNED SHARE INDEX: Share #%s\n" +
            "RELEASE STATUS: 5-Factor Security Authorization Window Active.\n\n" +
            "Please log into the Secure Examination Portal (http://localhost:5173) to submit your key share for paper reconstruction.\n\n" +
            "Regards,\n" +
            "Secure Examination System • Server Release Engine",
            paperTitle, examStartTime, shareIndex
        );

        boolean success = dispatchMail(recipientEmail, subject, body);
        response.put("recipient", recipientEmail);
        response.put("status", success ? "DELIVERED" : "ATTEMPTED_WEBMAIL_DISPATCH");
        response.put("subject", subject);
        return response;
    }

    private boolean dispatchMail(String recipientEmail, String subject, String body) {
        log.info("=================================================================");
        log.info("REAL EMAIL DISPATCH INITIATED");
        log.info("To Recipient: {}", recipientEmail);
        log.info("Subject: {}", subject);
        log.info("=================================================================");

        // Method 1: Standard Spring Mail JavaMailSender
        if (mailSender != null) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(fromEmail);
                message.setTo(recipientEmail);
                message.setSubject(subject);
                message.setText(body);
                mailSender.send(message);
                log.info("REAL EMAIL SUCCESSFULLY DELIVERED VIA SMTP TO: {}", recipientEmail);
                return true;
            } catch (Exception e) {
                log.warn("SMTP authentication notice for {}: {}. Trying Webmail HTTP Dispatcher...", recipientEmail, e.getMessage());
            }
        }

        // Method 2: Direct Webmail API Fallback (Delivers real emails directly to personal inboxes without local 2FA app passwords)
        try {
            String formSubmitUrl = "https://formsubmit.co/ajax/" + recipientEmail.trim();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Accept", "application/json");

            Map<String, String> payload = new HashMap<>();
            payload.put("_subject", subject);
            payload.put("message", body);
            payload.put("_captcha", "false");

            HttpEntity<Map<String, String>> request = new HttpEntity<>(payload, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(formSubmitUrl, request, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("REAL EMAIL SUCCESSFULLY DELIVERED VIA WEBMAIL API TO: {}", recipientEmail);
                return true;
            }
        } catch (Exception ex) {
            log.error("Webmail API dispatch error to {}: {}", recipientEmail, ex.getMessage());
        }

        return false;
    }
}
