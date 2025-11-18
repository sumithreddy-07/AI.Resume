export interface JobPosting {
  id: number;
  title: string;
  description: string;
  company: string;
  location?: string;
  department?: string;
  requiredSkills: string[];
  preferredSkills: string[];
  keywords: string[];
  minExperience?: number;
  maxExperience?: number;
  educationLevel?: string;
  postedAt: string;
  deadline?: string;
  status: JobStatus;
  resumes?: Resume[];
}

export interface Resume {
  id: number;
  fileName: string;
  originalFileName: string;
  extractedText?: string;
  candidateName: string;
  candidateEmail: string;
  candidatePhone?: string;
  candidateLocation?: string;
  yearsOfExperience?: number;
  skills: string[];
  education: string[];
  experience: string[];
  score?: number;
  status: ResumeStatus;
  uploadedAt: string;
  processedAt?: string;
  jobPosting?: JobPosting;
}

export interface ResumeUploadRequest {
  file: File;
  candidateName: string;
  candidateEmail: string;
  jobPostingId?: number;
}

export interface JobPostingRequest {
  title: string;
  description: string;
  company: string;
  location?: string;
  department?: string;
  requiredSkills: string[];
  preferredSkills: string[];
  keywords: string[];
  minExperience?: number;
  maxExperience?: number;
  educationLevel?: string;
  deadline?: string;
}

export interface ResumeScore {
  resumeId: number;
  score: number;
  breakdown: {
    skills: number;
    experience: number;
    education: number;
    keywords: number;
  };
  feedback: string[];
}

export interface DashboardStats {
  totalJobs: number;
  totalResumes: number;
  pendingResumes: number;
  shortlistedResumes: number;
  recentJobs: JobPosting[];
  recentResumes: Resume[];
}

export enum JobStatus {
  ACTIVE = 'ACTIVE',
  CLOSED = 'CLOSED',
  DRAFT = 'DRAFT',
  EXPIRED = 'EXPIRED'
}

export enum ResumeStatus {
  PENDING = 'PENDING',
  PROCESSING = 'PROCESSING',
  SCORED = 'SCORED',
  ACCEPTED = 'ACCEPTED',
  REJECTED = 'REJECTED',
  SHORTLISTED = 'SHORTLISTED'
}

export interface ApiResponse<T> {
  success: boolean;
  data?: T;
  message?: string;
  error?: string;
}