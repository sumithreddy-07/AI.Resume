package com.resumeshortlisting.service;

import com.resumeshortlisting.entity.JobPosting;
import com.resumeshortlisting.entity.JobStatus;
import com.resumeshortlisting.repository.JobPostingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class JobPostingService {

    @Autowired
    private JobPostingRepository jobPostingRepository;

    public List<JobPosting> getAllJobPostings() {
        return jobPostingRepository.findAll();
    }

    public Optional<JobPosting> getJobPostingById(Long id) {
        return jobPostingRepository.findById(id);
    }

    public List<JobPosting> getJobPostingsByStatus(JobStatus status) {
        return jobPostingRepository.findByStatus(status);
    }

    public List<JobPosting> getActiveJobPostings() {
        return jobPostingRepository.findActiveJobs(LocalDateTime.now());
    }

    public List<JobPosting> searchJobPostings(String keyword) {
        return jobPostingRepository.findByKeyword(keyword);
    }

    public List<JobPosting> getJobPostingsByCompany(String company) {
        return jobPostingRepository.findByCompany(company);
    }

    public JobPosting createJobPosting(JobPosting jobPosting) {
        jobPosting.setPostedAt(LocalDateTime.now());
        jobPosting.setStatus(JobStatus.ACTIVE);
        return jobPostingRepository.save(jobPosting);
    }

    public JobPosting updateJobPosting(Long id, JobPosting jobPostingDetails) {
        Optional<JobPosting> jobOpt = jobPostingRepository.findById(id);
        if (jobOpt.isPresent()) {
            JobPosting jobPosting = jobOpt.get();
            
            // Update fields
            jobPosting.setTitle(jobPostingDetails.getTitle());
            jobPosting.setDescription(jobPostingDetails.getDescription());
            jobPosting.setCompany(jobPostingDetails.getCompany());
            jobPosting.setLocation(jobPostingDetails.getLocation());
            jobPosting.setDepartment(jobPostingDetails.getDepartment());
            jobPosting.setRequiredSkills(jobPostingDetails.getRequiredSkills());
            jobPosting.setPreferredSkills(jobPostingDetails.getPreferredSkills());
            jobPosting.setKeywords(jobPostingDetails.getKeywords());
            jobPosting.setMinExperience(jobPostingDetails.getMinExperience());
            jobPosting.setMaxExperience(jobPostingDetails.getMaxExperience());
            jobPosting.setEducationLevel(jobPostingDetails.getEducationLevel());
            jobPosting.setDeadline(jobPostingDetails.getDeadline());
            
            return jobPostingRepository.save(jobPosting);
        }
        throw new RuntimeException("Job posting not found with id: " + id);
    }

    public void deleteJobPosting(Long id) {
        jobPostingRepository.deleteById(id);
    }

    public JobPosting updateJobStatus(Long id, JobStatus status) {
        Optional<JobPosting> jobOpt = jobPostingRepository.findById(id);
        if (jobOpt.isPresent()) {
            JobPosting jobPosting = jobOpt.get();
            jobPosting.setStatus(status);
            return jobPostingRepository.save(jobPosting);
        }
        throw new RuntimeException("Job posting not found with id: " + id);
    }

    public List<JobPosting> getExpiredJobPostings() {
        return jobPostingRepository.findByDeadlineBefore(LocalDateTime.now());
    }

    public void closeExpiredJobPostings() {
        List<JobPosting> expiredJobs = getExpiredJobPostings();
        for (JobPosting job : expiredJobs) {
            job.setStatus(JobStatus.EXPIRED);
            jobPostingRepository.save(job);
        }
    }
}