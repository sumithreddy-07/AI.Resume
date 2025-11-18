package com.resumeshortlisting.service;

import com.resumeshortlisting.entity.Resume;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ResumeParserService {

    public String parseResume(MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        if (fileName == null) {
            throw new IOException("Invalid file name");
        }

        String fileExtension = fileName.substring(fileName.lastIndexOf(".")).toLowerCase();
        
        switch (fileExtension) {
            case ".docx":
                return parseDocx(file.getInputStream());
            case ".doc":
                return parseDoc(file.getInputStream());
            case ".pdf":
                return parsePdf(file.getInputStream());
            case ".txt":
                return parseTxt(file.getInputStream());
            default:
                throw new IOException("Unsupported file format: " + fileExtension);
        }
    }

    private String parseDocx(InputStream inputStream) throws IOException {
        try (XWPFDocument document = new XWPFDocument(inputStream)) {
            StringBuilder text = new StringBuilder();
            
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                text.append(paragraph.getText()).append("\n");
            }
            
            return text.toString();
        }
    }

    private String parseDoc(InputStream inputStream) throws IOException {
        try (HWPFDocument document = new HWPFDocument(inputStream)) {
            WordExtractor extractor = new WordExtractor(document);
            return extractor.getText();
        }
    }

    private String parsePdf(InputStream inputStream) throws IOException {
        // For PDF parsing, you would typically use Apache PDFBox or iText
        // This is a simplified implementation
        throw new IOException("PDF parsing not implemented in this version");
    }

    private String parseTxt(InputStream inputStream) throws IOException {
        return new String(inputStream.readAllBytes());
    }

    public void extractResumeInfo(Resume resume, String text) {
        // Extract skills
        List<String> skills = extractSkills(text);
        resume.setSkills(skills);

        // Extract education
        List<String> education = extractEducation(text);
        resume.setEducation(education);

        // Extract experience
        List<String> experience = extractExperience(text);
        resume.setExperience(experience);

        // Extract years of experience
        Integer yearsOfExperience = extractYearsOfExperience(text);
        resume.setYearsOfExperience(yearsOfExperience);

        // Extract contact information
        extractContactInfo(resume, text);
    }

    private List<String> extractSkills(String text) {
        List<String> skills = new ArrayList<>();
        
        // Common programming languages and technologies
        String[] commonSkills = {
            "Java", "Python", "JavaScript", "TypeScript", "React", "Angular", "Vue.js",
            "Node.js", "Spring Boot", "Spring Framework", "Hibernate", "MySQL", "PostgreSQL",
            "MongoDB", "Redis", "Docker", "Kubernetes", "AWS", "Azure", "GCP",
            "Git", "Jenkins", "Maven", "Gradle", "REST API", "GraphQL", "Microservices",
            "HTML", "CSS", "Bootstrap", "Tailwind CSS", "SASS", "LESS",
            "JUnit", "Mockito", "Selenium", "Cucumber", "Agile", "Scrum", "Kanban"
        };

        String lowerText = text.toLowerCase();
        for (String skill : commonSkills) {
            if (lowerText.contains(skill.toLowerCase())) {
                skills.add(skill);
            }
        }

        return skills;
    }

    private List<String> extractEducation(String text) {
        List<String> education = new ArrayList<>();
        
        // Education patterns
        Pattern educationPattern = Pattern.compile(
            "(?i)(bachelor|master|phd|b\\.?s\\.?|m\\.?s\\.?|m\\.?a\\.?|b\\.?a\\.?|b\\.?e\\.?|m\\.?e\\.?)\\s*" +
            "(of|in|degree|science|arts|engineering|technology|computer|information|business|management)" +
            ".*?(\\d{4}|\\d{2})", 
            Pattern.DOTALL
        );
        
        Matcher matcher = educationPattern.matcher(text);
        while (matcher.find()) {
            education.add(matcher.group().trim());
        }

        return education;
    }

    private List<String> extractExperience(String text) {
        List<String> experience = new ArrayList<>();
        
        // Experience patterns
        Pattern experiencePattern = Pattern.compile(
            "(?i)(\\d+)\\s*(years?|yrs?)\\s*(of)?\\s*(experience|exp)" +
            "|(senior|junior|lead|principal|staff)\\s+(developer|engineer|architect|manager)" +
            "|(software|web|mobile|full\\s*stack|front\\s*end|back\\s*end)\\s+(developer|engineer)",
            Pattern.DOTALL
        );
        
        Matcher matcher = experiencePattern.matcher(text);
        while (matcher.find()) {
            experience.add(matcher.group().trim());
        }

        return experience;
    }

    private Integer extractYearsOfExperience(String text) {
        // Look for patterns like "5 years of experience" or "5+ years"
        Pattern yearsPattern = Pattern.compile(
            "(?i)(\\d+)\\s*(?:\\+)?\\s*years?\\s*(?:of)?\\s*(?:experience|exp)?"
        );
        
        Matcher matcher = yearsPattern.matcher(text);
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        
        return null;
    }

    private void extractContactInfo(Resume resume, String text) {
        // Extract phone number
        Pattern phonePattern = Pattern.compile(
            "(?i)(\\+?1?[-.\\s]?\\(?[0-9]{3}\\)?[-.\\s]?[0-9]{3}[-.\\s]?[0-9]{4})"
        );
        Matcher phoneMatcher = phonePattern.matcher(text);
        if (phoneMatcher.find()) {
            resume.setCandidatePhone(phoneMatcher.group(1));
        }

        // Extract location (simplified)
        Pattern locationPattern = Pattern.compile(
            "(?i)([A-Z][a-z]+(?:\\s+[A-Z][a-z]+)*,\\s*[A-Z]{2})"
        );
        Matcher locationMatcher = locationPattern.matcher(text);
        if (locationMatcher.find()) {
            resume.setCandidateLocation(locationMatcher.group(1));
        }
    }
}