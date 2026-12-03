import React, { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { api } from '../api';

const AccountContext = createContext(null);
export const useAccount = () => useContext(AccountContext);

export function AccountProvider({ children }) {
  const [account, setAccount] = useState(null);
  const [history, setHistory] = useState([]);
  const [accountLoading, setAccountLoading] = useState(true);
  const [historyError, setHistoryError] = useState('');

  const refreshHistory = useCallback(async () => {
    try {
      const { data } = await api.get('/api/history');
      setHistory(data);
      setHistoryError('');
    } catch (error) {
      if (error.response?.status === 401) setHistory([]);
      else setHistoryError('Could not load saved searches.');
    }
  }, []);

  useEffect(() => {
    let active = true;
    api.get('/api/auth/me')
      .then(({ data }) => { if (active) setAccount(data); })
      .catch(() => { if (active) setAccount(null); })
      .finally(() => { if (active) setAccountLoading(false); });
    return () => { active = false; };
  }, []);

  useEffect(() => {
    if (account) refreshHistory();
    else setHistory([]);
  }, [account, refreshHistory]);

  const signIn = useCallback(async (path, payload) => {
    const { data } = await api.post(`/api/auth/${path}`, payload);
    setAccount(data);
    setHistoryError('');
    return data;
  }, []);

  const signOut = useCallback(async () => {
    try { await api.post('/api/auth/logout'); } finally {
      setAccount(null);
      setHistory([]);
    }
  }, []);

  const saveSearch = useCallback(async (search) => {
    if (!account) return null;
    try {
      const { data } = await api.post('/api/history', search);
      setHistory(current => [data, ...current.filter(item => item.id !== data.id)]);
      setHistoryError('');
      return data;
    } catch {
      setHistoryError('This search finished, but could not be saved to your history.');
      return null;
    }
  }, [account]);

  const deleteSearch = useCallback(async (id) => {
    await api.delete(`/api/history/${id}`);
    setHistory(current => current.filter(item => item.id !== id));
  }, []);

  const loadSearch = useCallback(async (id) => {
    const { data } = await api.get(`/api/history/${id}`);
    return data;
  }, []);

  return (
    <AccountContext.Provider value={{ account, history, accountLoading, historyError, signIn, signOut, saveSearch, deleteSearch, loadSearch, refreshHistory }}>
      {children}
    </AccountContext.Provider>
  );
}
