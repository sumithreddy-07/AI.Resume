import React, { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { 
  ArrowLeft, 
  Edit, 
  Trash2, 
  Briefcase, 
  MapPin, 
  Calendar,
  Mail,
  Star,
  CheckCircle,
  XCircle,
  Clock,
  TrendingUp
} from 'lucide-react';
import { JobPosting, Resume, ResumeStatus } from '../types';
import { jobPostingApi, resumeApi } from '../services/api';
import toast from 'react-hot-toast';

const JobDetails: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const [job, setJob] = useState<JobPosting | null>(null);
  const [resumes, setResumes] = useState<Resume[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (id) {
      loadJobDetails(parseInt(id));
    }
  }, [id]);

  const loadJobDetails = async (jobId: number) => {
    try {
      const [jobData, resumesData] = await Promise.all([
        jobPostingApi.getById(jobId),
        resumeApi.getByJobId(jobId)
      ]);
      setJob(jobData);
      setResumes(resumesData);
    } catch (error) {
      toast.error('Failed to load job details');
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async () => {
    if (!job) return;
    
    if (window.confirm('Are you sure you want to delete this job posting?')) {
      try {
        await jobPostingApi.delete(job.id);
        toast.success('Job posting deleted successfully');
        // Redirect to jobs list
        window.location.href = '/jobs';
      } catch (error) {
        toast.error('Failed to delete job posting');
      }
    }
  };

  const getStatusIcon = (status: ResumeStatus) => {
    switch (status) {
      case ResumeStatus.ACCEPTED:
        return <CheckCircle className="w-4 h-4 text-success-600" />;
      case ResumeStatus.REJECTED:
        return <XCircle className="w-4 h-4 text-error-600" />;
      case ResumeStatus.SHORTLISTED:
        return <Star className="w-4 h-4 text-warning-600" />;
      case ResumeStatus.PENDING:
        return <Clock className="w-4 h-4 text-gray-600" />;
      default:
        return <Briefcase className="w-4 h-4 text-gray-600" />;
    }
  };

  const getStatusColor = (status: ResumeStatus) => {
    switch (status) {
      case ResumeStatus.ACCEPTED:
        return 'bg-success-100 text-success-800';
      case ResumeStatus.REJECTED:
        return 'bg-error-100 text-error-800';
      case ResumeStatus.SHORTLISTED:
        return 'bg-warning-100 text-warning-800';
      case ResumeStatus.PENDING:
        return 'bg-gray-100 text-gray-800';
      case ResumeStatus.PROCESSING:
        return 'bg-primary-100 text-primary-800';
      case ResumeStatus.SCORED:
        return 'bg-success-50 text-success-700';
      default:
        return 'bg-gray-100 text-gray-800';
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="w-8 h-8 border-4 border-primary-600 border-t-transparent rounded-full animate-spin"></div>
      </div>
    );
  }

  if (!job) {
    return (
      <div className="text-center py-12">
        <h2 className="text-2xl font-bold text-gray-900 mb-4">Job not found</h2>
        <Link to="/jobs" className="btn-primary">
          Back to Jobs
        </Link>
      </div>
    );
  }

  return (
    <div className="space-y-8">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div className="flex items-center space-x-4">
          <Link to="/jobs" className="btn-secondary">
            <ArrowLeft className="w-4 h-4" />
          </Link>
          <div>
            <h1 className="text-3xl font-bold text-gray-900">{job.title}</h1>
            <p className="text-gray-600">{job.company}</p>
          </div>
        </div>
        <div className="flex items-center space-x-3">
          <Link
            to={`/jobs/${job.id}/edit`}
            className="btn-secondary flex items-center space-x-2"
          >
            <Edit className="w-4 h-4" />
            <span>Edit</span>
          </Link>
          <button
            onClick={handleDelete}
            className="btn-error flex items-center space-x-2"
          >
            <Trash2 className="w-4 h-4" />
            <span>Delete</span>
          </button>
        </div>
      </div>

      {/* Job Information */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        <div className="lg:col-span-2 space-y-6">
          {/* Basic Info */}
          <div className="card">
            <h2 className="text-xl font-semibold text-gray-900 mb-4">Job Information</h2>
            <div className="space-y-4">
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div className="flex items-center space-x-2">
                  <MapPin className="w-5 h-5 text-gray-400" />
                  <span className="text-gray-600">{job.location || 'Not specified'}</span>
                </div>
                <div className="flex items-center space-x-2">
                  <Briefcase className="w-5 h-5 text-gray-400" />
                  <span className="text-gray-600">{job.department || 'Not specified'}</span>
                </div>
                <div className="flex items-center space-x-2">
                  <Calendar className="w-5 h-5 text-gray-400" />
                  <span className="text-gray-600">
                    Posted: {new Date(job.postedAt).toLocaleDateString()}
                  </span>
                </div>
                {job.deadline && (
                  <div className="flex items-center space-x-2">
                    <Calendar className="w-5 h-5 text-gray-400" />
                    <span className="text-gray-600">
                      Deadline: {new Date(job.deadline).toLocaleDateString()}
                    </span>
                  </div>
                )}
              </div>
              
              {job.minExperience || job.maxExperience ? (
                <div>
                  <h3 className="font-medium text-gray-900 mb-2">Experience Requirements</h3>
                  <p className="text-gray-600">
                    {job.minExperience && job.maxExperience 
                      ? `${job.minExperience}-${job.maxExperience} years`
                      : job.minExperience 
                        ? `Minimum ${job.minExperience} years`
                        : `Maximum ${job.maxExperience} years`
                    }
                  </p>
                </div>
              )}

              {job.educationLevel && (
                <div>
                  <h3 className="font-medium text-gray-900 mb-2">Education</h3>
                  <p className="text-gray-600">{job.educationLevel}</p>
                </div>
              )}
            </div>
          </div>

          {/* Description */}
          <div className="card">
            <h2 className="text-xl font-semibold text-gray-900 mb-4">Job Description</h2>
            <div className="prose max-w-none">
              <p className="text-gray-700 whitespace-pre-wrap">{job.description}</p>
            </div>
          </div>

          {/* Skills */}
          <div className="card">
            <h2 className="text-xl font-semibold text-gray-900 mb-4">Skills & Requirements</h2>
            
            {job.requiredSkills && job.requiredSkills.length > 0 && (
              <div className="mb-6">
                <h3 className="font-medium text-gray-900 mb-2">Required Skills</h3>
                <div className="flex flex-wrap gap-2">
                  {job.requiredSkills.map((skill, index) => (
                    <span
                      key={index}
                      className="px-3 py-1 bg-primary-100 text-primary-800 rounded-full text-sm"
                    >
                      {skill}
                    </span>
                  ))}
                </div>
              </div>
            )}

            {job.preferredSkills && job.preferredSkills.length > 0 && (
              <div className="mb-6">
                <h3 className="font-medium text-gray-900 mb-2">Preferred Skills</h3>
                <div className="flex flex-wrap gap-2">
                  {job.preferredSkills.map((skill, index) => (
                    <span
                      key={index}
                      className="px-3 py-1 bg-warning-100 text-warning-800 rounded-full text-sm"
                    >
                      {skill}
                    </span>
                  ))}
                </div>
              </div>
            )}

            {job.keywords && job.keywords.length > 0 && (
              <div>
                <h3 className="font-medium text-gray-900 mb-2">Keywords</h3>
                <div className="flex flex-wrap gap-2">
                  {job.keywords.map((keyword, index) => (
                    <span
                      key={index}
                      className="px-3 py-1 bg-gray-100 text-gray-700 rounded-full text-sm"
                    >
                      {keyword}
                    </span>
                  ))}
                </div>
              </div>
            )}
          </div>
        </div>

        {/* Sidebar */}
        <div className="space-y-6">
          {/* Stats */}
          <div className="card">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">Applications</h3>
            <div className="space-y-3">
              <div className="flex items-center justify-between">
                <span className="text-gray-600">Total Applications</span>
                <span className="font-semibold text-gray-900">{resumes.length}</span>
              </div>
              <div className="flex items-center justify-between">
                <span className="text-gray-600">Pending Review</span>
                <span className="font-semibold text-warning-600">
                  {resumes.filter(r => r.status === ResumeStatus.PENDING).length}
                </span>
              </div>
              <div className="flex items-center justify-between">
                <span className="text-gray-600">Shortlisted</span>
                <span className="font-semibold text-success-600">
                  {resumes.filter(r => r.status === ResumeStatus.SHORTLISTED).length}
                </span>
              </div>
              <div className="flex items-center justify-between">
                <span className="text-gray-600">Accepted</span>
                <span className="font-semibold text-success-600">
                  {resumes.filter(r => r.status === ResumeStatus.ACCEPTED).length}
                </span>
              </div>
            </div>
          </div>

          {/* Quick Actions */}
          <div className="card">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">Quick Actions</h3>
            <div className="space-y-3">
              <Link
                to="/upload"
                className="w-full btn-primary flex items-center justify-center space-x-2"
              >
                <Mail className="w-4 h-4" />
                <span>Upload Resume</span>
              </Link>
              <Link
                to={`/jobs/${job.id}/resumes`}
                className="w-full btn-secondary flex items-center justify-center space-x-2"
              >
                <TrendingUp className="w-4 h-4" />
                <span>View All Applications</span>
              </Link>
            </div>
          </div>
        </div>
      </div>

      {/* Recent Applications */}
      {resumes.length > 0 && (
        <div className="card">
          <div className="flex items-center justify-between mb-6">
            <h2 className="text-xl font-semibold text-gray-900">Recent Applications</h2>
            <Link
              to={`/jobs/${job.id}/resumes`}
              className="text-primary-600 hover:text-primary-700 text-sm font-medium"
            >
              View all applications
            </Link>
          </div>
          
          <div className="space-y-4">
            {resumes.slice(0, 5).map((resume) => (
              <div key={resume.id} className="flex items-center justify-between p-4 border border-gray-200 rounded-lg">
                <div className="flex items-center space-x-3">
                  {getStatusIcon(resume.status)}
                  <div>
                    <h4 className="font-medium text-gray-900">{resume.candidateName}</h4>
                    <p className="text-sm text-gray-600">{resume.candidateEmail}</p>
                  </div>
                </div>
                <div className="flex items-center space-x-3">
                  <span className={`px-2 py-1 text-xs font-medium rounded-full ${getStatusColor(resume.status)}`}>
                    {resume.status}
                  </span>
                  {resume.score && (
                    <span className="text-sm font-medium text-gray-900">
                      {resume.score.toFixed(1)}%
                    </span>
                  )}
                  <Link
                    to={`/resumes/${resume.id}`}
                    className="text-primary-600 hover:text-primary-700 text-sm font-medium"
                  >
                    View
                  </Link>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
};

export default JobDetails;