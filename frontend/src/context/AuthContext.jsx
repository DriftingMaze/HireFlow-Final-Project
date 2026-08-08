import { createContext, useContext, useState, useEffect } from 'react';

import { authService } from '../features/login/Service';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [token, setToken] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const storedToken = localStorage.getItem('hireflow_token');
    const storedUser = localStorage.getItem('hireflow_user');
    if (storedToken && storedUser) {
      setToken(storedToken);
      setUser(JSON.parse(storedUser));
    }
    setLoading(false);
  }, []);

  const login = async (credentials) => {
    const res = await authService.login(credentials);
    const { token, refreshToken, user } = res.data;
    localStorage.setItem('hireflow_token', token);
    localStorage.setItem('hireflow_refresh_token', refreshToken);
    localStorage.setItem('hireflow_user', JSON.stringify(user));
    setToken(token);
    setUser(user);
    return user;
  };

  const register = async (data) => {
    const res = await authService.register(data);
    const { token, refreshToken, user } = res.data;
    localStorage.setItem('hireflow_token', token);
    localStorage.setItem('hireflow_refresh_token', refreshToken);
    localStorage.setItem('hireflow_user', JSON.stringify(user));
    setToken(token);
    setUser(user);
    return user;
  };

  const logout = () => {
    const refreshToken = localStorage.getItem('hireflow_refresh_token');
    if (refreshToken) {

      authService.logoutServer(refreshToken).catch(() => {});
    }
    localStorage.removeItem('hireflow_token');
    localStorage.removeItem('hireflow_refresh_token');
    localStorage.removeItem('hireflow_user');
    setToken(null);
    setUser(null);
  };

  const updateUser = (updatedUser) => {
    const merged = { ...user, ...updatedUser };
    localStorage.setItem('hireflow_user', JSON.stringify(merged));
    setUser(merged);
  };

  return (
    <AuthContext.Provider value={{ user, token, loading, login, register, logout, updateUser }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
};
