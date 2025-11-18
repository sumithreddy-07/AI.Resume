package com.resumeshortlisting.service;

import com.resumeshortlisting.entity.Resume;
import com.resumeshortlisting.entity.JobPosting;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ResumeScoringService {

    @Value("${resume.scoring.skills.weight:0.4}")
    private double skillsWeight;

    @Value("${resume.scoring.experience.weight:0.3}")
    private double experienceWeight;

    @Value("${resume.scoring.education.weight:0.2}")
    private double educationWeight;

    @Value("${resume.scoring.keywords.weight:0.1}")
    private double keywordsWeight;

    @Value("${resume.scoring.threshold:70.0}")
    private double threshold;

    public double scoreResume(Resume resume, JobPosting job) {
        double skillsScore = calculateSkillsScore(resume, job);
        double experienceScore = calculateExperienceScore(resume, job);
        double educationScore = calculateEducationScore(resume, job);
        double keywordsScore = calculateKeywordsScore(resume, job);

        // Calculate weighted average
        double totalScore = (skillsScore * skillsWeight) +
                           (experienceScore * experienceWeight) +
                           (educationScore * educationWeight) +
                           (keywordsScore * keywordsWeight);

        return Math.min(100.0, Math.max(0.0, totalScore));
    }

    private double calculateSkillsScore(Resume resume, JobPosting job) {
        if (resume.getSkills() == null || resume.getSkills().isEmpty()) {
            return 0.0;
        }

        Set<String> resumeSkills = resume.getSkills().stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        Set<String> requiredSkills = job.getRequiredSkills().stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        Set<String> preferredSkills = job.getPreferredSkills().stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        // Calculate required skills match
        long requiredMatches = resumeSkills.stream()
                .filter(requiredSkills::contains)
                .count();

        double requiredScore = requiredSkills.isEmpty() ? 100.0 : 
                (double) requiredMatches / requiredSkills.size() * 100.0;

        // Calculate preferred skills bonus
        long preferredMatches = resumeSkills.stream()
                .filter(preferredSkills::contains)
                .count();

        double preferredBonus = preferredSkills.isEmpty() ? 0.0 :
                (double) preferredMatches / preferredSkills.size() * 20.0;

        return Math.min(100.0, requiredScore + preferredBonus);
    }

    private double calculateExperienceScore(Resume resume, JobPosting job) {
        if (resume.getYearsOfExperience() == null) {
            return 0.0;
        }

        int candidateExperience = resume.getYearsOfExperience();
        Integer minExperience = job.getMinExperience();
        Integer maxExperience = job.getMaxExperience();

        if (minExperience == null && maxExperience == null) {
            // No experience requirements specified
            return 100.0;
        }

        if (minExperience != null && maxExperience != null) {
            // Range specified
            if (candidateExperience >= minExperience && candidateExperience <= maxExperience) {
                return 100.0;
            } else if (candidateExperience < minExperience) {
                return Math.max(0.0, (double) candidateExperience / minExperience * 100.0);
            } else {
                // Overqualified - still give good score but not perfect
                return Math.max(70.0, 100.0 - (candidateExperience - maxExperience) * 5.0);
            }
        } else if (minExperience != null) {
            // Only minimum specified
            if (candidateExperience >= minExperience) {
                return 100.0;
            } else {
                return Math.max(0.0, (double) candidateExperience / minExperience * 100.0);
            }
        } else {
            // Only maximum specified
            if (candidateExperience <= maxExperience) {
                return 100.0;
            } else {
                return Math.max(70.0, 100.0 - (candidateExperience - maxExperience) * 5.0);
            }
        }
    }

    private double calculateEducationScore(Resume resume, JobPosting job) {
        if (resume.getEducation() == null || resume.getEducation().isEmpty()) {
            return 0.0;
        }

        String requiredEducation = job.getEducationLevel();
        if (requiredEducation == null || requiredEducation.isEmpty()) {
            return 100.0; // No education requirement specified
        }

        // Simple education level scoring
        int requiredLevel = getEducationLevel(requiredEducation);
        int candidateLevel = getHighestEducationLevel(resume.getEducation());

        if (candidateLevel >= requiredLevel) {
            return 100.0;
        } else {
            return Math.max(0.0, (double) candidateLevel / requiredLevel * 100.0);
        }
    }

    private double calculateKeywordsScore(Resume resume, JobPosting job) {
        if (job.getKeywords() == null || job.getKeywords().isEmpty()) {
            return 100.0;
        }

        String resumeText = resume.getExtractedText();
        if (resumeText == null || resumeText.isEmpty()) {
            return 0.0;
        }

        String lowerResumeText = resumeText.toLowerCase();
        long keywordMatches = job.getKeywords().stream()
                .map(String::toLowerCase)
                .filter(lowerResumeText::contains)
                .count();

        return (double) keywordMatches / job.getKeywords().size() * 100.0;
    }

    private int getEducationLevel(String education) {
        String lowerEducation = education.toLowerCase();
        if (lowerEducation.contains("phd") || lowerEducation.contains("doctorate")) {
            return 5;
        } else if (lowerEducation.contains("master")) {
            return 4;
        } else if (lowerEducation.contains("bachelor")) {
            return 3;
        } else if (lowerEducation.contains("associate")) {
            return 2;
        } else if (lowerEducation.contains("high school") || lowerEducation.contains("diploma")) {
            return 1;
        } else {
            return 0;
        }
    }

    private int getHighestEducationLevel(List<String> educationList) {
        return educationList.stream()
                .mapToInt(this::getEducationLevel)
                .max()
                .orElse(0);
    }

    public boolean meetsThreshold(double score) {
        return score >= threshold;
    }

    public String getScoreBreakdown(Resume resume, JobPosting job) {
        double skillsScore = calculateSkillsScore(resume, job);
        double experienceScore = calculateExperienceScore(resume, job);
        double educationScore = calculateEducationScore(resume, job);
        double keywordsScore = calculateKeywordsScore(resume, job);

        return String.format(
            "Skills: %.1f%%, Experience: %.1f%%, Education: %.1f%%, Keywords: %.1f%%",
            skillsScore, experienceScore, educationScore, keywordsScore
        );
    }
}