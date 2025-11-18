import axios from 'axios';
import { 
  JobPosting, 
  Resume, 
  JobPostingRequest, 
  ResumeUploadRequest, 
  DashboardStats,
  ResumeScore,
  ApiResponse 
} from '../types';

const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Job Postings API
export const jobPostingApi = {
  getAll: async (): Promise<JobPosting[]> => {
    const response = await api.get<ApiResponse<JobPosting[]>>('/jobs');
    return response.data.data || [];
  },

  getById: async (id: number): Promise<JobPosting> => {
    const response = await api.get<ApiResponse<JobPosting>>(`/jobs/${id}`);
    return response.data.data!;
  },

  create: async (jobData: JobPostingRequest): Promise<JobPosting> => {
    const response = await api.post<ApiResponse<JobPosting>>('/jobs', jobData);
    return response.data.data!;
  },

  update: async (id: number, jobData: Partial<JobPostingRequest>): Promise<JobPosting> => {
    const response = await api.put<ApiResponse<JobPosting>>(`/jobs/${id}`, jobData);
    return response.data.data!;
  },

  delete: async (id: number): Promise<void> => {
    await api.delete(`/jobs/${id}`);
  },

  search: async (keyword: string): Promise<JobPosting[]> => {
    const response = await api.get<ApiResponse<JobPosting[]>>(`/jobs/search?keyword=${encodeURIComponent(keyword)}`);
    return response.data.data || [];
  }
};

// Resumes API
export const resumeApi = {
  getAll: async (): Promise<Resume[]> => {
    const response = await api.get<ApiResponse<Resume[]>>('/resumes');
    return response.data.data || [];
  },

  getById: async (id: number): Promise<Resume> => {
    const response = await api.get<ApiResponse<Resume>>(`/resumes/${id}`);
    return response.data.data!;
  },

  getByJobId: async (jobId: number): Promise<Resume[]> => {
    const response = await api.get<ApiResponse<Resume[]>>(`/jobs/${jobId}/resumes`);
    return response.data.data || [];
  },

  upload: async (resumeData: ResumeUploadRequest): Promise<Resume> => {
    const formData = new FormData();
    formData.append('file', resumeData.file);
    formData.append('candidateName', resumeData.candidateName);
    formData.append('candidateEmail', resumeData.candidateEmail);
    if (resumeData.jobPostingId) {
      formData.append('jobPostingId', resumeData.jobPostingId.toString());
    }

    const response = await api.post<ApiResponse<Resume>>('/resumes/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return response.data.data!;
  },

  score: async (resumeId: number, jobId: number): Promise<ResumeScore> => {
    const response = await api.post<ApiResponse<ResumeScore>>(`/resumes/${resumeId}/score`, { jobId });
    return response.data.data!;
  },

  updateStatus: async (resumeId: number, status: string): Promise<Resume> => {
    const response = await api.put<ApiResponse<Resume>>(`/resumes/${resumeId}/status`, { status });
    return response.data.data!;
  },

  delete: async (id: number): Promise<void> => {
    await api.delete(`/resumes/${id}`);
  },

  search: async (query: string): Promise<Resume[]> => {
    const response = await api.get<ApiResponse<Resume[]>>(`/resumes/search?q=${encodeURIComponent(query)}`);
    return response.data.data || [];
  }
};

// Dashboard API
export const dashboardApi = {
  getStats: async (): Promise<DashboardStats> => {
    const response = await api.get<ApiResponse<DashboardStats>>('/dashboard/stats');
    return response.data.data!;
  }
};

// Email API
export const emailApi = {
  sendAcceptance: async (resumeId: number): Promise<void> => {
    await api.post(`/emails/acceptance/${resumeId}`);
  },

  sendRejection: async (resumeId: number): Promise<void> => {
    await api.post(`/emails/rejection/${resumeId}`);
  },

  sendShortlist: async (resumeId: number): Promise<void> => {
    await api.post(`/emails/shortlist/${resumeId}`);
  }
};

export default api;