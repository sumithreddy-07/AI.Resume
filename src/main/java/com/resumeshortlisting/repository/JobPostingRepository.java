package com.resumeshortlisting.repository;

import com.resumeshortlisting.entity.JobPosting;
import com.resumeshortlisting.entity.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface JobPostingRepository extends JpaRepository<JobPosting, Long> {
    
    List<JobPosting> findByStatus(JobStatus status);
    
    List<JobPosting> findByCompany(String company);
    
    List<JobPosting> findByTitleContainingIgnoreCase(String title);
    
    @Query("SELECT j FROM JobPosting j WHERE j.title LIKE %:keyword% OR j.description LIKE %:keyword% OR j.company LIKE %:keyword%")
    List<JobPosting> findByKeyword(@Param("keyword") String keyword);
    
    List<JobPosting> findByDeadlineBefore(LocalDateTime deadline);
    
    @Query("SELECT j FROM JobPosting j WHERE j.status = 'ACTIVE' AND (j.deadline IS NULL OR j.deadline > :now)")
    List<JobPosting> findActiveJobs(@Param("now") LocalDateTime now);
}