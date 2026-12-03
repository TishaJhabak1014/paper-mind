import React from 'react';
import { BrowserRouter as Router, Route, Routes } from 'react-router-dom';
import Home from './pages/Home/Home';
import ListViewCitation from './pages/Home/ListViewCitation';
import ListViewOpinion from './pages/Home/ListViewOpinion';
import GraphViewCitation from './pages/Home/GraphViewCitation';
import GraphViewOpinion from './pages/Home/GraphViewOpinion';
import LoadingPage from './pages/LoadingPage';
import ErrorPage from './pages/ErrorPage';
import LegalPage from './pages/LegalPage';
import WorkspaceLayout from './components/WorkspaceLayout';
import { AccountProvider } from './context/AccountContext';

function App() {
  return (
    <Router>
      <AccountProvider>
        <Routes>
          <Route element={<WorkspaceLayout />}>
            <Route path="/" element={<Home />} />
            <Route path="/papers-graphview" element={<GraphViewCitation />} />
            <Route path="/list-view" element={<ListViewCitation />} />
            <Route path="/opinion-list-view" element={<ListViewOpinion />} />
            <Route path="/papers-opinion-graphview" element={<GraphViewOpinion />} />
            <Route path="/loading" element={<LoadingPage />} />
            <Route path="/error" element={<ErrorPage />} />
            <Route path="/privacy" element={<LegalPage type="privacy" />} />
            <Route path="/terms" element={<LegalPage type="terms" />} />
          </Route>
        </Routes>
      </AccountProvider>
    </Router>
  );
}

export default App;
