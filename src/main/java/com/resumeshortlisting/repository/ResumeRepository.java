package com.resumeshortlisting.repository;

import com.resumeshortlisting.entity.Resume;
import com.resumeshortlisting.entity.ResumeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResumeRepository extends JpaRepository<Resume, Long> {
    
    List<Resume> findByJobPostingId(Long jobPostingId);
    
    List<Resume> findByStatus(ResumeStatus status);
    
    List<Resume> findByJobPostingIdAndStatus(Long jobPostingId, ResumeStatus status);
    
    @Query("SELECT r FROM Resume r WHERE r.jobPosting.id = :jobPostingId ORDER BY r.score DESC")
    List<Resume> findByJobPostingIdOrderByScoreDesc(@Param("jobPostingId") Long jobPostingId);
    
    @Query("SELECT r FROM Resume r WHERE r.jobPosting.id = :jobPostingId AND r.score >= :minScore ORDER BY r.score DESC")
    List<Resume> findByJobPostingIdAndScoreGreaterThanEqualOrderByScoreDesc(
            @Param("jobPostingId") Long jobPostingId, 
            @Param("minScore") Double minScore);
    
    List<Resume> findByCandidateEmail(String candidateEmail);
    
    @Query("SELECT r FROM Resume r WHERE r.candidateName LIKE %:name% OR r.candidateEmail LIKE %:email%")
    List<Resume> findByCandidateNameOrEmailContaining(@Param("name") String name, @Param("email") String email);
}