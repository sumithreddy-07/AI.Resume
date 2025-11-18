import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { 
  Search, 
  Filter, 
  FileText, 
  Mail, 
  MapPin, 
  Calendar,
  Eye,
  Trash2,
  Star,
  CheckCircle,
  XCircle,
  Clock
} from 'lucide-react';
import { Resume, ResumeStatus } from '../types';
import { resumeApi } from '../services/api';
import toast from 'react-hot-toast';

const ResumeList: React.FC = () => {
  const [resumes, setResumes] = useState<Resume[]>([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [statusFilter, setStatusFilter] = useState<ResumeStatus | 'ALL'>('ALL');

  useEffect(() => {
    loadResumes();
  }, []);

  const loadResumes = async () => {
    try {
      const data = await resumeApi.getAll();
      setResumes(data);
    } catch (error) {
      toast.error('Failed to load resumes');
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = async () => {
    if (!searchTerm.trim()) {
      loadResumes();
      return;
    }

    try {
      const data = await resumeApi.search(searchTerm);
      setResumes(data);
    } catch (error) {
      toast.error('Failed to search resumes');
    }
  };

  const handleDelete = async (id: number) => {
    if (window.confirm('Are you sure you want to delete this resume?')) {
      try {
        await resumeApi.delete(id);
        toast.success('Resume deleted successfully');
        loadResumes();
      } catch (error) {
        toast.error('Failed to delete resume');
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
        return <FileText className="w-4 h-4 text-gray-600" />;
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

  const filteredResumes = resumes.filter(resume => {
    const matchesSearch = searchTerm === '' || 
      resume.candidateName.toLowerCase().includes(searchTerm.toLowerCase()) ||
      resume.candidateEmail.toLowerCase().includes(searchTerm.toLowerCase());
    
    const matchesStatus = statusFilter === 'ALL' || resume.status === statusFilter;
    
    return matchesSearch && matchesStatus;
  });

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="w-8 h-8 border-4 border-primary-600 border-t-transparent rounded-full animate-spin"></div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">Resumes</h1>
          <p className="text-gray-600">Manage and review candidate resumes</p>
        </div>
        <Link to="/upload" className="btn-primary">
          Upload Resume
        </Link>
      </div>

      {/* Search and Filter */}
      <div className="card">
        <div className="flex flex-col md:flex-row space-y-4 md:space-y-0 md:space-x-4">
          <div className="flex-1">
            <div className="relative">
              <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 w-5 h-5 text-gray-400" />
              <input
                type="text"
                placeholder="Search by name or email..."
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
                onKeyPress={(e) => e.key === 'Enter' && handleSearch()}
                className="input pl-10"
              />
            </div>
          </div>
          <div className="flex items-center space-x-2">
            <Filter className="w-5 h-5 text-gray-400" />
            <select
              value={statusFilter}
              onChange={(e) => setStatusFilter(e.target.value as ResumeStatus | 'ALL')}
              className="input"
            >
              <option value="ALL">All Status</option>
              <option value={ResumeStatus.PENDING}>Pending</option>
              <option value={ResumeStatus.PROCESSING}>Processing</option>
              <option value={ResumeStatus.SCORED}>Scored</option>
              <option value={ResumeStatus.SHORTLISTED}>Shortlisted</option>
              <option value={ResumeStatus.ACCEPTED}>Accepted</option>
              <option value={ResumeStatus.REJECTED}>Rejected</option>
            </select>
          </div>
        </div>
      </div>

      {/* Resume List */}
      <div className="space-y-4">
        {filteredResumes.map((resume) => (
          <div key={resume.id} className="card hover:shadow-md transition-shadow">
            <div className="flex items-start justify-between">
              <div className="flex-1">
                <div className="flex items-center space-x-3 mb-2">
                  {getStatusIcon(resume.status)}
                  <h3 className="text-lg font-semibold text-gray-900">
                    {resume.candidateName}
                  </h3>
                  <span className={`px-2 py-1 text-xs font-medium rounded-full ${getStatusColor(resume.status)}`}>
                    {resume.status}
                  </span>
                  {resume.score && (
                    <span className="px-2 py-1 text-xs font-medium bg-primary-100 text-primary-800 rounded-full">
                      Score: {resume.score.toFixed(1)}%
                    </span>
                  )}
                </div>
                
                <div className="flex items-center space-x-4 text-sm text-gray-600 mb-3">
                  <div className="flex items-center space-x-1">
                    <Mail className="w-4 h-4" />
                    <span>{resume.candidateEmail}</span>
                  </div>
                  {resume.candidateLocation && (
                    <div className="flex items-center space-x-1">
                      <MapPin className="w-4 h-4" />
                      <span>{resume.candidateLocation}</span>
                    </div>
                  )}
                  {resume.yearsOfExperience && (
                    <span>{resume.yearsOfExperience} years experience</span>
                  )}
                </div>

                {resume.skills && resume.skills.length > 0 && (
                  <div className="mb-3">
                    <p className="text-sm text-gray-600 mb-1">Skills:</p>
                    <div className="flex flex-wrap gap-1">
                      {resume.skills.slice(0, 5).map((skill, index) => (
                        <span
                          key={index}
                          className="px-2 py-1 text-xs bg-gray-100 text-gray-700 rounded"
                        >
                          {skill}
                        </span>
                      ))}
                      {resume.skills.length > 5 && (
                        <span className="px-2 py-1 text-xs bg-gray-100 text-gray-700 rounded">
                          +{resume.skills.length - 5} more
                        </span>
                      )}
                    </div>
                  </div>
                )}

                <div className="flex items-center space-x-4 text-xs text-gray-500">
                  <div className="flex items-center space-x-1">
                    <Calendar className="w-3 h-3" />
                    <span>Uploaded: {new Date(resume.uploadedAt).toLocaleDateString()}</span>
                  </div>
                  {resume.processedAt && (
                    <div className="flex items-center space-x-1">
                      <Calendar className="w-3 h-3" />
                      <span>Processed: {new Date(resume.processedAt).toLocaleDateString()}</span>
                    </div>
                  )}
                </div>
              </div>

              <div className="flex items-center space-x-2 ml-4">
                <Link
                  to={`/resumes/${resume.id}`}
                  className="p-2 text-gray-400 hover:text-primary-600 hover:bg-primary-50 rounded-lg transition-colors"
                  title="View Details"
                >
                  <Eye className="w-4 h-4" />
                </Link>
                <button
                  onClick={() => handleDelete(resume.id)}
                  className="p-2 text-gray-400 hover:text-error-600 hover:bg-error-50 rounded-lg transition-colors"
                  title="Delete"
                >
                  <Trash2 className="w-4 h-4" />
                </button>
              </div>
            </div>
          </div>
        ))}
      </div>

      {filteredResumes.length === 0 && (
        <div className="text-center py-12">
          <FileText className="w-16 h-16 text-gray-400 mx-auto mb-4" />
          <h3 className="text-lg font-medium text-gray-900 mb-2">No resumes found</h3>
          <p className="text-gray-600 mb-6">
            {searchTerm || statusFilter !== 'ALL' 
              ? 'Try adjusting your search or filter criteria.' 
              : 'Get started by uploading your first resume.'}
          </p>
          {!searchTerm && statusFilter === 'ALL' && (
            <Link to="/upload" className="btn-primary">
              Upload Resume
            </Link>
          )}
        </div>
      )}
    </div>
  );
};

export default ResumeList;