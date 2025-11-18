package com.resumeshortlisting.controller;

import com.resumeshortlisting.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/emails")
@CrossOrigin(origins = "*")
public class EmailController {

    @Autowired
    private EmailService emailService;

    @PostMapping("/acceptance/{resumeId}")
    public ResponseEntity<String> sendAcceptanceEmail(@PathVariable Long resumeId) {
        try {
            emailService.sendAcceptanceEmail(resumeId);
            return ResponseEntity.ok("Acceptance email sent successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to send acceptance email: " + e.getMessage());
        }
    }

    @PostMapping("/rejection/{resumeId}")
    public ResponseEntity<String> sendRejectionEmail(@PathVariable Long resumeId) {
        try {
            emailService.sendRejectionEmail(resumeId);
            return ResponseEntity.ok("Rejection email sent successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to send rejection email: " + e.getMessage());
        }
    }

    @PostMapping("/shortlist/{resumeId}")
    public ResponseEntity<String> sendShortlistEmail(@PathVariable Long resumeId) {
        try {
            emailService.sendShortlistEmail(resumeId);
            return ResponseEntity.ok("Shortlist email sent successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to send shortlist email: " + e.getMessage());
        }
    }

    @PostMapping("/interview/{resumeId}")
    public ResponseEntity<String> sendInterviewInvitation(
            @PathVariable Long resumeId, 
            @RequestBody Map<String, String> request) {
        try {
            String interviewDetails = request.get("interviewDetails");
            emailService.sendInterviewInvitationEmail(resumeId, interviewDetails);
            return ResponseEntity.ok("Interview invitation sent successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to send interview invitation: " + e.getMessage());
        }
    }

    @PostMapping("/custom")
    public ResponseEntity<String> sendCustomEmail(@RequestBody Map<String, String> request) {
        try {
            String to = request.get("to");
            String subject = request.get("subject");
            String body = request.get("body");
            
            if (to == null || subject == null || body == null) {
                return ResponseEntity.badRequest().body("Missing required fields: to, subject, body");
            }
            
            emailService.sendCustomEmail(to, subject, body);
            return ResponseEntity.ok("Custom email sent successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to send custom email: " + e.getMessage());
        }
    }
}