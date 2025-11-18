package com.resumeshortlisting.entity;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "resumes")
public class Resume {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String fileName;
    
    @Column(nullable = false)
    private String originalFileName;
    
    @Column(columnDefinition = "TEXT")
    private String extractedText;
    
    @Column(nullable = false)
    private String candidateName;
    
    @Column(nullable = false)
    private String candidateEmail;
    
    @Column
    private String candidatePhone;
    
    @Column
    private String candidateLocation;
    
    @Column
    private Integer yearsOfExperience;
    
    @ElementCollection
    @CollectionTable(name = "resume_skills", joinColumns = @JoinColumn(name = "resume_id"))
    @Column(name = "skill")
    private List<String> skills;
    
    @ElementCollection
    @CollectionTable(name = "resume_education", joinColumns = @JoinColumn(name = "resume_id"))
    @Column(name = "education")
    private List<String> education;
    
    @ElementCollection
    @CollectionTable(name = "resume_experience", joinColumns = @JoinColumn(name = "resume_id"))
    @Column(name = "experience")
    private List<String> experience;
    
    @Column
    private Double score;
    
    @Enumerated(EnumType.STRING)
    private ResumeStatus status;
    
    @Column
    private LocalDateTime uploadedAt;
    
    @Column
    private LocalDateTime processedAt;
    
    @ManyToOne
    @JoinColumn(name = "job_posting_id")
    private JobPosting jobPosting;
    
    // Constructors
    public Resume() {}
    
    public Resume(String fileName, String originalFileName, String candidateName, String candidateEmail) {
        this.fileName = fileName;
        this.originalFileName = originalFileName;
        this.candidateName = candidateName;
        this.candidateEmail = candidateEmail;
        this.uploadedAt = LocalDateTime.now();
        this.status = ResumeStatus.PENDING;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getFileName() {
        return fileName;
    }
    
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    
    public String getOriginalFileName() {
        return originalFileName;
    }
    
    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }
    
    public String getExtractedText() {
        return extractedText;
    }
    
    public void setExtractedText(String extractedText) {
        this.extractedText = extractedText;
    }
    
    public String getCandidateName() {
        return candidateName;
    }
    
    public void setCandidateName(String candidateName) {
        this.candidateName = candidateName;
    }
    
    public String getCandidateEmail() {
        return candidateEmail;
    }
    
    public void setCandidateEmail(String candidateEmail) {
        this.candidateEmail = candidateEmail;
    }
    
    public String getCandidatePhone() {
        return candidatePhone;
    }
    
    public void setCandidatePhone(String candidatePhone) {
        this.candidatePhone = candidatePhone;
    }
    
    public String getCandidateLocation() {
        return candidateLocation;
    }
    
    public void setCandidateLocation(String candidateLocation) {
        this.candidateLocation = candidateLocation;
    }
    
    public Integer getYearsOfExperience() {
        return yearsOfExperience;
    }
    
    public void setYearsOfExperience(Integer yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }
    
    public List<String> getSkills() {
        return skills;
    }
    
    public void setSkills(List<String> skills) {
        this.skills = skills;
    }
    
    public List<String> getEducation() {
        return education;
    }
    
    public void setEducation(List<String> education) {
        this.education = education;
    }
    
    public List<String> getExperience() {
        return experience;
    }
    
    public void setExperience(List<String> experience) {
        this.experience = experience;
    }
    
    public Double getScore() {
        return score;
    }
    
    public void setScore(Double score) {
        this.score = score;
    }
    
    public ResumeStatus getStatus() {
        return status;
    }
    
    public void setStatus(ResumeStatus status) {
        this.status = status;
    }
    
    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }
    
    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
    
    public LocalDateTime getProcessedAt() {
        return processedAt;
    }
    
    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }
    
    public JobPosting getJobPosting() {
        return jobPosting;
    }
    
    public void setJobPosting(JobPosting jobPosting) {
        this.jobPosting = jobPosting;
    }
}