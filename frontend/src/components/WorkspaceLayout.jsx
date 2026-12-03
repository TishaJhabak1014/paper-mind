import React, { useCallback, useState } from 'react';
import { Outlet, useNavigate } from 'react-router-dom';
import { Box, Button, CircularProgress, IconButton, Tooltip, Typography } from '@mui/material';
import MenuIcon from '@mui/icons-material/Menu';
import ChevronLeftIcon from '@mui/icons-material/ChevronLeft';
import ChevronRightIcon from '@mui/icons-material/ChevronRight';
import AddIcon from '@mui/icons-material/Add';
import DeleteOutlineIcon from '@mui/icons-material/DeleteOutline';
import HistoryIcon from '@mui/icons-material/History';
import PersonOutlineIcon from '@mui/icons-material/PersonOutline';
import LogoutIcon from '@mui/icons-material/Logout';
import CloseIcon from '@mui/icons-material/Close';
import AccountDialog from './AccountDialog';
import { useAccount } from '../context/AccountContext';
import '../styles/components/WorkspaceLayout.css';

export default function WorkspaceLayout() {
  const { account, history, accountLoading, historyError, signOut, deleteSearch, loadSearch } = useAccount();
  const [expanded, setExpanded] = useState(() => window.innerWidth > 760);
  const [mobileOpen, setMobileOpen] = useState(false);
  const [accountDialogOpen, setAccountDialogOpen] = useState(false);
  const navigate = useNavigate();
  const closeAccountDialog = useCallback(() => setAccountDialogOpen(false), []);

  const [loadingSearchId, setLoadingSearchId] = useState(null);
  const handleSignOut = async () => {
    try {
      await signOut();
    } catch {
      // Clear the local account view even if the logout request cannot reach the API.
    } finally {
      setMobileOpen(false);
      navigate('/', { replace: true, state: null });
    }
  };

  const openSearch = async (item) => {
    setLoadingSearchId(item.id);
    try {
      const details = await loadSearch(item.id);
      const result = details.result || {};
      const graphPapers = result.Papers || [];
      const supporting = result.supporting || {};
      const opposing = result.opposing || {};
      const search = details.search;
      const graphId = search.graphId ?? result.graphId;
      if (search.graphViewType === 'OPINION') {
        navigate('/papers-opinion-graphview', { state: { papers: result, graphPapers, loading: false, graphViewType: 'OPINION', graphId, supporting, opposing, prompt: search.prompt } });
      } else {
        navigate('/papers-graphview', { state: { papers: result, graphPapers, loading: false, graphViewType: 'CITATION', graphId, prompt: search.prompt, supporting, opposing, citations: result.Citations || {}, selectedFilter: search.selectedFilter || 'ALL' } });
      }
      setMobileOpen(false);
    } catch {
      // Keep the sidebar open so the user can retry if a saved result is temporarily unavailable.
    } finally {
      setLoadingSearchId(null);
    }
  };

  const removeSearch = async (event, id) => {
    event.stopPropagation();
    try { await deleteSearch(id); } catch { /* Keep the item visible if the delete did not reach the server. */ }
  };

  return (
    <div className={`workspace-layout ${expanded ? 'sidebar-expanded' : 'sidebar-collapsed'} ${mobileOpen ? 'mobile-sidebar-open' : ''}`}>
      <aside className="workspace-sidebar" aria-label="Research history">
        <div className="workspace-sidebar-header">
          <div className="workspace-brand"><span className="workspace-brand-mark">P</span>{expanded && <strong>PaperMind</strong>}</div>
          <Tooltip title="Close menu">
            <IconButton className="sidebar-close-button" aria-label="Close menu" onClick={() => setMobileOpen(false)}>
              <CloseIcon />
            </IconButton>
          </Tooltip>
          <Tooltip title={expanded ? 'Collapse sidebar' : 'Expand sidebar'}>
            <IconButton className="sidebar-collapse-button" aria-label={expanded ? 'Collapse sidebar' : 'Expand sidebar'} onClick={() => setExpanded(value => !value)}>
              {expanded ? <ChevronLeftIcon /> : <ChevronRightIcon />}
            </IconButton>
          </Tooltip>
        </div>

        <div className="workspace-sidebar-actions">
          <Tooltip title={expanded ? '' : 'New search'}>
            <Button className="sidebar-new-search" startIcon={<AddIcon />} onClick={() => { navigate('/'); setMobileOpen(false); }}>
              {expanded ? 'New search' : ''}
            </Button>
          </Tooltip>
        </div>

        <div className="workspace-history-heading">
          {expanded ? <><HistoryIcon fontSize="small" /><span>Recent searches</span></> : <Tooltip title="Recent searches"><HistoryIcon fontSize="small" /></Tooltip>}
        </div>
        <nav className="workspace-history-list">
          {accountLoading ? <CircularProgress size={20} sx={{ m: 2 }} /> : !account ? (
            expanded && <div className="workspace-guest-note">Sign in to save searches and reopen their results on any device.</div>
          ) : history.length ? history.map(item => (
            <div className="workspace-history-row" key={item.id}>
              <button className="workspace-history-item" onClick={() => openSearch(item)} title={item.prompt} disabled={loadingSearchId === item.id}>{expanded ? item.prompt : item.prompt.slice(0, 1)}</button>
              {expanded && <Tooltip title="Remove from history"><IconButton size="small" aria-label={`Delete ${item.prompt}`} onClick={event => removeSearch(event, item.id)}><DeleteOutlineIcon fontSize="small" /></IconButton></Tooltip>}
            </div>
          )) : expanded && <div className="workspace-guest-note">Your saved searches will appear here.</div>}
        </nav>
        {expanded && historyError && <div className="workspace-history-error" role="status">{historyError}</div>}

        <div className="workspace-account-area">
          {account ? (
            <>
              {expanded && <div className="workspace-account-label"><span>{account.displayName || account.email}</span><small>{account.email}</small></div>}
              <Tooltip title="Sign out"><IconButton aria-label="Sign out" onClick={handleSignOut}><LogoutIcon /></IconButton></Tooltip>
            </>
          ) : (
            <Button fullWidth={expanded} className="workspace-sign-in" startIcon={<PersonOutlineIcon />} onClick={() => setAccountDialogOpen(true)}>
              {expanded ? 'Sign in' : ''}
            </Button>
          )}
        </div>
      </aside>

      {mobileOpen && <button className="workspace-backdrop" aria-label="Close menu" onClick={() => setMobileOpen(false)} />}
      <main className="workspace-main">
        <IconButton className="workspace-mobile-menu" aria-label="Open history" onClick={() => { setExpanded(true); setMobileOpen(true); }}><MenuIcon /></IconButton>
        <Box className="workspace-content"><Outlet /></Box>
      </main>
      <AccountDialog open={accountDialogOpen} onClose={closeAccountDialog} />
    </div>
  );
}
