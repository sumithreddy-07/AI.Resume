import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { resumeApi } from '../services/api';
import { ResumeUploadRequest } from '../types';
import ResumeUpload from '../components/ResumeUpload';
import toast from 'react-hot-toast';

const ResumeUploadPage: React.FC = () => {
  const [isLoading, setIsLoading] = useState(false);
  const navigate = useNavigate();

  const handleUpload = async (data: ResumeUploadRequest) => {
    setIsLoading(true);
    try {
      await resumeApi.upload(data);
      toast.success('Resume uploaded successfully!');
      navigate('/resumes');
    } catch (error) {
      toast.error('Failed to upload resume. Please try again.');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-gray-50 py-8">
      <ResumeUpload onUpload={handleUpload} isLoading={isLoading} />
    </div>
  );
};

export default ResumeUploadPage;