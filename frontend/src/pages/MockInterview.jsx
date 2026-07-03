import { API_BASE_URL } from '../config';
import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { Sparkles, Mic, MicOff, CheckCircle2, ChevronRight, Calendar } from 'lucide-react';
import './MockInterview.css';

export const MockInterview = () => {
  const { getAuthHeader, logout } = useAuth();
  
  const [resumes, setResumes] = useState([]);
  const [jobs, setJobs] = useState([]);
  const [selectedResumeId, setSelectedResumeId] = useState('');
  const [selectedJobId, setSelectedJobId] = useState('');
  
  const [session, setSession] = useState(null);
  const [questions, setQuestions] = useState([]);
  const [currentIdx, setCurrentIdx] = useState(0);
  const [answer, setAnswer] = useState('');
  
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [isListening, setIsListening] = useState(false);
  const [error, setError] = useState('');
  
  const [history, setHistory] = useState([]);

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

      const resHistory = await fetch(`${API_BASE_URL}/api/interviews/history`, { headers: getAuthHeader() });
      if (resHistory.ok) {
        const data = await resHistory.json();
        setHistory(data);
      }
    } catch (err) {
      console.error(err);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  const handleStartInterview = async () => {
    if (!selectedResumeId || !selectedJobId) {
      return setError('Please select both a resume and a job description');
    }

    setLoading(true);
    setError('');
    setSession(null);
    setQuestions([]);
    setCurrentIdx(0);
    setAnswer('');

    try {
      const response = await fetch(`${API_BASE_URL}/api/interviews/generate`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', ...getAuthHeader() },
        body: JSON.stringify({ resumeId: selectedResumeId, jobId: selectedJobId })
      });

      const sessionData = await handleFetchResponse(response);

      const resQuestions = await fetch(`http://localhost:8080/api/interviews/${sessionData.id}/questions`, {
        headers: getAuthHeader()
      });

      const questionsData = await handleFetchResponse(resQuestions);
      setSession(sessionData);
      setQuestions(questionsData);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleSpeechInput = () => {
    const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SpeechRecognition) {
      return alert("Your browser doesn't support Speech Recognition. Please try Chrome.");
    }

    if (isListening) {
      setIsListening(false);
      return;
    }

    const recognition = new SpeechRecognition();
    recognition.continuous = false;
    recognition.interimResults = false;
    recognition.lang = 'en-US';

    recognition.onstart = () => setIsListening(true);
    recognition.onend = () => setIsListening(false);
    recognition.onerror = () => setIsListening(false);

    recognition.onresult = (event) => {
      const speechToText = event.results[0][0].transcript;
      setAnswer((prev) => (prev ? prev + ' ' + speechToText : speechToText));
    };

    recognition.start();
  };

  const handleSubmitAnswer = async () => {
    if (!answer.trim()) return alert("Answer cannot be empty");

    setSubmitting(true);
    try {
      const activeQ = questions[currentIdx];
      const response = await fetch(`${API_BASE_URL}/api/interviews/submit-answer`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', ...getAuthHeader() },
        body: JSON.stringify({ questionId: activeQ.id, answerText: answer })
      });

      const updatedQuestion = await handleFetchResponse(response);

      const updatedQuestions = [...questions];
      updatedQuestions[currentIdx] = updatedQuestion;
      setQuestions(updatedQuestions);

      setAnswer('');

      if (currentIdx + 1 < questions.length) {
        setCurrentIdx(currentIdx + 1);
      } else {
        const resComplete = await fetch(`http://localhost:8080/api/interviews/${session.id}/complete`, {
          method: 'POST',
          headers: getAuthHeader()
        });
        const completedSession = await handleFetchResponse(resComplete);
        setSession(completedSession);
        fetchData();
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  };

  const selectPastSession = async (pastSession) => {
    setLoading(true);
    setError('');
    try {
      const resQuestions = await fetch(`http://localhost:8080/api/interviews/${pastSession.id}/questions`, {
        headers: getAuthHeader()
      });
      const data = await handleFetchResponse(resQuestions);
      setSession(pastSession);
      setQuestions(data);
      setCurrentIdx(data.length);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="mock-interview-container fade-in">
      <div className="page-header" style={{ marginBottom: '2rem' }}>
        <h1>AI Mock Interview Engine</h1>
        <p>Conduct mock interviews matching specific resumes and job criteria, receiving reviews on correctness and grammar.</p>
      </div>

      {error && <div className="auth-error-msg">{error}</div>}

      {!session && !loading && (
        <div className="mock-setup-layout">
          <div className="card setup-card">
            <h3>Configure Mock Session</h3>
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
                <label className="form-label">Target Job Specification</label>
                <select className="form-input" value={selectedJobId} onChange={(e) => setSelectedJobId(e.target.value)}>
                  <option value="" disabled>-- Choose Job Listing --</option>
                  {jobs.map((job) => (
                    <option key={job.id} value={job.id}>{job.title} {job.company ? `at ${job.company}` : ''}</option>
                  ))}
                </select>
              </div>

              <button className="btn btn-primary" style={{ width: '100%', marginTop: '0.75rem' }} onClick={handleStartInterview} disabled={resumes.length === 0 || jobs.length === 0}>
                <Sparkles size={18} /> Generate Questions & Start
              </button>
            </div>
          </div>

          <div className="card history-card">
            <h3>Practice History</h3>
            {history.length === 0 ? (
              <p style={{ marginTop: '1rem', color: 'var(--text-muted)', fontSize: '0.9rem', textAlign: 'center' }}>No sessions found.</p>
            ) : (
              <div className="history-list" style={{ marginTop: '1rem' }}>
                {history.map((h) => (
                  <div key={h.id} className="history-list-item" onClick={() => selectPastSession(h)}>
                    <div className="h-left">
                      <Calendar size={18} style={{ color: 'var(--text-muted)' }} />
                      <div className="h-details">
                        <h4>{h.jobDescription?.title || 'Software Mock'}</h4>
                        <span>{new Date(h.conductedAt).toLocaleDateString()}</span>
                      </div>
                    </div>
                    <div className="h-right">
                      {h.overallScore != null && (
                        <div className={`score-badge ${h.overallScore >= 80 ? 'good' : h.overallScore >= 60 ? 'avg' : 'bad'}`}>
                          {h.overallScore / 10.0}/10
                        </div>
                      )}
                      <ChevronRight size={18} style={{ color: 'var(--text-muted)' }} />
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      )}

      {loading && (
        <div className="card loading-session-card" style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', minHeight: '350px', textAlign: 'center' }}>
          <Sparkles size={48} className="sparkles-loading-icon" />
          <h2 style={{ marginTop: '1.5rem' }}>Structuring Mock Interview Session</h2>
          <p style={{ marginTop: '0.5rem', color: 'var(--text-secondary)' }}>Gemini is analyzing your skills and building behavioral questions...</p>
        </div>
      )}

      {session && questions.length > 0 && currentIdx < questions.length && (
        <div className="interview-flow-layout fade-in">
          <div className="card active-question-card">
            <div className="question-header">
              <span className="badge badge-info">{questions[currentIdx].category}</span>
              <span className="question-index">Question {currentIdx + 1} of {questions.length}</span>
            </div>
            <h2 className="question-prompt" style={{ marginTop: '1.25rem', marginBottom: '2rem' }}>
              {questions[currentIdx].questionText}
            </h2>

            <div className="form-group" style={{ position: 'relative' }}>
              <label className="form-label">Your Response</label>
              <textarea 
                className="form-input" 
                rows="6" 
                placeholder="Type your response here. Try to use structured details." 
                value={answer}
                onChange={(e) => setAnswer(e.target.value)}
                disabled={submitting}
              />
              <button 
                type="button" 
                className={`speech-btn btn ${isListening ? 'listening' : ''}`} 
                onClick={handleSpeechInput}
                disabled={submitting}
                title={isListening ? 'Stop listening' : 'Start Speech to Text'}
              >
                {isListening ? <MicOff size={20} /> : <Mic size={20} />}
              </button>
            </div>

            <div style={{ display: 'flex', gap: '1rem', justifyContent: 'flex-end', marginTop: '1.5rem' }}>
              <button className="btn btn-secondary" onClick={() => setSession(null)}>
                Cancel Mock
              </button>
              <button className="btn btn-primary" onClick={handleSubmitAnswer} disabled={submitting || !answer.trim()}>
                {submitting ? 'Analyzing Response...' : <><CheckCircle2 size={18} /> Submit Response</>}
              </button>
            </div>
          </div>
        </div>
      )}

      {session && session.overallScore != null && currentIdx >= questions.length && (
        <div className="scorecard-container fade-in">
          <div className="card summary-header-card" style={{ marginBottom: '1.5rem' }}>
            <div className="score-summary-main">
              <div>
                <h2>Interview Scorecard</h2>
                <p style={{ color: 'var(--text-secondary)', marginTop: '0.25rem' }}>Here is your evaluation profile.</p>
              </div>
              <div className="score-radial-group">
                <span className="score-label">Overall Score</span>
                <div className={`score-radial ${session.overallScore >= 80 ? 'good' : session.overallScore >= 60 ? 'avg' : 'bad'}`}>
                  {session.overallScore / 10.0}<span className="max">/10</span>
                </div>
              </div>
            </div>
            <div className="overall-feedback-box" style={{ marginTop: '1.5rem', padding: '1rem', backgroundColor: 'var(--bg-nav)', borderRadius: 'var(--radius-md)' }}>
              <p style={{ fontSize: '0.9rem', color: 'var(--text-primary)' }}><strong>AI Summary: </strong>{session.evaluationJson}</p>
            </div>
            <button className="btn btn-secondary" style={{ marginTop: '1.5rem' }} onClick={() => setSession(null)}>
              Back to Setup Screen
            </button>
          </div>

          <h3 style={{ marginBottom: '1rem', marginTop: '2rem' }}>Detailed Question Review</h3>
          <div className="questions-evaluation-list">
            {questions.map((q, idx) => (
              <div key={q.id} className="card evaluation-item-card" style={{ marginBottom: '1rem' }}>
                <div className="eval-item-header">
                  <span className="badge badge-info">{q.category}</span>
                  <div className="eval-score-badge">Score: {q.score}/10</div>
                </div>
                <h4 style={{ marginTop: '0.75rem', fontSize: '1.05rem' }}>Q{idx + 1}: {q.questionText}</h4>
                <div className="eval-sub-box answer-box" style={{ marginTop: '1rem' }}>
                  <h5>Your Answer</h5>
                  <p>{q.userAnswer}</p>
                </div>
                <div className="eval-sub-box feedback-box" style={{ marginTop: '0.75rem' }}>
                  <h5>AI Review & Tips</h5>
                  <p>{q.feedback}</p>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
};

export default MockInterview;
