
import React, { createContext, useContext, useState, useEffect } from 'react';
import { authApi, clearGetCache } from '../services/api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('wrampath_user');

    try {
      return saved ? JSON.parse(saved) : null;
    } catch {
      localStorage.removeItem('wrampath_user');
      return null;
    }
  });

  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const token = localStorage.getItem('wrampath_token');

    if (!token) {
      setLoading(false);
      return;
    }

    authApi
      .me()
      .then((res) => {
        setUser(res.data);
        localStorage.setItem('wrampath_user', JSON.stringify(res.data));
      })
      .catch(() => {
        clearGetCache();
        localStorage.removeItem('wrampath_token');
        localStorage.removeItem('wrampath_user');
        setUser(null);
      })
      .finally(() => setLoading(false));
  }, []);

  const loginSuccess = (authData) => {
    clearGetCache();

    localStorage.setItem('wrampath_token', authData.token);

    const userObj = {
      userId: authData.userId,
      fullName: authData.fullName,
      email: authData.email,
      role: authData.role,
    };

    localStorage.setItem('wrampath_user', JSON.stringify(userObj));
    setUser(userObj);
  };

  const logout = () => {
    clearGetCache();
    localStorage.removeItem('wrampath_token');
    localStorage.removeItem('wrampath_user');
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, loading, loginSuccess, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
