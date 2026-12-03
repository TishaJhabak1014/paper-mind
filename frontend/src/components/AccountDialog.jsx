import React, { useEffect, useRef, useState } from 'react';
import { Alert, Box, Button, Dialog, DialogActions, DialogContent, DialogTitle, Tab, Tabs, TextField, Typography } from '@mui/material';
import { useAccount } from '../context/AccountContext';

export default function AccountDialog({ open, onClose }) {
  const { signIn } = useAccount();
  const [mode, setMode] = useState('login');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [displayName, setDisplayName] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const googleButtonRef = useRef(null);
  const clientId = import.meta.env.VITE_GOOGLE_CLIENT_ID;

  useEffect(() => {
    if (!open || !clientId) return undefined;
    let attempts = 0;
    const renderGoogleButton = () => {
      const google = window.google?.accounts?.id;
      if (!google || !googleButtonRef.current) {
        attempts += 1;
        if (attempts < 30) return false;
        setError('Google sign-in did not load. Refresh the page and try again.');
        return true;
      }
      googleButtonRef.current.replaceChildren();
      google.initialize({
        client_id: clientId,
        callback: async ({ credential }) => {
          setBusy(true);
          setError('');
          try {
            await signIn('google', { credential });
            onClose();
          } catch (authError) {
            setError(authError.response?.data?.detail || authError.response?.data?.message || 'Google sign-in failed.');
          } finally {
            setBusy(false);
          }
        },
      });
      const buttonWidth = Math.min(320, googleButtonRef.current.parentElement?.clientWidth || 320);
      google.renderButton(googleButtonRef.current, { type: 'standard', theme: 'outline', size: 'large', shape: 'rectangular', text: 'continue_with', width: buttonWidth });
      return true;
    };
    if (renderGoogleButton()) return undefined;
    const interval = window.setInterval(() => {
      if (renderGoogleButton()) window.clearInterval(interval);
    }, 200);
    return () => window.clearInterval(interval);
  }, [open, clientId, signIn, onClose]);

  const submit = async (event) => {
    event.preventDefault();
    setBusy(true);
    setError('');
    try {
      await signIn(mode === 'login' ? 'login' : 'register', { email, password, displayName });
      onClose();
      setPassword('');
    } catch (authError) {
      setError(authError.response?.data?.detail || authError.response?.data?.message || 'Could not sign in. Please try again.');
    } finally {
      setBusy(false);
    }
  };

  return (
    <Dialog open={open} onClose={onClose} fullWidth maxWidth="xs">
      <DialogTitle>Save your research</DialogTitle>
      <DialogContent>
        <Typography color="text.secondary" variant="body2" sx={{ mb: 2 }}>
          Search as a guest, or sign in to keep your searches and results in your history.
        </Typography>
        <Tabs value={mode} onChange={(_, value) => { setMode(value); setError(''); }} variant="fullWidth" aria-label="Account options">
          <Tab label="Sign in" value="login" />
          <Tab label="Create account" value="register" />
        </Tabs>
        <Box component="form" onSubmit={submit} sx={{ display: 'grid', gap: 1.5, pt: 2 }}>
          {mode === 'register' && <TextField label="Name (optional)" autoComplete="name" value={displayName} onChange={event => setDisplayName(event.target.value)} fullWidth />}
          <TextField label="Email" type="email" autoComplete="email" value={email} onChange={event => setEmail(event.target.value)} required fullWidth />
          <TextField label="Password" type="password" autoComplete={mode === 'login' ? 'current-password' : 'new-password'} value={password} onChange={event => setPassword(event.target.value)} inputProps={{ minLength: 8, maxLength: 72 }} required fullWidth />
          {error && <Alert severity="error">{error}</Alert>}
          <Button type="submit" variant="contained" disabled={busy} fullWidth>
            {busy ? 'Please wait…' : mode === 'login' ? 'Sign in' : 'Create account'}
          </Button>
        </Box>
        <Box sx={{ mt: 2, display: 'flex', justifyContent: 'center', minHeight: 40 }}>
          {clientId ? <div ref={googleButtonRef} /> : <Typography variant="caption" color="text.secondary" sx={{ alignSelf: 'center' }}>Google sign-in needs VITE_GOOGLE_CLIENT_ID.</Typography>}
        </Box>
      </DialogContent>
      <DialogActions sx={{ px: 3, pb: 2 }}>
        <Button onClick={onClose}>Continue as guest</Button>
      </DialogActions>
    </Dialog>
  );
}
