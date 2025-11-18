package com.resumeshortlisting.entity;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "job_postings")
public class JobPosting {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column
    private String company;
    
    @Column
    private String location;
    
    @Column
    private String department;
    
    @ElementCollection
    @CollectionTable(name = "job_required_skills", joinColumns = @JoinColumn(name = "job_posting_id"))
    @Column(name = "skill")
    private List<String> requiredSkills;
    
    @ElementCollection
    @CollectionTable(name = "job_preferred_skills", joinColumns = @JoinColumn(name = "job_posting_id"))
    @Column(name = "skill")
    private List<String> preferredSkills;
    
    @ElementCollection
    @CollectionTable(name = "job_keywords", joinColumns = @JoinColumn(name = "job_posting_id"))
    @Column(name = "keyword")
    private List<String> keywords;
    
    @Column
    private Integer minExperience;
    
    @Column
    private Integer maxExperience;
    
    @Column
    private String educationLevel;
    
    @Column
    private LocalDateTime postedAt;
    
    @Column
    private LocalDateTime deadline;
    
    @Enumerated(EnumType.STRING)
    private JobStatus status;
    
    @OneToMany(mappedBy = "jobPosting", cascade = CascadeType.ALL)
    private List<Resume> resumes;
    
    // Constructors
    public JobPosting() {}
    
    public JobPosting(String title, String description, String company) {
        this.title = title;
        this.description = description;
        this.company = company;
        this.postedAt = LocalDateTime.now();
        this.status = JobStatus.ACTIVE;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getCompany() {
        return company;
    }
    
    public void setCompany(String company) {
        this.company = company;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public String getDepartment() {
        return department;
    }
    
    public void setDepartment(String department) {
        this.department = department;
    }
    
    public List<String> getRequiredSkills() {
        return requiredSkills;
    }
    
    public void setRequiredSkills(List<String> requiredSkills) {
        this.requiredSkills = requiredSkills;
    }
    
    public List<String> getPreferredSkills() {
        return preferredSkills;
    }
    
    public void setPreferredSkills(List<String> preferredSkills) {
        this.preferredSkills = preferredSkills;
    }
    
    public List<String> getKeywords() {
        return keywords;
    }
    
    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }
    
    public Integer getMinExperience() {
        return minExperience;
    }
    
    public void setMinExperience(Integer minExperience) {
        this.minExperience = minExperience;
    }
    
    public Integer getMaxExperience() {
        return maxExperience;
    }
    
    public void setMaxExperience(Integer maxExperience) {
        this.maxExperience = maxExperience;
    }
    
    public String getEducationLevel() {
        return educationLevel;
    }
    
    public void setEducationLevel(String educationLevel) {
        this.educationLevel = educationLevel;
    }
    
    public LocalDateTime getPostedAt() {
        return postedAt;
    }
    
    public void setPostedAt(LocalDateTime postedAt) {
        this.postedAt = postedAt;
    }
    
    public LocalDateTime getDeadline() {
        return deadline;
    }
    
    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }
    
    public JobStatus getStatus() {
        return status;
    }
    
    public void setStatus(JobStatus status) {
        this.status = status;
    }
    
    public List<Resume> getResumes() {
        return resumes;
    }
    
    public void setResumes(List<Resume> resumes) {
        this.resumes = resumes;
    }
}