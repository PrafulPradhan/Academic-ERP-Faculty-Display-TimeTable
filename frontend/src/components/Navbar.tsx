import React from 'react';
import { GraduationCap, LogOut, ShieldCheck, UserCheck } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export const Navbar: React.FC = () => {
  const { user, logout } = useAuth();

  if (!user) return null;

  return (
    <header className="erp-navbar">
      <div className="erp-navbar-left">
        <div className="brand-badge">
          <GraduationCap size={20} />
        </div>
        <div>
          <div className="brand-title">IIITB Academic ERP</div>
          <div className="brand-subtitle">3.4 Faculty Display TimeTable</div>
        </div>
      </div>

      <div className="erp-navbar-right">
        <div className="user-pill">
          <div className="user-pill-text">
            <span className="user-pill-name">{user.fullName}</span>
            <span className="user-pill-email">
              {user.email}
              {user.departmentName ? ` · ${user.departmentName}` : ''}
            </span>
          </div>
          <span className={`role-chip ${user.role === 'ADMIN' ? 'role-admin' : 'role-faculty'}`}>
            {user.role === 'ADMIN' ? <ShieldCheck size={14} /> : <UserCheck size={14} />}
            {user.role}
          </span>
        </div>
        <button type="button" className="btn btn-outline btn-sm" onClick={logout}>
          <LogOut size={15} />
          Sign Out
        </button>
      </div>
    </header>
  );
};
