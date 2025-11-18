package com.resumeshortlisting.controller;

import com.resumeshortlisting.entity.JobPosting;
import com.resumeshortlisting.entity.Resume;
import com.resumeshortlisting.entity.ResumeStatus;
import com.resumeshortlisting.service.JobPostingService;
import com.resumeshortlisting.service.ResumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    @Autowired
    private JobPostingService jobPostingService;

    @Autowired
    private ResumeService resumeService;

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // Get basic counts
        List<JobPosting> allJobs = jobPostingService.getAllJobPostings();
        List<Resume> allResumes = resumeService.getAllResumes();
        
        stats.put("totalJobs", allJobs.size());
        stats.put("totalResumes", allResumes.size());
        stats.put("pendingResumes", resumeService.getResumesByStatus(ResumeStatus.PENDING).size());
        stats.put("shortlistedResumes", resumeService.getResumesByStatus(ResumeStatus.SHORTLISTED).size());
        
        // Get recent jobs (last 5)
        List<JobPosting> recentJobs = allJobs.stream()
                .sorted((j1, j2) -> j2.getPostedAt().compareTo(j1.getPostedAt()))
                .limit(5)
                .toList();
        stats.put("recentJobs", recentJobs);
        
        // Get recent resumes (last 5)
        List<Resume> recentResumes = allResumes.stream()
                .sorted((r1, r2) -> r2.getUploadedAt().compareTo(r1.getUploadedAt()))
                .limit(5)
                .toList();
        stats.put("recentResumes", recentResumes);
        
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/job-stats/{jobId}")
    public ResponseEntity<Map<String, Object>> getJobStats(@PathVariable Long jobId) {
        Map<String, Object> stats = new HashMap<>();
        
        List<Resume> jobResumes = resumeService.getResumesByJobId(jobId);
        
        stats.put("totalApplications", jobResumes.size());
        stats.put("pendingApplications", jobResumes.stream()
                .filter(r -> r.getStatus() == ResumeStatus.PENDING)
                .count());
        stats.put("shortlistedApplications", jobResumes.stream()
                .filter(r -> r.getStatus() == ResumeStatus.SHORTLISTED)
                .count());
        stats.put("acceptedApplications", jobResumes.stream()
                .filter(r -> r.getStatus() == ResumeStatus.ACCEPTED)
                .count());
        stats.put("rejectedApplications", jobResumes.stream()
                .filter(r -> r.getStatus() == ResumeStatus.REJECTED)
                .count());
        
        // Average score
        double avgScore = jobResumes.stream()
                .filter(r -> r.getScore() != null)
                .mapToDouble(Resume::getScore)
                .average()
                .orElse(0.0);
        stats.put("averageScore", avgScore);
        
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/company-stats")
    public ResponseEntity<Map<String, Object>> getCompanyStats(@RequestParam String company) {
        Map<String, Object> stats = new HashMap<>();
        
        List<JobPosting> companyJobs = jobPostingService.getJobPostingsByCompany(company);
        stats.put("totalJobs", companyJobs.size());
        stats.put("activeJobs", companyJobs.stream()
                .filter(j -> j.getStatus().toString().equals("ACTIVE"))
                .count());
        
        // Get total applications for all company jobs
        long totalApplications = companyJobs.stream()
                .mapToLong(job -> resumeService.getResumesByJobId(job.getId()).size())
                .sum();
        stats.put("totalApplications", totalApplications);
        
        return ResponseEntity.ok(stats);
    }
}