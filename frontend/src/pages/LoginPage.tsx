import React, { useEffect, useState } from 'react';
import { Navigate, useSearchParams } from 'react-router-dom';
import {
  AlertTriangle,
  CheckCircle2,
  GraduationCap,
  ShieldCheck,
  UserCheck,
} from 'lucide-react';
import { API_BASE_URL, apiFetch } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { AuthStatusResponse } from '../types/erp';

const ERROR_MESSAGES: Record<string, string> = {
  UNREGISTERED_EMAIL:
    'Your Google account is not registered in Academic ERP. Please contact the Admin to provision your email and role.',
  ACCOUNT_DISABLED:
    'Your Academic ERP account has been deactivated by an administrator.',
  EMAIL_NOT_VERIFIED:
    'Your Google account email is not verified. Please verify it with Google before signing in.',
  FACULTY_PROFILE_MISSING:
    'Your FACULTY login is missing a linked Employee profile in the database.',
  EMAIL_MISSING:
    'Google OAuth did not return an email address for your account.',
  OAUTH_FAILED:
    'Google sign-in could not be completed. Please try again or choose an authorized account.',
};

export const LoginPage: React.FC = () => {
  const { user, loading } = useAuth();
  const [searchParams] = useSearchParams();
  const [authStatus, setAuthStatus] = useState<AuthStatusResponse | null>(null);

  const errorCode = searchParams.get('error');
  const errorEmail = searchParams.get('email');
  const errorDetail = searchParams.get('message');

  useEffect(() => {
    apiFetch<AuthStatusResponse>('/api/auth/status')
      .then(setAuthStatus)
      .catch(() => setAuthStatus(null));
  }, []);

  if (!loading && user) {
    return <Navigate to={user.role === 'ADMIN' ? '/admin' : '/faculty/timetable'} replace />;
  }

  const handleGoogleLogin = () => {
    window.location.href = `${API_BASE_URL}/oauth2/authorization/google`;
  };

  return (
    <div className="login-page">
      <div className="login-shell">
        <section className="login-hero">
          <div className="hero-badge">
            <GraduationCap size={20} />
            <span>CSE513B · Enterprise Software Development</span>
          </div>
          <h1>Academic ERP</h1>
          <p className="hero-lead">
            Problem Statement <strong>3.4 — Faculty Display TimeTable</strong> with Google OAuth 2.0
            Authentication and Role-Based Access Control (RBAC).
          </p>

          <div className="hero-features">
            <div className="feature-item">
              <UserCheck size={18} />
              <div>
                <strong>Faculty Portal (Normal User)</strong>
                <p>
                  Displays personal teaching timetable with course codes, specialisations, rooms,
                  buildings, and enrolled student rosters per course.
                </p>
              </div>
            </div>
            <div className="feature-item">
              <ShieldCheck size={18} />
              <div>
                <strong>Admin Governance Console</strong>
                <p>
                  Inspects all faculty timetables, manages room schedules with live clash detection,
                  enrolls students within capacity, and controls OAuth RBAC roles.
                </p>
              </div>
            </div>
          </div>
        </section>

        <section className="login-card">
          <h2>Sign in to Academic ERP</h2>
          <p className="muted-text">
            Use your authorized Google account. Separate emails enforce{' '}
            <code>ADMIN</code> and <code>FACULTY</code> roles.
          </p>

          {errorCode && (
            <div className="alert alert-error" role="alert">
              <AlertTriangle size={18} />
              <div>
                <strong>Authentication Denied ({errorCode})</strong>
                <div>
                  {ERROR_MESSAGES[errorCode] || errorDetail || 'Unable to sign in.'}
                  {errorEmail ? (
                    <div className="error-email">
                      Attempted email: <code>{errorEmail}</code>
                    </div>
                  ) : null}
                </div>
              </div>
            </div>
          )}

          {authStatus && !authStatus.oauthConfigured && (
            <div className="alert alert-warning">
              <AlertTriangle size={18} />
              <div>
                <strong>Google OAuth Credentials Pending</strong>
                <div>
                  Set <code>GOOGLE_CLIENT_ID</code> and <code>GOOGLE_CLIENT_SECRET</code> in your
                  backend environment (<code>.env</code>) and restart Spring Boot before signing in.
                </div>
              </div>
            </div>
          )}

          {authStatus && authStatus.oauthConfigured && (
            <div className="alert alert-success">
              <CheckCircle2 size={18} />
              <div>
                <strong>Google OAuth 2.0 Ready</strong>
                <div>Account picker will prompt so you can choose Admin or Faculty login.</div>
              </div>
            </div>
          )}

          <button
            type="button"
            className="google-btn"
            onClick={handleGoogleLogin}
            disabled={authStatus !== null && !authStatus.oauthConfigured}
          >
            <svg width="18" height="18" viewBox="0 0 24 24" aria-hidden="true">
              <path
                fill="#4285F4"
                d="M23.745 12.27c0-.7-.06-1.4-.19-2.07H12v4.51h6.6c-.29 1.52-1.14 2.82-2.4 3.68v3.05h3.88c2.27-2.09 3.665-5.17 3.665-9.17Z"
              />
              <path
                fill="#34A853"
                d="M12 24c3.24 0 5.95-1.08 7.93-2.91l-3.88-3.05c-1.08.72-2.45 1.16-4.05 1.16-3.12 0-5.77-2.11-6.72-4.96H1.29v3.14C3.26 21.3 7.31 24 12 24Z"
              />
              <path
                fill="#FBBC05"
                d="M5.28 14.24c-.24-.72-.38-1.49-.38-2.24s.14-1.52.38-2.24V6.62H1.29C.47 8.24 0 10.06 0 12s.47 3.76 1.29 5.38l3.99-3.14Z"
              />
              <path
                fill="#EA4335"
                d="M12 4.75c1.77 0 3.35.61 4.6 1.8l3.42-3.42C17.95 1.19 15.24 0 12 0 7.31 0 3.26 2.7 1.29 6.62l3.99 3.14c.95-2.85 3.6-4.96 6.72-4.96Z"
              />
            </svg>
            <span>Continue with Google</span>
          </button>

          <div className="seeded-accounts-box">
            <div className="seeded-title">Configured Demo Accounts (RBAC)</div>
            <div className="seeded-row">
              <span className="role-chip role-admin">ADMIN</span>
              <code>pcaps.personal@gmail.com</code>
            </div>
            <div className="seeded-row">
              <span className="role-chip role-faculty">FACULTY</span>
              <code>praful0124@gmail.com</code>
            </div>
          </div>
        </section>
      </div>
    </div>
  );
};
