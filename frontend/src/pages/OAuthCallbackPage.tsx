import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export const OAuthCallbackPage: React.FC = () => {
  const { loginWithToken } = useAuth();
  const navigate = useNavigate();
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const hash = window.location.hash;
    const params = new URLSearchParams(hash.startsWith('#') ? hash.slice(1) : hash);
    const token = params.get('token');

    if (!token) {
      navigate('/login?error=OAUTH_FAILED&message=Missing+authentication+token', { replace: true });
      return;
    }

    let cancelled = false;
    loginWithToken(token)
      .then((profile) => {
        if (cancelled) return;
        const target = profile.role === 'ADMIN' ? '/admin' : '/faculty/timetable';
        navigate(target, { replace: true });
      })
      .catch(() => {
        if (!cancelled) {
          setError('Session verification failed. Returning to login...');
          setTimeout(() => navigate('/login?error=OAUTH_FAILED', { replace: true }), 1200);
        }
      });

    return () => {
      cancelled = true;
    };
  }, [loginWithToken, navigate]);

  return (
    <div className="full-center">
      <div className="spinner" />
      <p className="muted-text">{error || 'Completing Google sign-in...'}</p>
    </div>
  );
};
