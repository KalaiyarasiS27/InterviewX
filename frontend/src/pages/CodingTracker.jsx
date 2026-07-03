import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { Code2, CheckCircle2, Play } from 'lucide-react';
import { API_BASE_URL } from '../config';
import './CodingTracker.css';

export const CodingTracker = () => {
  const { getAuthHeader, logout } = useAuth();
  const [problems, setProblems] = useState([]);
  const [selectedProblem, setSelectedProblem] = useState(null);
  const [code, setCode] = useState('');
  const [solvedIds, setSolvedIds] = useState(new Set());
  const [language, setLanguage] = useState('java');
  
  const [submitting, setSubmitting] = useState(false);
  const [success, setSuccess] = useState('');
  const [error, setError] = useState('');
  const [testResults, setTestResults] = useState(null);

  const getStarterCode = (prob, lang) => {
    if (!prob) return '';
    switch(lang) {
      case 'python': return prob.starterCodePython || '';
      case 'cpp': return prob.starterCodeCpp || '';
      case 'javascript': return prob.starterCodeJs || '';
      case 'java':
      default: return prob.starterCode || '';
    }
  };

  const handleLanguageChange = (e) => {
    const lang = e.target.value;
    setLanguage(lang);
    if (selectedProblem) {
      setCode(getStarterCode(selectedProblem, lang));
    }
  };

  const fetchData = async () => {
    try {
      const resProblems = await fetch(`${API_BASE_URL}/api/coding/problems`, { headers: getAuthHeader() });
      if (resProblems.status === 401 || resProblems.status === 403) {
        logout();
        return;
      }
      if (resProblems.ok) {
        const data = await resProblems.json();
        setProblems(data);
        if (data.length > 0 && !selectedProblem) {
          setSelectedProblem(data[0]);
          setCode(getStarterCode(data[0], language));
        }
      }

      const resProgress = await fetch(`${API_BASE_URL}/api/coding/progress`, { headers: getAuthHeader() });
      if (resProgress.ok) {
        const data = await resProgress.json();
        const solved = new Set(data.map((p) => p.problem.id));
        setSolvedIds(solved);
      }
    } catch (err) {
      console.error(err);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  const handleSelectProblem = (prob) => {
    setSelectedProblem(prob);
    setCode(getStarterCode(prob, language));
    setSuccess('');
    setError('');
    setTestResults(null);
  };

  const handleSubmitCode = async () => {
    if (!code.trim()) return;

    setSubmitting(true);
    setSuccess('');
    setError('');
    setTestResults(null);

    try {
      const response = await fetch(`${API_BASE_URL}/api/coding/problems/${selectedProblem.id}/submit`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', ...getAuthHeader() },
        body: JSON.stringify({ code, language })
      });

      if (response.status === 401 || response.status === 403) {
        logout();
        throw new Error('Your session has expired. Please log in again.');
      }

      const result = await response.json();

      if (!response.ok) {
        throw new Error(result.message || 'Compilation/Submission failed');
      }

      setTestResults(result);

      if (result.passed) {
        setSuccess('Code compiled and submitted successfully! All test cases passed.');
      } else {
        setError('Code evaluation failed. Review test case actual output vs expected output.');
      }
      
      fetchData();
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="coding-tracker-container fade-in">
      <div className="page-header" style={{ marginBottom: '2rem' }}>
        <h1>Coding Challenge Tracker</h1>
        <p>Solve DSA exercises inside the embedded compiler sandbox, tracking compilation rates and daily milestones.</p>
      </div>

      {success && <div className="auth-success-msg">{success}</div>}
      {error && <div className="auth-error-msg">{error}</div>}

      <div className="coding-layout-grid">
        <div className="coding-left card">
          <h3>Problems</h3>
          <div className="problems-list" style={{ marginTop: '1rem' }}>
            {problems.map((prob) => {
              const isSolved = solvedIds.has(prob.id);
              return (
                <div 
                  key={prob.id} 
                  className={`problem-item ${selectedProblem?.id === prob.id ? 'active' : ''}`}
                  onClick={() => handleSelectProblem(prob)}
                >
                  <div className="p-item-left">
                    <Code2 size={16} className="code-icon" />
                    <div className="p-item-details">
                      <h4>{prob.title}</h4>
                      <span className="p-category">{prob.category}</span>
                    </div>
                  </div>
                  <div className="p-item-right">
                    <span className={`diff-tag ${prob.difficulty.toLowerCase()}`}>{prob.difficulty}</span>
                    {isSolved && <CheckCircle2 size={16} className="solved-check" />}
                  </div>
                </div>
              );
            })}
          </div>
        </div>

        <div className="coding-right">
          {selectedProblem ? (
            <div className="card editor-card fade-in">
              <div className="editor-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem', borderBottom: '1px solid var(--border)', paddingBottom: '1rem' }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
                  <h2 style={{ margin: 0 }}>{selectedProblem.title}</h2>
                  <select 
                    value={language} 
                    onChange={handleLanguageChange} 
                    style={{
                      backgroundColor: 'var(--bg-nav)',
                      color: 'var(--text-primary)',
                      border: '1px solid var(--border)',
                      padding: '0.4rem 0.8rem',
                      borderRadius: 'var(--radius-sm)',
                      fontSize: '0.85rem',
                      cursor: 'pointer',
                      outline: 'none'
                    }}
                  >
                    <option value="java">Java</option>
                    <option value="python">Python</option>
                    <option value="cpp">C++</option>
                    <option value="javascript">JavaScript</option>
                  </select>
                </div>
                <button className="btn btn-primary run-btn" onClick={handleSubmitCode} disabled={submitting}>
                  <Play size={14} /> {submitting ? 'Compiling...' : 'Run Code'}
                </button>
              </div>

              <div className="problem-description-box" style={{ marginTop: '1rem', padding: '1rem', backgroundColor: 'var(--bg-nav)', borderRadius: 'var(--radius-sm)', fontSize: '0.9rem', border: '1px solid var(--border)' }}>
                <p style={{ whiteSpace: 'pre-line' }}>{selectedProblem.description}</p>
              </div>

              <div className="editor-textarea-wrapper" style={{ marginTop: '1.5rem', position: 'relative' }}>
                <div className="editor-line-numbers">
                  {Array.from({ length: 15 }).map((_, i) => (
                    <div key={i}>{i + 1}</div>
                  ))}
                </div>
                <textarea 
                  className="code-editor-input" 
                  value={code} 
                  onChange={(e) => setCode(e.target.value)} 
                  disabled={submitting}
                  style={{ fontFamily: 'monospace', fontSize: '0.875rem' }}
                />
              </div>

              {/* Test Cases Panel */}
              <div className="test-cases-panel" style={{ marginTop: '1.5rem', borderTop: '1px solid var(--border)', paddingTop: '1.5rem' }}>
                <h3 style={{ fontSize: '1rem', fontWeight: 600, display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '1rem' }}>
                  <span>Test Cases</span>
                </h3>
                
                <div className="test-case-io-grid" style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem', marginBottom: '1.5rem' }}>
                  <div className="io-box" style={{ padding: '0.75rem 1rem', backgroundColor: 'var(--bg-nav)', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border)' }}>
                    <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', fontWeight: 600, textTransform: 'uppercase', marginBottom: '0.25rem' }}>Sample Input</div>
                    <code style={{ fontFamily: 'monospace', fontSize: '0.85rem', color: 'var(--accent-amber)' }}>{selectedProblem.sampleInput}</code>
                  </div>
                  <div className="io-box" style={{ padding: '0.75rem 1rem', backgroundColor: 'var(--bg-nav)', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border)' }}>
                    <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', fontWeight: 600, textTransform: 'uppercase', marginBottom: '0.25rem' }}>Sample Output</div>
                    <code style={{ fontFamily: 'monospace', fontSize: '0.85rem', color: 'var(--accent-green)' }}>{selectedProblem.sampleOutput}</code>
                  </div>
                </div>

                {/* Compilation / Test Results */}
                {testResults && (
                  <div className="test-results-box" style={{ padding: '1rem', backgroundColor: '#0c0d12', borderRadius: 'var(--radius-md)', border: '1px solid var(--border)', animation: 'fadeIn 0.3s ease' }}>
                    <h4 style={{ fontSize: '0.9rem', color: testResults.passed ? 'var(--accent-green)' : 'var(--accent-red)', display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '1rem' }}>
                      {testResults.passed ? (
                        <><span>✓ All Test Cases Passed!</span></>
                      ) : (
                        <><span>✗ Test Evaluation Failed</span></>
                      )}
                    </h4>
                    
                    <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
                      {testResults.testCases?.map((tc, index) => (
                        <div key={index} style={{ padding: '0.75rem', backgroundColor: 'rgba(255,255,255,0.02)', borderRadius: 'var(--radius-sm)', borderLeft: `3px solid ${tc.passed ? 'var(--accent-green)' : 'var(--accent-red)'}` }}>
                          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem' }}>
                            <span style={{ fontWeight: 600, fontSize: '0.85rem' }}>{tc.name}</span>
                            <span style={{ 
                              fontSize: '0.7rem', 
                              fontWeight: 700, 
                              padding: '0.15rem 0.4rem', 
                              borderRadius: '4px',
                              backgroundColor: tc.passed ? 'rgba(16, 185, 129, 0.1)' : 'rgba(244, 63, 94, 0.1)',
                              color: tc.passed ? 'var(--accent-green)' : 'var(--accent-red)'
                            }}>
                              {tc.passed ? 'PASSED' : 'FAILED'}
                            </span>
                          </div>
                          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.25rem', fontSize: '0.8rem', fontFamily: 'monospace' }}>
                            <div><span style={{ color: 'var(--text-muted)' }}>Input:</span> {tc.input}</div>
                            <div><span style={{ color: 'var(--text-muted)' }}>Expected:</span> {tc.expected}</div>
                            <div><span style={{ color: 'var(--text-muted)' }}>Actual:</span> {tc.actual}</div>
                          </div>
                        </div>
                      ))}
                    </div>
                  </div>
                )}
              </div>
            </div>
          ) : (
            <div className="card empty-panel-card" style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', height: '100%', minHeight: '350px', color: 'var(--text-muted)' }}>
              <Code2 size={48} style={{ marginBottom: '1rem', opacity: 0.3 }} />
              <p>Select a DSA challenge to open the coding editor sandbox.</p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default CodingTracker;
