import { API_BASE_URL } from '../config';
import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { Sparkles, Compass, ExternalLink, CheckCircle2 } from 'lucide-react';
import './Roadmap.css';

export const Roadmap = () => {
  const { getAuthHeader, logout } = useAuth();
  const [resumes, setResumes] = useState([]);
  const [jobs, setJobs] = useState([]);
  const [selectedResumeId, setSelectedResumeId] = useState('');
  const [selectedJobId, setSelectedJobId] = useState('');
  
  const [roadmap, setRoadmap] = useState(null);
  const [loading, setLoading] = useState(false);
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

      const resRoadmap = await fetch(`${API_BASE_URL}/api/roadmaps/latest`, { headers: getAuthHeader() });
      if (resRoadmap.ok) {
        const data = await resRoadmap.json();
        if (data && data.roadmapJson) {
          setRoadmap(JSON.parse(data.roadmapJson));
        }
      }
    } catch (err) {
      console.error(err);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  const handleGenerateRoadmap = async () => {
    if (!selectedResumeId || !selectedJobId) {
      return setError('Please select both a resume and a job description');
    }

    setLoading(true);
    setError('');
    setRoadmap(null);

    try {
      const response = await fetch(`${API_BASE_URL}/api/roadmaps/generate`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', ...getAuthHeader() },
        body: JSON.stringify({ resumeId: selectedResumeId, jobId: selectedJobId })
      });

      const data = await handleFetchResponse(response);

      setSuccess('Roadmap generated successfully!');
      setRoadmap(JSON.parse(data.roadmapJson));
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="roadmap-container fade-in">
      <div className="page-header" style={{ marginBottom: '2rem' }}>
        <h1>Personalized Learning Roadmap</h1>
        <p>Analyze target placement profiles to generate week-by-week study goals, resource directories, and milestone builds.</p>
      </div>

      {error && <div className="auth-error-msg">{error}</div>}
      {success && <div className="auth-success-msg">{success}</div>}

      <div className="roadmap-grid-layout">
        <div className="roadmap-left card" style={{ height: 'fit-content' }}>
          <h3>Configure Plan</h3>
          <div style={{ marginTop: '1.25rem' }}>
            <div className="form-group">
              <label className="form-label">Resume Basis</label>
              <select className="form-input" value={selectedResumeId} onChange={(e) => setSelectedResumeId(e.target.value)}>
                <option value="" disabled>-- Choose Resume --</option>
                {resumes.map((res) => (
                  <option key={res.id} value={res.id}>{res.fileName}</option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">Target Job Goal</label>
              <select className="form-input" value={selectedJobId} onChange={(e) => setSelectedJobId(e.target.value)}>
                <option value="" disabled>-- Choose Job Listing --</option>
                {jobs.map((job) => (
                  <option key={job.id} value={job.id}>{job.title} {job.company ? `at ${job.company}` : ''}</option>
                ))}
              </select>
            </div>

            <button className="btn btn-primary" style={{ width: '100%', marginTop: '0.75rem' }} onClick={handleGenerateRoadmap} disabled={loading || resumes.length === 0 || jobs.length === 0}>
              <Sparkles size={18} /> {loading ? 'Building Path...' : 'Create Roadmap'}
            </button>
          </div>
        </div>

        <div className="roadmap-right">
          {loading ? (
            <div className="card loading-roadmap-card" style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', minHeight: '350px', textAlign: 'center' }}>
              <Compass size={48} className="sparkles-loading-icon" />
              <h2 style={{ marginTop: '1.5rem' }}>Customizing Study Path</h2>
              <p style={{ marginTop: '0.5rem', color: 'var(--text-secondary)' }}>Comparing keyword metrics and sourcing free learning assets...</p>
            </div>
          ) : roadmap && roadmap.weeks ? (
            <div className="weeks-timeline-list">
              {roadmap.weeks.map((wk, idx) => (
                <div key={idx} className="card week-card fade-in" style={{ marginBottom: '1.5rem' }}>
                  <div className="week-card-header">
                    <div className="week-badge">Week {wk.weekNumber || (idx + 1)}</div>
                    {wk.project && <div className="project-tag">Project: {wk.project}</div>}
                  </div>

                  <div className="week-body" style={{ marginTop: '1.5rem' }}>
                    <div className="topics-section">
                      <h4>Core Study Topics</h4>
                      <ul className="roadmap-topic-list" style={{ marginTop: '0.75rem', listStyle: 'none', paddingLeft: 0 }}>
                        {wk.topics?.map((topic, i) => (
                          <li key={i} style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.5rem', fontSize: '0.9rem', color: 'var(--text-secondary)' }}>
                            <CheckCircle2 size={16} style={{ color: 'var(--primary)', flexShrink: 0 }} />
                            <span>{topic}</span>
                          </li>
                        ))}
                      </ul>
                    </div>

                    {wk.resources && wk.resources.length > 0 && (
                      <div className="resources-section" style={{ marginTop: '1.5rem', borderTop: '1px solid var(--border)', paddingTop: '1rem' }}>
                        <h4>Sourced Resources</h4>
                        <div className="resources-links-list" style={{ display: 'flex', flexWrap: 'wrap', gap: '1rem', marginTop: '0.75rem' }}>
                          {wk.resources.map((url, i) => {
                            let cleanLabel = "Resource Link";
                            if (url.includes("spring.io")) cleanLabel = "Spring Guides";
                            else if (url.includes("react.dev")) cleanLabel = "React Documentation";
                            else if (url.includes("ai.google.dev")) cleanLabel = "Google AI Docs";
                            else if (url.includes("freecodecamp")) cleanLabel = "freeCodeCamp";
                            else if (url.includes("leetcode")) cleanLabel = "LeetCode Practice";
                            
                            return (
                              <a key={i} href={url} target="_blank" rel="noopener noreferrer" className="roadmap-resource-link">
                                <span>{cleanLabel}</span>
                                <ExternalLink size={12} />
                              </a>
                            );
                          })}
                        </div>
                      </div>
                    )}
                  </div>
                </div>
              ))}
            </div>
          ) : (
            <div className="card empty-panel-card" style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', height: '100%', minHeight: '350px', color: 'var(--text-muted)' }}>
              <Compass size={48} style={{ marginBottom: '1rem', opacity: 0.3 }} />
              <p>Configure and generate your custom week-by-week study roadmap above.</p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default Roadmap;
