import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Plus, X } from 'lucide-react';
import { JobPostingRequest } from '../types';
import { jobPostingApi } from '../services/api';
import toast from 'react-hot-toast';

const CreateJob: React.FC = () => {
  const navigate = useNavigate();
  const [isLoading, setIsLoading] = useState(false);
  const [formData, setFormData] = useState<JobPostingRequest>({
    title: '',
    description: '',
    company: '',
    location: '',
    department: '',
    requiredSkills: [],
    preferredSkills: [],
    keywords: [],
    minExperience: undefined,
    maxExperience: undefined,
    educationLevel: '',
    deadline: ''
  });

  const [skillInput, setSkillInput] = useState('');
  const [keywordInput, setKeywordInput] = useState('');

  const handleInputChange = (field: keyof JobPostingRequest, value: any) => {
    setFormData(prev => ({ ...prev, [field]: value }));
  };

  const addSkill = (type: 'required' | 'preferred') => {
    if (skillInput.trim()) {
      const newSkill = skillInput.trim();
      if (type === 'required') {
        handleInputChange('requiredSkills', [...formData.requiredSkills, newSkill]);
      } else {
        handleInputChange('preferredSkills', [...formData.preferredSkills, newSkill]);
      }
      setSkillInput('');
    }
  };

  const removeSkill = (type: 'required' | 'preferred', index: number) => {
    if (type === 'required') {
      handleInputChange('requiredSkills', formData.requiredSkills.filter((_, i) => i !== index));
    } else {
      handleInputChange('preferredSkills', formData.preferredSkills.filter((_, i) => i !== index));
    }
  };

  const addKeyword = () => {
    if (keywordInput.trim()) {
      const newKeyword = keywordInput.trim();
      handleInputChange('keywords', [...formData.keywords, newKeyword]);
      setKeywordInput('');
    }
  };

  const removeKeyword = (index: number) => {
    handleInputChange('keywords', formData.keywords.filter((_, i) => i !== index));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setIsLoading(true);

    try {
      await jobPostingApi.create(formData);
      toast.success('Job posting created successfully!');
      navigate('/jobs');
    } catch (error) {
      toast.error('Failed to create job posting. Please try again.');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="max-w-4xl mx-auto">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-gray-900">Create Job Posting</h1>
        <p className="text-gray-600">Add a new job opportunity to your listings</p>
      </div>

      <form onSubmit={handleSubmit} className="space-y-8">
        <div className="card">
          <h2 className="text-xl font-semibold text-gray-900 mb-6">Basic Information</h2>
          
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label htmlFor="title" className="block text-sm font-medium text-gray-700 mb-1">
                Job Title *
              </label>
              <input
                type="text"
                id="title"
                value={formData.title}
                onChange={(e) => handleInputChange('title', e.target.value)}
                className="input"
                placeholder="e.g., Senior Software Engineer"
                required
              />
            </div>

            <div>
              <label htmlFor="company" className="block text-sm font-medium text-gray-700 mb-1">
                Company *
              </label>
              <input
                type="text"
                id="company"
                value={formData.company}
                onChange={(e) => handleInputChange('company', e.target.value)}
                className="input"
                placeholder="e.g., Tech Corp"
                required
              />
            </div>

            <div>
              <label htmlFor="location" className="block text-sm font-medium text-gray-700 mb-1">
                Location
              </label>
              <input
                type="text"
                id="location"
                value={formData.location}
                onChange={(e) => handleInputChange('location', e.target.value)}
                className="input"
                placeholder="e.g., San Francisco, CA"
              />
            </div>

            <div>
              <label htmlFor="department" className="block text-sm font-medium text-gray-700 mb-1">
                Department
              </label>
              <input
                type="text"
                id="department"
                value={formData.department}
                onChange={(e) => handleInputChange('department', e.target.value)}
                className="input"
                placeholder="e.g., Engineering"
              />
            </div>
          </div>

          <div className="mt-6">
            <label htmlFor="description" className="block text-sm font-medium text-gray-700 mb-1">
              Job Description *
            </label>
            <textarea
              id="description"
              value={formData.description}
              onChange={(e) => handleInputChange('description', e.target.value)}
              className="textarea h-32"
              placeholder="Provide a detailed description of the role, responsibilities, and requirements..."
              required
            />
          </div>
        </div>

        <div className="card">
          <h2 className="text-xl font-semibold text-gray-900 mb-6">Requirements</h2>
          
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label htmlFor="minExperience" className="block text-sm font-medium text-gray-700 mb-1">
                Minimum Experience (years)
              </label>
              <input
                type="number"
                id="minExperience"
                value={formData.minExperience || ''}
                onChange={(e) => handleInputChange('minExperience', e.target.value ? parseInt(e.target.value) : undefined)}
                className="input"
                min="0"
                placeholder="e.g., 3"
              />
            </div>

            <div>
              <label htmlFor="maxExperience" className="block text-sm font-medium text-gray-700 mb-1">
                Maximum Experience (years)
              </label>
              <input
                type="number"
                id="maxExperience"
                value={formData.maxExperience || ''}
                onChange={(e) => handleInputChange('maxExperience', e.target.value ? parseInt(e.target.value) : undefined)}
                className="input"
                min="0"
                placeholder="e.g., 8"
              />
            </div>

            <div>
              <label htmlFor="educationLevel" className="block text-sm font-medium text-gray-700 mb-1">
                Education Level
              </label>
              <select
                id="educationLevel"
                value={formData.educationLevel}
                onChange={(e) => handleInputChange('educationLevel', e.target.value)}
                className="input"
              >
                <option value="">Select education level</option>
                <option value="High School">High School</option>
                <option value="Associate's Degree">Associate's Degree</option>
                <option value="Bachelor's Degree">Bachelor's Degree</option>
                <option value="Master's Degree">Master's Degree</option>
                <option value="PhD">PhD</option>
              </select>
            </div>

            <div>
              <label htmlFor="deadline" className="block text-sm font-medium text-gray-700 mb-1">
                Application Deadline
              </label>
              <input
                type="datetime-local"
                id="deadline"
                value={formData.deadline}
                onChange={(e) => handleInputChange('deadline', e.target.value)}
                className="input"
              />
            </div>
          </div>
        </div>

        <div className="card">
          <h2 className="text-xl font-semibold text-gray-900 mb-6">Skills & Keywords</h2>
          
          {/* Required Skills */}
          <div className="mb-6">
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Required Skills
            </label>
            <div className="flex space-x-2 mb-3">
              <input
                type="text"
                value={skillInput}
                onChange={(e) => setSkillInput(e.target.value)}
                onKeyPress={(e) => e.key === 'Enter' && (e.preventDefault(), addSkill('required'))}
                className="input flex-1"
                placeholder="e.g., Java, Spring Boot"
              />
              <button
                type="button"
                onClick={() => addSkill('required')}
                className="btn-secondary"
              >
                <Plus className="w-4 h-4" />
              </button>
            </div>
            <div className="flex flex-wrap gap-2">
              {formData.requiredSkills.map((skill, index) => (
                <span
                  key={index}
                  className="inline-flex items-center px-3 py-1 rounded-full text-sm bg-primary-100 text-primary-800"
                >
                  {skill}
                  <button
                    type="button"
                    onClick={() => removeSkill('required', index)}
                    className="ml-2 text-primary-600 hover:text-primary-800"
                  >
                    <X className="w-3 h-3" />
                  </button>
                </span>
              ))}
            </div>
          </div>

          {/* Preferred Skills */}
          <div className="mb-6">
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Preferred Skills
            </label>
            <div className="flex space-x-2 mb-3">
              <input
                type="text"
                value={skillInput}
                onChange={(e) => setSkillInput(e.target.value)}
                onKeyPress={(e) => e.key === 'Enter' && (e.preventDefault(), addSkill('preferred'))}
                className="input flex-1"
                placeholder="e.g., AWS, Docker"
              />
              <button
                type="button"
                onClick={() => addSkill('preferred')}
                className="btn-secondary"
              >
                <Plus className="w-4 h-4" />
              </button>
            </div>
            <div className="flex flex-wrap gap-2">
              {formData.preferredSkills.map((skill, index) => (
                <span
                  key={index}
                  className="inline-flex items-center px-3 py-1 rounded-full text-sm bg-warning-100 text-warning-800"
                >
                  {skill}
                  <button
                    type="button"
                    onClick={() => removeSkill('preferred', index)}
                    className="ml-2 text-warning-600 hover:text-warning-800"
                  >
                    <X className="w-3 h-3" />
                  </button>
                </span>
              ))}
            </div>
          </div>

          {/* Keywords */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Keywords
            </label>
            <div className="flex space-x-2 mb-3">
              <input
                type="text"
                value={keywordInput}
                onChange={(e) => setKeywordInput(e.target.value)}
                onKeyPress={(e) => e.key === 'Enter' && (e.preventDefault(), addKeyword())}
                className="input flex-1"
                placeholder="e.g., remote, full-time, startup"
              />
              <button
                type="button"
                onClick={addKeyword}
                className="btn-secondary"
              >
                <Plus className="w-4 h-4" />
              </button>
            </div>
            <div className="flex flex-wrap gap-2">
              {formData.keywords.map((keyword, index) => (
                <span
                  key={index}
                  className="inline-flex items-center px-3 py-1 rounded-full text-sm bg-gray-100 text-gray-800"
                >
                  {keyword}
                  <button
                    type="button"
                    onClick={() => removeKeyword(index)}
                    className="ml-2 text-gray-600 hover:text-gray-800"
                  >
                    <X className="w-3 h-3" />
                  </button>
                </span>
              ))}
            </div>
          </div>
        </div>

        <div className="flex justify-end space-x-4">
          <button
            type="button"
            onClick={() => navigate('/jobs')}
            className="btn-secondary"
          >
            Cancel
          </button>
          <button
            type="submit"
            disabled={isLoading || !formData.title || !formData.company || !formData.description}
            className="btn-primary disabled:opacity-50 disabled:cursor-not-allowed"
          >
            {isLoading ? 'Creating...' : 'Create Job Posting'}
          </button>
        </div>
      </form>
    </div>
  );
};

export default CreateJob;