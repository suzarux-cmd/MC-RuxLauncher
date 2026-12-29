import { Suspense, lazy, useEffect, useState } from 'react';
import { BrowserRouter, Routes, Route, useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { AppShell } from './components/AppShell';
import { Button } from './components/Button';
import { Modal } from './components/basic';
import { EmptyState } from './components/basic';
import { ErrorState } from './components/basic';
import { Avatar } from './components/basic';
import { Badge } from './components/basic';
import { getAppInfo } from './hooks/useIpc';
import i18n from './i18n';

// Lazy-loaded screens
const Home = lazy(() => import('./screens/Home'));
const Instances = lazy(() => import('./screens/Instances'));
const Mods = lazy(() => import('./screens/Mods'));
const Modpacks = lazy(() => import('./screens/Modpacks'));
const Builder = lazy(() => import('./screens/Builder'));
const Plugins = lazy(() => import('./screens/Plugins'));
const Accounts = lazy(() => import('./screens/Accounts'));
const Settings = lazy(() => import('./screens/Settings'));
const Welcome = lazy(() => import('./screens/Welcome'));

const ROUTE_MAP: Record<string, string> = {
  '#/home': 'home',
  '#/instances': 'instances',
  '#/mods': 'mods',
  '#/modpacks': 'modpacks',
  '#/builder': 'builder',
  '#/plugins': 'plugins',
  '#/accounts': 'accounts',
  '#/settings': 'settings',
  '#/welcome': 'welcome',
};

export default function App() {
  const [appInfo, setAppInfo] = useState<{ name: string; version: string; description: string } | null>(null);
  const [activeId, setActiveId] = useState('home');
  const navigate = useNavigate();
  const { t } = useTranslation();

  useEffect(() => {
    getAppInfo().then(setAppInfo).catch(() => {});
  }, []);

  // Sync hash route to active nav id
  useEffect(() => {
    const hash = window.location.hash;
    const id = ROUTE_MAP[hash] || 'home';
    setActiveId(id);
  }, []);

  const handleSelect = (id: string) => {
    setActiveId(id);
    navigate(ROUTE_MAP[id] && `#/${id}` || '#/home');
  };

  return (
    <BrowserRouter>
      <div className="h-full w-full bg-app text-text-1">
        <AppShell activeId={activeId} onSelectNav={handleSelect}>
          <Suspense fallback={<div className="p-20 text-center">Loading...</div>}>
            <Routes>
              <Route path="/home" element={<Home />} />
              <Route path="/instances" element={<Instances />} />
              <Route path="/mods" element={<Mods />} />
              <Route path="/modpacks" element={<Modpacks />} />
              <Route path="/builder" element={<Builder />} />
              <Route path="/plugins" element={<Plugins />} />
              <Route path="/accounts" element={<Accounts />} />
              <Route path="/settings" element={<Settings />} />
              <Route path="/welcome" element={<Welcome />} />
              <Route path="*" element={<NavigateToHome />} />
            </Routes>
          </Suspense>
        </AppShell>

        {/* Toast container placeholder */}
        <div id="toast-container" className="fixed bottom-6 right-6 z-50 flex flex-col gap-2 pointer-events-none" />
      </div>
    </BrowserRouter>
  );
}

function NavigateToHome() {
  const navigate = useNavigate();
  useEffect(() => {
    navigate('#/home');
  }, [navigate]);
  return null;
}
