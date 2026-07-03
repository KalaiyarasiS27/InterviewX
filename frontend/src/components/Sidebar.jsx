import React from 'react';
import { NavLink } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { 
  LayoutDashboard, 
  FileText, 
  Briefcase, 
  MessageSquareCode, 
  Code2, 
  Map, 
  User, 
  LogOut 
} from 'lucide-react';
import './Sidebar.css';

export const Sidebar = () => {
  const { user, logout } = useAuth();

  if (!user) return null;

  return (
    <aside className="sidebar">
      <div className="sidebar-brand">
        <div className="brand-icon">IX</div>
        <div className="brand-details">
          <h2>InterviewX</h2>
          <span>AI Architect v1.0</span>
        </div>
      </div>

      <nav className="sidebar-menu">
        <NavLink to="/dashboard" className={({ isActive }) => `menu-item ${isActive ? 'active' : ''}`}>
          <LayoutDashboard size={20} />
          <span>Dashboard</span>
        </NavLink>
        <NavLink to="/resumes" className={({ isActive }) => `menu-item ${isActive ? 'active' : ''}`}>
          <FileText size={20} />
          <span>Resume Center</span>
        </NavLink>
        <NavLink to="/job-match" className={({ isActive }) => `menu-item ${isActive ? 'active' : ''}`}>
          <Briefcase size={20} />
          <span>Job & Skill Gap</span>
        </NavLink>
        <NavLink to="/mock-interview" className={({ isActive }) => `menu-item ${isActive ? 'active' : ''}`}>
          <MessageSquareCode size={20} />
          <span>Mock Interviews</span>
        </NavLink>
        <NavLink to="/coding-tracker" className={({ isActive }) => `menu-item ${isActive ? 'active' : ''}`}>
          <Code2 size={20} />
          <span>Coding Tracker</span>
        </NavLink>
        <NavLink to="/roadmap" className={({ isActive }) => `menu-item ${isActive ? 'active' : ''}`}>
          <Map size={20} />
          <span>Learning Roadmap</span>
        </NavLink>
        <NavLink to="/profile" className={({ isActive }) => `menu-item ${isActive ? 'active' : ''}`}>
          <User size={20} />
          <span>My Profile</span>
        </NavLink>
      </nav>

      <div className="sidebar-footer">
        <div className="user-profile-badge">
          <div className="user-avatar">{user.name.charAt(0).toUpperCase()}</div>
          <div className="user-info">
            <span className="user-name">{user.name}</span>
            <span className="user-email">{user.email}</span>
          </div>
        </div>
        <button className="btn btn-secondary logout-btn" onClick={logout}>
          <LogOut size={16} />
          <span>Logout</span>
        </button>
      </div>
    </aside>
  );
};

export default Sidebar;
