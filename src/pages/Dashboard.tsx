import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { 
  Briefcase, 
  FileText, 
  Clock, 
  CheckCircle, 
  TrendingUp,
  Plus,
  Upload
} from 'lucide-react';
import { DashboardStats, JobPosting, Resume } from '../types';
import { dashboardApi } from '../services/api';
import toast from 'react-hot-toast';

const Dashboard: React.FC = () => {
  const [stats, setStats] = useState<DashboardStats | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadDashboardStats();
  }, []);

  const loadDashboardStats = async () => {
    try {
      const data = await dashboardApi.getStats();
      setStats(data);
    } catch (error) {
      toast.error('Failed to load dashboard statistics');
    } finally {
      setLoading(false);
    }
  };

  const StatCard: React.FC<{
    title: string;
    value: number;
    icon: React.ReactNode;
    color: string;
    link?: string;
  }> = ({ title, value, icon, color, link }) => {
    const content = (
      <div className="card">
        <div className="flex items-center justify-between">
          <div>
            <p className="text-sm font-medium text-gray-600">{title}</p>
            <p className="text-2xl font-bold text-gray-900">{value}</p>
          </div>
          <div className={`p-3 rounded-lg ${color}`}>
            {icon}
          </div>
        </div>
      </div>
    );

    return link ? (
      <Link to={link} className="block hover:transform hover:scale-105 transition-transform">
        {content}
      </Link>
    ) : content;
  };

  const RecentItem: React.FC<{
    title: string;
    subtitle: string;
    date: string;
    status?: string;
  }> = ({ title, subtitle, date, status }) => (
    <div className="flex items-center justify-between p-4 border-b border-gray-100 last:border-b-0">
      <div className="flex-1">
        <h4 className="text-sm font-medium text-gray-900">{title}</h4>
        <p className="text-sm text-gray-600">{subtitle}</p>
        <p className="text-xs text-gray-500">{new Date(date).toLocaleDateString()}</p>
      </div>
      {status && (
        <span className={`px-2 py-1 text-xs font-medium rounded-full ${
          status === 'ACTIVE' ? 'bg-success-100 text-success-800' :
          status === 'PENDING' ? 'bg-warning-100 text-warning-800' :
          'bg-gray-100 text-gray-800'
        }`}>
          {status}
        </span>
      )}
    </div>
  );

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="w-8 h-8 border-4 border-primary-600 border-t-transparent rounded-full animate-spin"></div>
      </div>
    );
  }

  return (
    <div className="space-y-8">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">Dashboard</h1>
          <p className="text-gray-600">Welcome to your resume shortlisting dashboard</p>
        </div>
        <div className="flex space-x-3">
          <Link to="/jobs/create" className="btn-primary flex items-center space-x-2">
            <Plus className="w-4 h-4" />
            <span>Create Job</span>
          </Link>
          <Link to="/upload" className="btn-secondary flex items-center space-x-2">
            <Upload className="w-4 h-4" />
            <span>Upload Resume</span>
          </Link>
        </div>
      </div>

      {/* Statistics Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        <StatCard
          title="Total Jobs"
          value={stats?.totalJobs || 0}
          icon={<Briefcase className="w-6 h-6 text-white" />}
          color="bg-primary-500"
          link="/jobs"
        />
        <StatCard
          title="Total Resumes"
          value={stats?.totalResumes || 0}
          icon={<FileText className="w-6 h-6 text-white" />}
          color="bg-success-500"
          link="/resumes"
        />
        <StatCard
          title="Pending Reviews"
          value={stats?.pendingResumes || 0}
          icon={<Clock className="w-6 h-6 text-white" />}
          color="bg-warning-500"
        />
        <StatCard
          title="Shortlisted"
          value={stats?.shortlistedResumes || 0}
          icon={<CheckCircle className="w-6 h-6 text-white" />}
          color="bg-success-600"
        />
      </div>

      {/* Recent Activity */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
        {/* Recent Job Postings */}
        <div className="card">
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-lg font-semibold text-gray-900">Recent Job Postings</h3>
            <Link to="/jobs" className="text-sm text-primary-600 hover:text-primary-700">
              View all
            </Link>
          </div>
          <div className="space-y-0">
            {stats?.recentJobs?.slice(0, 5).map((job) => (
              <RecentItem
                key={job.id}
                title={job.title}
                subtitle={job.company}
                date={job.postedAt}
                status={job.status}
              />
            ))}
            {(!stats?.recentJobs || stats.recentJobs.length === 0) && (
              <p className="text-gray-500 text-center py-4">No recent job postings</p>
            )}
          </div>
        </div>

        {/* Recent Resumes */}
        <div className="card">
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-lg font-semibold text-gray-900">Recent Resumes</h3>
            <Link to="/resumes" className="text-sm text-primary-600 hover:text-primary-700">
              View all
            </Link>
          </div>
          <div className="space-y-0">
            {stats?.recentResumes?.slice(0, 5).map((resume) => (
              <RecentItem
                key={resume.id}
                title={resume.candidateName}
                subtitle={resume.candidateEmail}
                date={resume.uploadedAt}
                status={resume.status}
              />
            ))}
            {(!stats?.recentResumes || stats.recentResumes.length === 0) && (
              <p className="text-gray-500 text-center py-4">No recent resumes</p>
            )}
          </div>
        </div>
      </div>

      {/* Quick Actions */}
      <div className="card">
        <h3 className="text-lg font-semibold text-gray-900 mb-4">Quick Actions</h3>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <Link
            to="/jobs/create"
            className="flex items-center p-4 border border-gray-200 rounded-lg hover:border-primary-300 hover:bg-primary-50 transition-colors"
          >
            <Plus className="w-6 h-6 text-primary-600 mr-3" />
            <div>
              <h4 className="font-medium text-gray-900">Create Job Posting</h4>
              <p className="text-sm text-gray-600">Add a new job opportunity</p>
            </div>
          </Link>
          <Link
            to="/upload"
            className="flex items-center p-4 border border-gray-200 rounded-lg hover:border-primary-300 hover:bg-primary-50 transition-colors"
          >
            <Upload className="w-6 h-6 text-primary-600 mr-3" />
            <div>
              <h4 className="font-medium text-gray-900">Upload Resume</h4>
              <p className="text-sm text-gray-600">Process a new candidate</p>
            </div>
          </Link>
          <Link
            to="/resumes"
            className="flex items-center p-4 border border-gray-200 rounded-lg hover:border-primary-300 hover:bg-primary-50 transition-colors"
          >
            <TrendingUp className="w-6 h-6 text-primary-600 mr-3" />
            <div>
              <h4 className="font-medium text-gray-900">Review Resumes</h4>
              <p className="text-sm text-gray-600">Check candidate scores</p>
            </div>
          </Link>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;