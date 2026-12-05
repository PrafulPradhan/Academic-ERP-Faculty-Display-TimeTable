import React from 'react';
import { Navigate, useNavigate } from 'react-router-dom';
import { ShieldAlert } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { Role } from '../types/erp';
import { Navbar } from './Navbar';

interface ProtectedRouteProps {
  allowedRoles: Role[];
  children: React.ReactNode;
}

export const ProtectedRoute: React.FC<ProtectedRouteProps> = ({ allowedRoles, children }) => {
  const { user, loading } = useAuth();
  const navigate = useNavigate();

  if (loading) {
    return (
      <div className="full-center">
        <div className="spinner" />
        <p className="muted-text">Verifying session & RBAC permissions...</p>
      </div>
    );
  }

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  if (!allowedRoles.includes(user.role)) {
    const homeRoute = user.role === 'ADMIN' ? '/admin' : '/faculty/timetable';
    return (
      <div className="page-shell">
        <Navbar />
        <main className="page-container">
          <div className="card forbidden-card">
            <ShieldAlert size={44} className="text-danger" />
            <h2>403 — Role Access Restricted</h2>
            <p className="muted-text">
              Your authenticated Google account (<strong>{user.email}</strong>) has role{' '}
              <code>{user.role}</code>, which is not authorized for this route.
            </p>
            <button
              type="button"
              className="btn btn-primary"
              onClick={() => navigate(homeRoute, { replace: true })}
            >
              Return to My Dashboard
            </button>
          </div>
        </main>
      </div>
    );
  }

  return <>{children}</>;
};
