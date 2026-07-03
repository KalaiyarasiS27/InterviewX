import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { Link } from 'react-router-dom';
import { 
  FileText, 
  Briefcase, 
  MessageSquare, 
  Code2, 
  Compass, 
  Flame, 
  TrendingUp 
} from 'lucide-react';
import { API_BASE_URL } from '../config';
import './Dashboard.css';

export const Dashboard = () => {
  const { user, getAuthHeader, logout } = useAuth();
  const [stats, setStats] = useState({
    latestAtsScore: 0,
    avgInterviewScore: 0.0,
    codingSolvedCount: 0,
    streakCount: 0
  });

  useEffect(() => {
    const fetchStats = async () => {
      try {
        const response = await fetch(`${API_BASE_URL}/api/dashboard/stats`, {
          headers: getAuthHeader()
        });
        if (response.status === 401 || response.status === 403) {
          logout();
          return;
        }
        if (response.ok) {
          const data = await response.json();
          setStats(data);
        }
      } catch (err) {
        console.error("Failed to fetch dashboard stats", err);
      }
    };
    fetchStats();
  }, []);

  return (
    <div className="dashboard-container fade-in">
      <header className="dashboard-header">
        <div className="welcome-section">
          <h1>Hello, {user?.name || 'Developer'}!</h1>
          <p>Here is your interview readiness snapshot for today.</p>
        </div>
        <div className="streak-badge card">
          <Flame size={24} className="streak-icon" />
          <div className="streak-details">
            <span className="streak-count">{stats.streakCount} Days</span>
            <span className="streak-label">Coding Streak</span>
          </div>
        </div>
      </header>

      {/* Overview Stat Grid */}
      <section className="stats-grid">
        <div className="stat-card card">
          <div className="stat-header">
            <span className="stat-label">Resume ATS Score</span>
            <FileText size={20} style={{ color: 'var(--primary)' }} />
          </div>
          <div className="stat-value">{stats.latestAtsScore}%</div>
          <p className="stat-desc">Identified skills extracted</p>
        </div>

        <div className="stat-card card">
          <div className="stat-header">
            <span className="stat-label">Avg. Interview Score</span>
            <MessageSquare size={20} style={{ color: 'var(--secondary)' }} />
          </div>
          <div className="stat-value">{stats.avgInterviewScore}<span className="max-value">/10</span></div>
          <p className="stat-desc">Based on mock session evaluations</p>
        </div>

        <div className="stat-card card">
          <div className="stat-header">
            <span className="stat-label">DSA Solved Rate</span>
            <Code2 size={20} style={{ color: 'var(--accent-teal)' }} />
          </div>
          <div className="stat-value">{stats.codingSolvedCount}<span className="max-value">/150</span></div>
          <p className="stat-desc">Problems compiled and solved</p>
        </div>

        <div className="stat-card card">
          <div className="stat-header">
            <span className="stat-label">Roadmap Status</span>
            <Compass size={20} style={{ color: 'var(--accent-amber)' }} />
          </div>
          <div className="stat-value">{stats.latestAtsScore > 0 ? 'Active' : 'Not Started'}</div>
          <p className="stat-desc">Weekly study goals progress</p>
        </div>
      </section>

      {/* Main Panel Division */}
      <div className="dashboard-layout-main">
        {/* Quick Launch Section */}
        <section className="dashboard-left card">
          <h3>Preparation Shortcuts</h3>
          <p style={{ marginBottom: '1.5rem', fontSize: '0.9rem', color: 'var(--text-secondary)' }}>Jump straight into your placement prep pipeline.</p>
          <div className="shortcuts-grid">
            <Link to="/resumes" className="shortcut-item">
              <div className="shortcut-icon icon-blue"><FileText size={20} /></div>
              <div className="shortcut-info">
                <h4>Upload & Analyze Resume</h4>
                <span>Check ATS keywords</span>
              </div>
            </Link>

            <Link to="/job-match" className="shortcut-item">
              <div className="shortcut-icon icon-purple"><Briefcase size={20} /></div>
              <div className="shortcut-info">
                <h4>Job Matching & Gaps</h4>
                <span>Compare resume against a JD</span>
              </div>
            </Link>

            <Link to="/mock-interview" className="shortcut-item">
              <div className="shortcut-icon icon-teal"><MessageSquare size={20} /></div>
              <div className="shortcut-info">
                <h4>Mock Interview</h4>
                <span>Interactive AI-led session</span>
              </div>
            </Link>

            <Link to="/coding-tracker" className="shortcut-item">
              <div className="shortcut-icon icon-orange"><Code2 size={20} /></div>
              <div className="shortcut-info">
                <h4>DSA Practice</h4>
                <span>Solve & track challenges</span>
              </div>
            </Link>
          </div>
        </section>

        {/* Analytics Card Placeholder */}
        <section className="dashboard-right card">
          <h3>Preparation Insights</h3>
          <p style={{ marginBottom: '1rem', fontSize: '0.9rem', color: 'var(--text-secondary)' }}>Overall progress trends over the last 15 days.</p>
          <div className="analytics-placeholder">
            <TrendingUp size={48} className="analytics-placeholder-icon" />
            <p>Your performance dashboard analytics will generate automatically as you submit mock answers and code logs.</p>
          </div>
        </section>
      </div>
    </div>
  );
};

export default Dashboard;
