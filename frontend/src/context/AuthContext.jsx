import React, { createContext, useContext, useState, useEffect } from 'react';
import { apiLogin, apiLogout, apiRefreshToken, apiGetMe } from '../api/client';

const AuthContext = createContext(null);

/**
 * The Six Approved Roles in NIYOJANA (strictly aligned with backend UserRole enum):
 * 1. SUPER_ADMIN
 * 2. INSTITUTION_ADMIN
 * 3. TEACHER
 * 4. STUDENT
 * 5. TRANSPORT_COORDINATOR
 * 6. DRIVER
 */
export const ROLES = {
  SUPER_ADMIN: {
    key: 'SUPER_ADMIN',
    label: 'Super Administrator',
    badge: 'badge-burgundy',
    description: 'System-wide governance, cross-institutional oversight, and core engine configuration.',
  },
  INSTITUTION_ADMIN: {
    key: 'INSTITUTION_ADMIN',
    label: 'Institution Administrator',
    badge: 'badge-brass',
    description: 'Academic institution authority managing departments, semester schedules, and fleet policies.',
  },
  TEACHER: {
    key: 'TEACHER',
    label: 'Teacher',
    badge: 'badge-info',
    description: 'Faculty member viewing assigned timetable slots, curriculum loads, and scheduling constraints.',
  },
  STUDENT: {
    key: 'STUDENT',
    label: 'Student',
    badge: 'badge-neutral',
    description: 'Enrolled student reading class timetables, checking transit schedules, and maintaining personal calendar.',
  },
  TRANSPORT_COORDINATOR: {
    key: 'TRANSPORT_COORDINATOR',
    label: 'Transport Coordinator',
    badge: 'badge-warning',
    description: 'Manages bus fleet vehicles, routes, stop timings, and driver duty schedules.',
  },
  DRIVER: {
    key: 'DRIVER',
    label: 'Driver',
    badge: 'badge-success',
    description: 'Transport fleet driver viewing assigned vehicle route, stop sequences, and departure schedules.',
  },
};

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [accessToken, setAccessToken] = useState(null);
  const [targetInstitutionId, setTargetInstitutionId] = useState(null);
  const [authView, setAuthView] = useState('login'); // 'login' | 'signup' | 'forgot' | 'reset'
  const [isInitializing, setIsInitializing] = useState(true);

  // Attempt silent refresh on initial mount using HTTP-only cookie
  useEffect(() => {
    async function initSession() {
      try {
        const data = await apiRefreshToken();
        if (data?.accessToken) {
          setAccessToken(data.accessToken);
          try {
            const profile = await apiGetMe(data.accessToken);
            if (profile) {
              const userObj = {
                id: profile.userId,
                username: profile.username,
                email: profile.email,
                role: profile.role,
                institutionId: profile.institutionId,
              };
              setUser(userObj);
              if (profile.role === 'SUPER_ADMIN') {
                setTargetInstitutionId(null);
              } else {
                setTargetInstitutionId(profile.institutionId);
              }
            }
          } catch (profileErr) {
            console.warn('Could not fetch user profile after refresh', profileErr);
          }
        }
      } catch (e) {
        // Silent refresh failure is normal for first-time visitors / unauthenticated sessions
      } finally {
        setIsInitializing(false);
      }
    }
    initSession();
  }, []);

  // Real backend authentication only
  const login = async (usernameOrEmail, password) => {
    const data = await apiLogin({ usernameOrEmail, password });
    if (data?.accessToken) {
      const userObj = data.user || {
        id: data.userId,
        username: data.username,
        email: data.email,
        fullName: data.fullName,
        role: data.role,
        institutionId: data.institutionId,
        mustChangePassword: data.mustChangePassword,
      };
      setAccessToken(data.accessToken);
      setUser(userObj);
      if (userObj.role === 'SUPER_ADMIN') {
        setTargetInstitutionId(null); // Defaults to GLOBAL mode
      } else {
        setTargetInstitutionId(userObj.institutionId);
      }
      return userObj;
    }
    throw new Error('Invalid response structure received from authentication server');
  };

  const logout = async () => {
    try {
      await apiLogout(accessToken);
    } finally {
      setUser(null);
      setAccessToken(null);
      setTargetInstitutionId(null);
      setAuthView('login');
    }
  };

  // Active role strictly reflects authenticated user's role
  const activeRole = user?.role || null;

  return (
    <AuthContext.Provider
      value={{
        user,
        accessToken,
        activeRole,
        targetInstitutionId,
        setTargetInstitutionId,
        isAuthenticated: !!user,
        authView,
        setAuthView,
        login,
        logout,
        isInitializing,
        rolesMetadata: ROLES,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}
