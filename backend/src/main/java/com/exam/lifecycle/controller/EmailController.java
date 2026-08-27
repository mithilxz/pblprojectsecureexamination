package com.exam.lifecycle.controller;

import com.exam.lifecycle.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mail")
@CrossOrigin(origins = "*")
public class EmailController {

    @Autowired
    private EmailService emailService;

    public static class TrustMailRequest {
        private String paperTitle;
        private String courseCode;
        private List<AdminItem> adminEntries;

        public String getPaperTitle() { return paperTitle; }
        public void setPaperTitle(String paperTitle) { this.paperTitle = paperTitle; }

        public String getCourseCode() { return courseCode; }
        public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

        public List<AdminItem> getAdminEntries() { return adminEntries; }
        public void setAdminEntries(List<AdminItem> adminEntries) { this.adminEntries = adminEntries; }
    }

    public static class AdminItem {
        private String email;
        private String designation;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getDesignation() { return designation; }
        public void setDesignation(String designation) { this.designation = designation; }
    }

    public static class PreExamMailRequest {
        private String paperTitle;
        private String examStartTime;
        private List<String> adminEmails;

        public String getPaperTitle() { return paperTitle; }
        public void setPaperTitle(String paperTitle) { this.paperTitle = paperTitle; }

        public String getExamStartTime() { return examStartTime; }
        public void setExamStartTime(String examStartTime) { this.examStartTime = examStartTime; }

        public List<String> getAdminEmails() { return adminEmails; }
        public void setAdminEmails(List<String> adminEmails) { this.adminEmails = adminEmails; }
    }

    @PostMapping("/send-trust-notifications")
    public ResponseEntity<Map<String, Object>> sendTrustNotifications(@RequestBody TrustMailRequest request) {
        List<Map<String, Object>> results = new ArrayList<>();
        if (request.getAdminEntries() != null) {
            for (AdminItem item : request.getAdminEntries()) {
                Map<String, Object> res = emailService.sendImmediateTrustEmail(
                    item.getEmail(),
                    item.getDesignation() != null ? item.getDesignation() : "Administrator",
                    request.getPaperTitle() != null ? request.getPaperTitle() : "Secure Examination Paper",
                    request.getCourseCode() != null ? request.getCourseCode() : "22CSE71"
                );
                results.add(res);
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Immediate trust email notifications processed for " + results.size() + " administrators.");
        response.put("details", results);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/send-pre-exam-passwords")
    public ResponseEntity<Map<String, Object>> sendPreExamPasswords(@RequestBody PreExamMailRequest request) {
        List<Map<String, Object>> results = new ArrayList<>();
        if (request.getAdminEmails() != null) {
            int idx = 1;
            for (String email : request.getAdminEmails()) {
                Map<String, Object> res = emailService.sendPreExamPasswordEmail(
                    email,
                    request.getPaperTitle() != null ? request.getPaperTitle() : "Secure Examination Paper",
                    request.getExamStartTime() != null ? request.getExamStartTime() : "09:30 AM",
                    String.valueOf(idx++)
                );
                results.add(res);
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Automatic 10-minute pre-exam password release emails processed for " + results.size() + " administrators.");
        response.put("details", results);
        return ResponseEntity.ok(response);
    }
}
