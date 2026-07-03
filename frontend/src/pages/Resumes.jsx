import { API_BASE_URL } from '../config';
import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { UploadCloud, FileText, Sparkles, Trash2, Award, CheckCircle, AlertTriangle } from 'lucide-react';
import './Resumes.css';

export const Resumes = () => {
  const { getAuthHeader, logout } = useAuth();
  const [resumes, setResumes] = useState([]);
  const [selectedResume, setSelectedResume] = useState(null);
  const [file, setFile] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [analyzing, setAnalyzing] = useState(false);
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

  const fetchResumes = async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/api/resumes`, {
        headers: getAuthHeader()
      });
      if (response.status === 401 || response.status === 403) {
        logout();
        return;
      }
      if (response.ok) {
        const data = await response.json();
        setResumes(data);
      }
    } catch (err) {
      console.error("Failed to fetch resumes", err);
    }
  };

  useEffect(() => {
    fetchResumes();
  }, []);

  const handleFileChange = (e) => {
    setFile(e.target.files[0]);
    setError('');
  };

  const handleUpload = async (e) => {
    e.preventDefault();
    if (!file) return setError('Please select a file');

    setUploading(true);
    setError('');
    setSuccess('');

    const formData = new FormData();
    formData.append('file', file);

    try {
      const response = await fetch(`${API_BASE_URL}/api/resumes/upload`, {
        method: 'POST',
        headers: getAuthHeader(),
        body: formData
      });

      const data = await handleFetchResponse(response);

      setSuccess('Resume uploaded successfully!');
      setFile(null);
      fetchResumes();
    } catch (err) {
      setError(err.message);
    } finally {
      setUploading(false);
    }
  };

  const handleAnalyze = async (id) => {
    setAnalyzing(true);
    setError('');
    try {
      const response = await fetch(`http://localhost:8080/api/resumes/${id}/analyze`, {
        method: 'POST',
        headers: getAuthHeader()
      });

      const data = await handleFetchResponse(response);

      setSuccess('Resume analyzed successfully!');
      fetchResumes();
      setSelectedResume(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setAnalyzing(false);
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to delete this resume?')) return;

    try {
      const response = await fetch(`http://localhost:8080/api/resumes/${id}`, {
        method: 'DELETE',
        headers: getAuthHeader()
      });

      if (response.status === 401 || response.status === 403) {
        logout();
        throw new Error('Session expired');
      }

      if (response.ok) {
        setSuccess('Resume deleted successfully!');
        if (selectedResume?.id === id) {
          setSelectedResume(null);
        }
        fetchResumes();
      } else {
        const data = await response.json().catch(() => ({}));
        throw new Error(data.message || 'Failed to delete resume');
      }
    } catch (err) {
      setError(err.message);
    }
  };

  const parseAnalysis = (resume) => {
    if (!resume.analysisJson) return null;
    try {
      return JSON.parse(resume.analysisJson);
    } catch (e) {
      return null;
    }
  };

  const analysis = selectedResume ? parseAnalysis(selectedResume) : null;

  return (
    <div className="resumes-page-container fade-in">
      <div className="page-header" style={{ marginBottom: '2rem' }}>
        <h1>Resume Management & ATS Scanner</h1>
        <p>Upload your resume in PDF/DOCX format to calculate ATS match quality and extract keyword listings.</p>
      </div>

      {error && <div className="auth-error-msg">{error}</div>}
      {success && <div className="auth-success-msg">{success}</div>}

      <div className="resumes-grid-layout">
        <div className="resumes-left-panel">
          <div className="card upload-card" style={{ marginBottom: '1.5rem' }}>
            <h3>Upload New Resume</h3>
            <form onSubmit={handleUpload} className="file-upload-form">
              <label className="drag-drop-zone">
                <UploadCloud size={36} className="upload-icon" />
                <span className="file-label-text">{file ? file.name : 'Choose PDF/DOCX file'}</span>
                <span className="file-limit">Max size 10MB</span>
                <input type="file" onChange={handleFileChange} accept=".pdf,.docx" style={{ display: 'none' }} />
              </label>
              <button type="submit" className="btn btn-primary" style={{ width: '100%', marginTop: '1rem' }} disabled={uploading || !file}>
                {uploading ? 'Uploading...' : 'Upload File'}
              </button>
            </form>
          </div>

          <div className="card resumes-list-card">
            <h3>My Resumes</h3>
            {resumes.length === 0 ? (
              <p style={{ marginTop: '1rem', textAlign: 'center', color: 'var(--text-muted)', fontSize: '0.9rem' }}>No resumes uploaded yet.</p>
            ) : (
              <div className="resumes-list">
                {resumes.map((res) => (
                  <div key={res.id} className={`resume-list-item ${selectedResume?.id === res.id ? 'selected' : ''}`}>
                    <div className="resume-item-main" onClick={() => setSelectedResume(res)}>
                      <FileText size={20} className="doc-icon" />
                      <div className="resume-item-details">
                        <h4>{res.fileName}</h4>
                        <span>Uploaded {new Date(res.uploadedAt).toLocaleDateString()}</span>
                      </div>
                    </div>
                    <div className="resume-item-actions">
                      {res.atsScore != null ? (
                        <div className={`ats-small-score ${res.atsScore >= 80 ? 'good' : res.atsScore >= 60 ? 'avg' : 'bad'}`}>
                          {res.atsScore}%
                        </div>
                      ) : (
                        <button className="btn-icon-action" onClick={() => handleAnalyze(res.id)} disabled={analyzing} title="Run ATS Analysis">
                          <Sparkles size={16} />
                        </button>
                      )}
                      <button className="btn-icon-action delete" onClick={() => handleDelete(res.id)} title="Delete">
                        <Trash2 size={16} />
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>

        <div className="resumes-right-panel">
          {selectedResume ? (
            <div className="card analysis-details-card fade-in">
              <div className="analysis-detail-header">
                <div className="resume-heading">
                  <h2>{selectedResume.fileName}</h2>
                  <span className="upload-stamp">Uploaded on {new Date(selectedResume.uploadedAt).toLocaleString()}</span>
                </div>
                {selectedResume.atsScore != null ? (
                  <div className="score-header-group">
                    <span className="score-label">ATS Score</span>
                    <div className={`ats-big-score ${selectedResume.atsScore >= 80 ? 'good' : selectedResume.atsScore >= 60 ? 'avg' : 'bad'}`}>
                      {selectedResume.atsScore}%
                    </div>
                  </div>
                ) : (
                  <button className="btn btn-primary" onClick={() => handleAnalyze(selectedResume.id)} disabled={analyzing}>
                    <Sparkles size={16} /> {analyzing ? 'Analyzing...' : 'Run AI ATS Analysis'}
                  </button>
                )}
              </div>

              {analysis ? (
                <div className="analysis-body" style={{ marginTop: '2rem' }}>
                  <div className="analysis-section">
                    <h3>Identified Tech Skills</h3>
                    <div className="skills-badge-list" style={{ marginTop: '0.75rem' }}>
                      {analysis.skills?.map((skill, i) => (
                        <span key={i} className="badge badge-info">{skill}</span>
                      ))}
                    </div>
                  </div>

                  <div className="analysis-split-section">
                    <div className="card strength-card">
                      <h4 style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: 'var(--accent-green)' }}>
                        <CheckCircle size={18} /> Key Strengths
                      </h4>
                      <ul className="analysis-list" style={{ marginTop: '0.75rem' }}>
                        {analysis.strengths?.map((str, i) => (
                          <li key={i}>{str}</li>
                        ))}
                      </ul>
                    </div>
                    <div className="card weakness-card">
                      <h4 style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: 'var(--accent-red)' }}>
                        <AlertTriangle size={18} /> Areas for Improvement
                      </h4>
                      <ul className="analysis-list" style={{ marginTop: '0.75rem' }}>
                        {analysis.weaknesses?.map((weak, i) => (
                          <li key={i}>{weak}</li>
                        ))}
                      </ul>
                    </div>
                  </div>

                  <div className="analysis-section" style={{ marginTop: '1.5rem' }}>
                    <h3>ATS Optimization Recommendations</h3>
                    <ul className="analysis-list" style={{ marginTop: '0.75rem' }}>
                      {analysis.recommendations?.map((rec, i) => (
                        <li key={i} className="rec-list-item">{rec}</li>
                      ))}
                    </ul>
                  </div>

                  {analysis.missingSkills && analysis.missingSkills.length > 0 && (
                    <div className="analysis-section" style={{ marginTop: '1.5rem' }}>
                      <h3>Missing Keywords / Skills</h3>
                      <div className="skills-badge-list" style={{ marginTop: '0.75rem' }}>
                        {analysis.missingSkills.map((skill, i) => (
                          <span key={i} className="badge badge-danger">{skill}</span>
                        ))}
                      </div>
                    </div>
                  )}
                </div>
              ) : (
                <div className="no-analysis-placeholder" style={{ marginTop: '3rem', textAlign: 'center' }}>
                  <Award size={48} style={{ color: 'var(--text-muted)', marginBottom: '1rem', opacity: 0.5 }} />
                  <p style={{ color: 'var(--text-secondary)' }}>AI ATS scan has not been executed for this resume yet.</p>
                  <button className="btn btn-outline" style={{ marginTop: '1.25rem' }} onClick={() => handleAnalyze(selectedResume.id)} disabled={analyzing}>
                    <Sparkles size={16} /> Run Analysis Now
                  </button>
                </div>
              )}
            </div>
          ) : (
            <div className="card empty-panel-card" style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', height: '100%', minHeight: '350px', color: 'var(--text-muted)' }}>
              <FileText size={48} style={{ marginBottom: '1rem', opacity: 0.3 }} />
              <p style={{ fontSize: '0.9rem' }}>Select a resume from the list or upload a new file to inspect its parsing layout details.</p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default Resumes;
