import { API_BASE_URL } from '../config';
import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { Briefcase, Sparkles, AlertCircle, CheckCircle, HelpCircle } from 'lucide-react';
import './JobMatch.css';

export const JobMatch = () => {
  const { getAuthHeader, logout } = useAuth();
  const [resumes, setResumes] = useState([]);
  const [jobs, setJobs] = useState([]);
  const [selectedResumeId, setSelectedResumeId] = useState('');
  const [selectedJobId, setSelectedJobId] = useState('');
  
  const [title, setTitle] = useState('');
  const [company, setCompany] = useState('');
  const [rawText, setRawText] = useState('');
  
  const [loading, setLoading] = useState(false);
  const [comparing, setComparing] = useState(false);
  const [analysisResult, setAnalysisResult] = useState(null);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const handleFetchResponse = async (response) => {
    if (response.status === 401 || response.status === 403) {
      logout();
      throw new Error('Your session has expired. Please log in again.');
    }
    if (!response.ok) {
      let errMsg = 'Operation failed';
      try {
        const errData = await response.json();
        errMsg = errData.message || errMsg;
      } catch (_) {}
      throw new Error(errMsg);
    }
    return await response.json();
  };

  const fetchData = async () => {
    try {
      const resResumes = await fetch(`${API_BASE_URL}/api/resumes`, { headers: getAuthHeader() });
      if (resResumes.status === 401 || resResumes.status === 403) {
        logout();
        return;
      }
      if (resResumes.ok) {
        const data = await resResumes.json();
        setResumes(data);
        if (data.length > 0) setSelectedResumeId(data[0].id);
      }

      const resJobs = await fetch(`${API_BASE_URL}/api/jobs`, { headers: getAuthHeader() });
      if (resJobs.ok) {
        const data = await resJobs.json();
        setJobs(data);
        if (data.length > 0) setSelectedJobId(data[0].id);
      }
    } catch (err) {
      console.error("Failed to load initial data", err);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  const handleAddJob = async (e) => {
    e.preventDefault();
    if (!title || !rawText) return setError('Title and description text are required');

    setLoading(true);
    setError('');
    setSuccess('');

    try {
      const response = await fetch(`${API_BASE_URL}/api/jobs`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          ...getAuthHeader()
        },
        body: JSON.stringify({ title, company, rawText })
      });

      const data = await handleFetchResponse(response);

      setSuccess('Job Description added and parsed successfully!');
      setTitle('');
      setCompany('');
      setRawText('');
      fetchData();
      setSelectedJobId(data.id);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleCompare = async () => {
    if (!selectedResumeId || !selectedJobId) {
      return setError('Please select both a resume and a job description.');
    }

    setComparing(true);
    setError('');
    setAnalysisResult(null);

    try {
      const response = await fetch(`http://localhost:8080/api/jobs/compare?resumeId=${selectedResumeId}&jobId=${selectedJobId}`, {
        headers: getAuthHeader()
      });

      const data = await handleFetchResponse(response);

      const parsedData = typeof data === 'string' ? JSON.parse(data) : data;
      setAnalysisResult(parsedData);
    } catch (err) {
      setError(err.message);
    } finally {
      setComparing(false);
    }
  };

  return (
    <div className="jobmatch-page-container fade-in">
      <div className="page-header" style={{ marginBottom: '2rem' }}>
        <h1>Job Match & Skill Gap Analysis</h1>
        <p>Paste a job description and contrast it side-by-side with your resume keywords to inspect matching rates and fill target gaps.</p>
      </div>

      {error && <div className="auth-error-msg">{error}</div>}
      {success && <div className="auth-success-msg">{success}</div>}

      <div className="jobmatch-grid-layout">
        <div className="jobmatch-left">
          <div className="card form-card" style={{ marginBottom: '1.5rem' }}>
            <h3>Paste Job Description</h3>
            <form onSubmit={handleAddJob} style={{ marginTop: '1rem' }}>
              <div className="form-group">
                <label className="form-label">Job Title</label>
                <input 
                  type="text" 
                  className="form-input" 
                  placeholder="e.g. Frontend Engineer" 
                  value={title} 
                  onChange={(e) => setTitle(e.target.value)} 
                  required 
                />
              </div>
              <div className="form-group">
                <label className="form-label">Company</label>
                <input 
                  type="text" 
                  className="form-input" 
                  placeholder="e.g. Google" 
                  value={company} 
                  onChange={(e) => setCompany(e.target.value)} 
                />
              </div>
              <div className="form-group">
                <label className="form-label">Job Details / Raw JD Text</label>
                <textarea 
                  className="form-input" 
                  rows="6" 
                  placeholder="Paste details, requirements, responsibilities, etc." 
                  value={rawText} 
                  onChange={(e) => setRawText(e.target.value)} 
                  required
                />
              </div>
              <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={loading}>
                {loading ? 'Analyzing JD...' : 'Save & Analyze Job'}
              </button>
            </form>
          </div>

          <div className="card selectors-card">
            <h3>Start Match Evaluation</h3>
            <div style={{ marginTop: '1.25rem' }}>
              <div className="form-group">
                <label className="form-label">Select Resume</label>
                <select className="form-input" value={selectedResumeId} onChange={(e) => setSelectedResumeId(e.target.value)}>
                  <option value="" disabled>-- Choose Resume --</option>
                  {resumes.map((res) => (
                    <option key={res.id} value={res.id}>{res.fileName}</option>
                  ))}
                </select>
              </div>

              <div className="form-group">
                <label className="form-label">Select Job Target</label>
                <select className="form-input" value={selectedJobId} onChange={(e) => setSelectedJobId(e.target.value)}>
                  <option value="" disabled>-- Choose Job Listing --</option>
                  {jobs.map((job) => (
                    <option key={job.id} value={job.id}>{job.title} {job.company ? `at ${job.company}` : ''}</option>
                  ))}
                </select>
              </div>

              <button className="btn btn-primary" style={{ width: '100%', marginTop: '0.5rem' }} onClick={handleCompare} disabled={comparing || resumes.length === 0 || jobs.length === 0}>
                <Sparkles size={16} /> {comparing ? 'Comparing...' : 'Run Skill Gap Scan'}
              </button>
            </div>
          </div>
        </div>

        <div className="jobmatch-right">
          {analysisResult ? (
            <div className="card results-card fade-in">
              <div className="results-header">
                <h2>Skill Match Report</h2>
                <div className="score-header-group">
                  <span className="score-label">Match Percentage</span>
                  <div className={`ats-big-score ${analysisResult.matchPercentage >= 80 ? 'good' : analysisResult.matchPercentage >= 50 ? 'avg' : 'bad'}`}>
                    {analysisResult.matchPercentage}%
                  </div>
                </div>
              </div>

              <div className="results-body" style={{ marginTop: '2rem' }}>
                <div className="skills-gap-grid">
                  <div className="card strength-card">
                    <h4 style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: 'var(--accent-green)' }}>
                      <CheckCircle size={18} /> Matching Skills
                    </h4>
                    <div className="skills-badge-list" style={{ marginTop: '0.75rem' }}>
                      {analysisResult.matchingSkills?.length === 0 ? (
                        <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>No matching skills identified.</p>
                      ) : (
                        analysisResult.matchingSkills?.map((skill, i) => (
                          <span key={i} className="badge badge-success">{skill}</span>
                        ))
                      )}
                    </div>
                  </div>

                  <div className="card weakness-card">
                    <h4 style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: 'var(--accent-red)' }}>
                      <AlertCircle size={18} /> Missing Skills
                    </h4>
                    <div className="skills-badge-list" style={{ marginTop: '0.75rem' }}>
                      {analysisResult.missingSkills?.length === 0 ? (
                        <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>All required skills are present!</p>
                      ) : (
                        analysisResult.missingSkills?.map((skill, i) => (
                          <span key={i} className="badge badge-danger">{skill}</span>
                        ))
                      )}
                    </div>
                  </div>
                </div>

                <div className="analysis-section" style={{ marginTop: '2rem' }}>
                  <h3>Action Plan to Bridge Gaps</h3>
                  <ul className="analysis-list" style={{ marginTop: '0.75rem' }}>
                    {analysisResult.recommendations?.map((rec, i) => (
                      <li key={i} className="rec-list-item">{rec}</li>
                    ))}
                  </ul>
                </div>
              </div>
            </div>
          ) : (
            <div className="card empty-panel-card" style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContext: 'center', justifyContent: 'center', height: '100%', minHeight: '350px', color: 'var(--text-muted)' }}>
              <HelpCircle size={48} style={{ marginBottom: '1rem', opacity: 0.3 }} />
              {resumes.length === 0 || jobs.length === 0 ? (
                <p style={{ fontSize: '0.9rem', maxWidth: '300px', textAlign: 'center' }}>
                  You need to upload at least one resume and save one job description before running comparisons.
                </p>
              ) : (
                <p style={{ fontSize: '0.9rem' }}>Select a target resume and saved job listing, then click "Run Skill Gap Scan".</p>
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default JobMatch;
