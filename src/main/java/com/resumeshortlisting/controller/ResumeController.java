package com.resumeshortlisting.controller;

import com.resumeshortlisting.entity.Resume;
import com.resumeshortlisting.entity.ResumeStatus;
import com.resumeshortlisting.service.ResumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/resumes")
@CrossOrigin(origins = "*")
public class ResumeController {

    @Autowired
    private ResumeService resumeService;

    @GetMapping
    public ResponseEntity<List<Resume>> getAllResumes() {
        List<Resume> resumes = resumeService.getAllResumes();
        return ResponseEntity.ok(resumes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resume> getResumeById(@PathVariable Long id) {
        Optional<Resume> resume = resumeService.getResumeById(id);
        return resume.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<Resume>> getResumesByJobId(@PathVariable Long jobId) {
        List<Resume> resumes = resumeService.getResumesByJobId(jobId);
        return ResponseEntity.ok(resumes);
    }

    @PostMapping("/upload")
    public ResponseEntity<Resume> uploadResume(
            @RequestParam("file") MultipartFile file,
            @RequestParam("candidateName") String candidateName,
            @RequestParam("candidateEmail") String candidateEmail,
            @RequestParam(value = "jobPostingId", required = false) Long jobPostingId) {
        
        try {
            CompletableFuture<Resume> future = resumeService.processResumeUpload(
                file, candidateName, candidateEmail, jobPostingId);
            
            // For now, we'll wait for the result. In a production environment,
            // you might want to return immediately and provide a status endpoint
            Resume resume = future.get();
            return ResponseEntity.ok(resume);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/score")
    public ResponseEntity<Double> scoreResume(@PathVariable Long id, @RequestParam Long jobId) {
        try {
            double score = resumeService.scoreResume(id, jobId);
            return ResponseEntity.ok(score);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Resume> updateResumeStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            Resume updatedResume = resumeService.updateResumeStatus(id, 
                ResumeStatus.valueOf(status.toUpperCase()));
            return ResponseEntity.ok(updatedResume);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<Resume>> searchResumes(@RequestParam String q) {
        List<Resume> resumes = resumeService.searchResumes(q);
        return ResponseEntity.ok(resumes);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResume(@PathVariable Long id) {
        resumeService.deleteResume(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/top-scored/{jobId}")
    public ResponseEntity<List<Resume>> getTopScoredResumes(
            @PathVariable Long jobId, 
            @RequestParam(defaultValue = "10") int limit) {
        List<Resume> resumes = resumeService.getTopScoredResumes(jobId, limit);
        return ResponseEntity.ok(resumes);
    }

    @GetMapping("/above-threshold/{jobId}")
    public ResponseEntity<List<Resume>> getResumesAboveThreshold(
            @PathVariable Long jobId, 
            @RequestParam(defaultValue = "70.0") double threshold) {
        List<Resume> resumes = resumeService.getResumesAboveThreshold(jobId, threshold);
        return ResponseEntity.ok(resumes);
    }
}