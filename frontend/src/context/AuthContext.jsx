import React, { createContext, useContext, useState, useEffect } from 'react';
import { apiLogin, apiLogout, apiRefreshToken } from '../api/client';

const AuthContext = createContext(null);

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
  DEPARTMENT_COORDINATOR: {
    key: 'DEPARTMENT_COORDINATOR',
    label: 'Department Coordinator',
    badge: 'badge-info',
    description: 'Manages departmental classes, subject allocations, and faculty load constraints.',
  },
  TEACHER: {
    key: 'TEACHER',
    label: 'Faculty Member',
    badge: 'badge-success',
    description: 'Views assigned timetable slots, reviews room changes, and submits personal availability constraints.',
  },
  STUDENT: {
    key: 'STUDENT',
    label: 'Student',
    badge: 'badge-neutral',
    description: 'Reads enrolled class timetables, checks transit bus schedules, and maintains personal calendar.',
  },
  TRANSPORT_STAFF: {
    key: 'TRANSPORT_STAFF',
    label: 'Transport Coordinator',
    badge: 'badge-warning',
    description: 'Manages bus fleet vehicles, drivers, route schedules, and transit stop synchronization.',
  },
};

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [accessToken, setAccessToken] = useState(null);
  const [activeRole, setActiveRole] = useState('DEPARTMENT_COORDINATOR');
  const [authView, setAuthView] = useState('login'); // 'login' | 'signup' | 'forgot' | 'reset'
  const [isInitializing, setIsInitializing] = useState(true);

  // Attempt silent refresh on initial mount
  useEffect(() => {
    async function initSession() {
      try {
        const data = await apiRefreshToken();
        if (data?.accessToken && data?.user) {
          setAccessToken(data.accessToken);
          setUser(data.user);
          setActiveRole(data.user.role || 'DEPARTMENT_COORDINATOR');
        }
      } catch (e) {
        // Silent refresh failure is normal for first-time visitors / unauthenticated sessions
      } finally {
        setIsInitializing(false);
      }
    }
    initSession();
  }, []);

  const login = async (usernameOrEmail, password) => {
    const data = await apiLogin({ usernameOrEmail, password });
    if (data?.accessToken && data?.user) {
      setAccessToken(data.accessToken);
      setUser(data.user);
      setActiveRole(data.user.role || 'DEPARTMENT_COORDINATOR');
      return data.user;
    }
    throw new Error('Invalid response structure received from authentication server');
  };

  const logout = async () => {
    try {
      await apiLogout(accessToken);
    } finally {
      setUser(null);
      setAccessToken(null);
      setAuthView('login');
    }
  };

  // Demo / Evaluation Quick Preview Mode: enables academic evaluators to switch roles on the fly
  const setDemoSession = (roleKey) => {
    const roleInfo = ROLES[roleKey] || ROLES.DEPARTMENT_COORDINATOR;
    const demoUser = {
      id: `usr_${roleKey.toLowerCase()}_demo`,
      institutionId: roleKey === 'SUPER_ADMIN' ? 'GLOBAL' : 'INST-PESU-01',
      username: `${roleKey.toLowerCase()}_demo`,
      email: `${roleKey.toLowerCase()}@niyojana.edu`,
      role: roleKey,
      fullName: `Dr. Academic Evaluator (${roleInfo.label})`,
    };
    setUser(demoUser);
    setActiveRole(roleKey);
  };

  const switchRole = (newRoleKey) => {
    if (ROLES[newRoleKey]) {
      setActiveRole(newRoleKey);
      if (user) {
        setUser({ ...user, role: newRoleKey });
      }
    }
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        accessToken,
        activeRole,
        isAuthenticated: !!user,
        authView,
        setAuthView,
        login,
        logout,
        switchRole,
        setDemoSession,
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
