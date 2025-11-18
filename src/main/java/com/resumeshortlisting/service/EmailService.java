package com.resumeshortlisting.service;

import com.resumeshortlisting.entity.Resume;
import com.resumeshortlisting.entity.JobPosting;
import com.resumeshortlisting.repository.ResumeRepository;
import com.resumeshortlisting.repository.JobPostingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private JobPostingRepository jobPostingRepository;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sendAcceptanceEmail(Long resumeId) {
        Optional<Resume> resumeOpt = resumeRepository.findById(resumeId);
        if (resumeOpt.isPresent()) {
            Resume resume = resumeOpt.get();
            JobPosting job = resume.getJobPosting();
            
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(resume.getCandidateEmail());
            message.setSubject("Congratulations! Your application has been accepted");
            
            String body = String.format(
                "Dear %s,\n\n" +
                "We are pleased to inform you that your application for the position of %s at %s has been accepted!\n\n" +
                "Your resume demonstrated excellent qualifications and experience that align perfectly with our requirements.\n\n" +
                "Our team will contact you within the next few days to discuss the next steps in the hiring process.\n\n" +
                "Thank you for your interest in joining our team.\n\n" +
                "Best regards,\n" +
                "The Hiring Team",
                resume.getCandidateName(),
                job != null ? job.getTitle() : "the position",
                job != null ? job.getCompany() : "our company"
            );
            
            message.setText(body);
            mailSender.send(message);
        }
    }

    public void sendRejectionEmail(Long resumeId) {
        Optional<Resume> resumeOpt = resumeRepository.findById(resumeId);
        if (resumeOpt.isPresent()) {
            Resume resume = resumeOpt.get();
            JobPosting job = resume.getJobPosting();
            
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(resume.getCandidateEmail());
            message.setSubject("Application Status Update");
            
            String body = String.format(
                "Dear %s,\n\n" +
                "Thank you for your interest in the position of %s at %s and for taking the time to submit your application.\n\n" +
                "After careful consideration of your qualifications and experience, we regret to inform you that we have decided to move forward with other candidates whose backgrounds more closely align with our current needs.\n\n" +
                "We appreciate your interest in our company and encourage you to apply for future opportunities that match your skills and experience.\n\n" +
                "We wish you the best in your job search and future endeavors.\n\n" +
                "Best regards,\n" +
                "The Hiring Team",
                resume.getCandidateName(),
                job != null ? job.getTitle() : "the position",
                job != null ? job.getCompany() : "our company"
            );
            
            message.setText(body);
            mailSender.send(message);
        }
    }

    public void sendShortlistEmail(Long resumeId) {
        Optional<Resume> resumeOpt = resumeRepository.findById(resumeId);
        if (resumeOpt.isPresent()) {
            Resume resume = resumeOpt.get();
            JobPosting job = resume.getJobPosting();
            
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(resume.getCandidateEmail());
            message.setSubject("Your application has been shortlisted!");
            
            String body = String.format(
                "Dear %s,\n\n" +
                "Great news! Your application for the position of %s at %s has been shortlisted!\n\n" +
                "Your qualifications and experience have impressed our hiring team, and we would like to move forward with your application.\n\n" +
                "You will receive a follow-up email within the next few days with details about the next steps in our interview process.\n\n" +
                "Please ensure your contact information is up to date and that you are available for interviews.\n\n" +
                "Thank you for your interest in joining our team.\n\n" +
                "Best regards,\n" +
                "The Hiring Team",
                resume.getCandidateName(),
                job != null ? job.getTitle() : "the position",
                job != null ? job.getCompany() : "our company"
            );
            
            message.setText(body);
            mailSender.send(message);
        }
    }

    public void sendInterviewInvitationEmail(Long resumeId, String interviewDetails) {
        Optional<Resume> resumeOpt = resumeRepository.findById(resumeId);
        if (resumeOpt.isPresent()) {
            Resume resume = resumeOpt.get();
            JobPosting job = resume.getJobPosting();
            
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(resume.getCandidateEmail());
            message.setSubject("Interview Invitation");
            
            String body = String.format(
                "Dear %s,\n\n" +
                "We are pleased to invite you for an interview for the position of %s at %s.\n\n" +
                "Interview Details:\n%s\n\n" +
                "Please confirm your attendance by replying to this email.\n\n" +
                "If you have any questions or need to reschedule, please contact us as soon as possible.\n\n" +
                "We look forward to meeting you!\n\n" +
                "Best regards,\n" +
                "The Hiring Team",
                resume.getCandidateName(),
                job != null ? job.getTitle() : "the position",
                job != null ? job.getCompany() : "our company",
                interviewDetails
            );
            
            message.setText(body);
            mailSender.send(message);
        }
    }

    public void sendCustomEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }
}