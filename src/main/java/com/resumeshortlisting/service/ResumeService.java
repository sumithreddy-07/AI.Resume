package com.resumeshortlisting.service;

import com.resumeshortlisting.entity.Resume;
import com.resumeshortlisting.entity.JobPosting;
import com.resumeshortlisting.entity.ResumeStatus;
import com.resumeshortlisting.repository.ResumeRepository;
import com.resumeshortlisting.repository.JobPostingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.scheduling.annotation.Async;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Service
public class ResumeService {

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private JobPostingRepository jobPostingRepository;

    @Autowired
    private ResumeParserService resumeParserService;

    @Autowired
    private ResumeScoringService resumeScoringService;

    public List<Resume> getAllResumes() {
        return resumeRepository.findAll();
    }

    public Optional<Resume> getResumeById(Long id) {
        return resumeRepository.findById(id);
    }

    public List<Resume> getResumesByJobId(Long jobId) {
        return resumeRepository.findByJobPostingId(jobId);
    }

    public List<Resume> getResumesByStatus(ResumeStatus status) {
        return resumeRepository.findByStatus(status);
    }

    @Async
    public CompletableFuture<Resume> processResumeUpload(MultipartFile file, String candidateName, 
                                                        String candidateEmail, Long jobPostingId) {
        try {
            // Create resume entity
            Resume resume = new Resume();
            resume.setFileName(generateFileName(file.getOriginalFilename()));
            resume.setOriginalFileName(file.getOriginalFilename());
            resume.setCandidateName(candidateName);
            resume.setCandidateEmail(candidateEmail);
            resume.setStatus(ResumeStatus.PROCESSING);
            resume.setUploadedAt(LocalDateTime.now());

            // Set job posting if provided
            if (jobPostingId != null) {
                Optional<JobPosting> jobPosting = jobPostingRepository.findById(jobPostingId);
                jobPosting.ifPresent(resume::setJobPosting);
            }

            // Save initial resume
            resume = resumeRepository.save(resume);

            // Parse resume content
            String extractedText = resumeParserService.parseResume(file);
            resume.setExtractedText(extractedText);

            // Extract information from resume
            resumeParserService.extractResumeInfo(resume, extractedText);

            // Update status to scored
            resume.setStatus(ResumeStatus.SCORED);
            resume.setProcessedAt(LocalDateTime.now());

            // Score resume if job posting is available
            if (resume.getJobPosting() != null) {
                double score = resumeScoringService.scoreResume(resume, resume.getJobPosting());
                resume.setScore(score);
            }

            // Save final resume
            resume = resumeRepository.save(resume);

            return CompletableFuture.completedFuture(resume);
        } catch (Exception e) {
            // Update status to error if processing fails
            Resume errorResume = new Resume();
            errorResume.setStatus(ResumeStatus.PENDING);
            errorResume.setCandidateName(candidateName);
            errorResume.setCandidateEmail(candidateEmail);
            return CompletableFuture.completedFuture(errorResume);
        }
    }

    public Resume updateResumeStatus(Long resumeId, ResumeStatus status) {
        Optional<Resume> resumeOpt = resumeRepository.findById(resumeId);
        if (resumeOpt.isPresent()) {
            Resume resume = resumeOpt.get();
            resume.setStatus(status);
            return resumeRepository.save(resume);
        }
        throw new RuntimeException("Resume not found with id: " + resumeId);
    }

    public double scoreResume(Long resumeId, Long jobId) {
        Optional<Resume> resumeOpt = resumeRepository.findById(resumeId);
        Optional<JobPosting> jobOpt = jobPostingRepository.findById(jobId);

        if (resumeOpt.isPresent() && jobOpt.isPresent()) {
            Resume resume = resumeOpt.get();
            JobPosting job = jobOpt.get();

            double score = resumeScoringService.scoreResume(resume, job);
            resume.setScore(score);
            resume.setStatus(ResumeStatus.SCORED);
            resume.setProcessedAt(LocalDateTime.now());
            resumeRepository.save(resume);

            return score;
        }
        throw new RuntimeException("Resume or Job not found");
    }

    public List<Resume> searchResumes(String query) {
        return resumeRepository.findByCandidateNameOrEmailContaining(query, query);
    }

    public void deleteResume(Long id) {
        resumeRepository.deleteById(id);
    }

    public List<Resume> getTopScoredResumes(Long jobId, int limit) {
        return resumeRepository.findByJobPostingIdOrderByScoreDesc(jobId)
                .stream()
                .limit(limit)
                .toList();
    }

    public List<Resume> getResumesAboveThreshold(Long jobId, double threshold) {
        return resumeRepository.findByJobPostingIdAndScoreGreaterThanEqualOrderByScoreDesc(jobId, threshold);
    }

    private String generateFileName(String originalFilename) {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        return "resume_" + timestamp + extension;
    }
}