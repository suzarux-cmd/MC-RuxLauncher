import React from 'react';
import { Play, Layers, Puzzle, Package, Plug, Settings as SettingsIcon, User, ChevronRight } from 'lucide-react';
import { Link, useLocation } from 'react-router-dom';
import { useTranslation } from 'react-i18next';

const NAV_ITEMS = [
  { id: 'home', label: 'nav.play', icon: <Play size={18} />, route: '#/home' },
  { id: 'instances', label: 'nav.instances', icon: <Layers size={18} />, route: '#/instances' },
  { id: 'mods', label: 'nav.mods', icon: <Puzzle size={18} />, route: '#/mods' },
  { id: 'modpacks', label: 'nav.modpacks', icon: <Package size={18} />, route: '#/modpacks' },
  { id: 'plugins', label: 'nav.plugins', icon: <Plug size={18} />, route: '#/plugins' },
];

const BOTTOM_ITEMS = [
  { id: 'accounts', label: 'nav.accounts', icon: <User size={18} />, route: '#/accounts' },
  { id: 'settings', label: 'nav.settings', icon: <SettingsIcon size={18} />, route: '#/settings' },
];

interface NavRailProps {
  collapsed: boolean;
  onToggle: () => void;
  activeId: string;
  onSelect: (id: string) => void;
}

export function NavRail({ collapsed, onToggle, activeId, onSelect }: NavRailProps) {
  const { t } = useTranslation();

  return (
    <aside
      className={`fixed inset-y-0 left-0 z-20 border-r border-border-subtle transition-state duration-200 ${
        collapsed ? 'w-[72px]' : 'w-[208px]'
      } bg-sidebar`}
    >
      <div className="flex items-center justify-between px-3 py-4 border-b border-border-subtle">
        {!collapsed && (
          <h1 className="text-display-h2 text-text-1 font-semibold tracking-tight">
            MC-RuxLauncher
          </h1>
        )}
        <button
          onClick={onToggle}
          className="p-1.5 hover:bg-surface-2 rounded text-text-2 hover:text-text-1 transition-state"
          aria-label="Toggle navigation"
        >
          <ChevronRight size={16} />
        </button>
      </div>

      <nav className="flex-1 overflow-y-auto px-2 py-3 space-y-1">
        {NAV_ITEMS.map((item) => {
          const active = activeId === item.id;
          return (
            <button
              key={item.id}
              onClick={() => onSelect(item.id)}
              className={`w-full flex items-center gap-3 px-3 py-2.5 rounded-control transition-state ${
                active
                  ? 'bg-accent text-accent-on'
                  : 'text-text-2 hover:text-text-1 hover:bg-surface-2'
              } ${collapsed ? 'justify-center px-2' : ''}`}
              aria-pressed={active}
            >
              {item.icon}
              {!collapsed && <span className="text-body font-medium">{t(item.label)}</span>}
            </button>
          );
        })}
      </nav>

      <div className="mt-4 border-t border-border-subtle pt-3 px-2 space-y-1">
        {BOTTOM_ITEMS.map((item) => {
          const active = activeId === item.id;
          return (
            <button
              key={item.id}
              onClick={() => onSelect(item.id)}
              className={`w-full flex items-center gap-3 px-3 py-2.5 rounded-control transition-state ${
                active
                  ? 'bg-accent text-accent-on'
                  : 'text-text-2 hover:text-text-1 hover:bg-surface-2'
              } ${collapsed ? 'justify-center px-2' : ''}`}
              aria-pressed={active}
            >
              {item.icon}
              {!collapsed && <span className="text-body font-medium">{t(item.label)}</span>}
            </button>
          );
        })}
      </div>

      <div className="px-3 py-3 border-t border-border-subtle">
        <div className="flex items-center gap-2 text-xs text-text-3">
          <span className="w-2 h-2 rounded-full bg-accent"></span>
          <span className={!collapsed ? 'text-text-1' : 'hidden'}>v0.1-Legacy</span>
        </div>
      </div>
    </aside>
  );
}

interface TitleBarProps {
  title: string;
  onMinimize: () => void;
  onMaximize: () => void;
  onClose: () => void;
}

export function TitleBar({ title, onMinimize, onMaximize, onClose }: TitleBarProps) {
  return (
    <header className="h-[40px] border-b border-border-subtle bg-surface flex items-center justify-between px-4 shrink-0 select-none">
      <div className="flex items-center gap-2">
        <div className="w-6 h-6 bg-accent rounded-sm flex items-center justify-center">
          <svg className="w-3 h-3 text-accent-on" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M12 6V4m0 2a2 2 0 100 4m0 4a2 2 0 100 4m0-4v2m0-6V4m0 6V4m0 6v2m0-6h2m-2 4h2m-2 4h2m-2 4h2m-2 4h2M6 12a2 2 0 110-4 2 2 0 010 4zM12 12a2 2 0 110-4 2 2 0 010 4zM18 12a2 2 0 110-4 2 2 0 010 4z" />
          </svg>
        </div>
        <span className="text-label font-medium text-text-1 whitespace-nowrap overflow-hidden text-ellipsis max-w-[200px]">
          {title}
        </span>
      </div>
      <div className="flex items-center gap-0.5">
        <WindowButton onClick={onMinimize}>
          <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M20 12H4" />
          </svg>
        </WindowButton>
        <WindowButton onClick={onMaximize}>
          <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M4 8V4m0 0h4M4 8l4 4m4-4-4 4M4 8V4m0 0h4M4 8l4 4m4-4-4 4" />
          </svg>
        </WindowButton>
        <WindowButton onClick={onClose} variant="close">
          <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M6 18L18 6M6 6l12 12" />
          </svg>
        </WindowButton>
      </div>
    </header>
  );
}

function WindowButton({ children, onClick, variant = 'default' }: { children: React.ReactNode; onClick: () => void; variant?: 'default' | 'close' }) {
  return (
    <button
      onClick={onClick}
      className={`w-[46px] h-full flex items-center justify-center hover:bg-surface-2 text-text-2 hover:text-text-1 transition-state ${
        variant === 'close' ? 'hover:bg-err hover:text-white' : ''
      }`}
    >
      {children}
    </button>
  );
}

export function AppShell({ children, activeId, onSelectNav }: { children: React.ReactNode; activeId: string; onSelectNav: (id: string) => void }) {
  const [collapsed, setCollapsed] = React.useState(false);
  const [windowControls, setWindowControls] = React.useState({
    minimize: () => {},
    maximize: () => {},
    close: () => {},
  });

  return (
    <div className="flex h-full w-full bg-app">
      <NavRail
        collapsed={collapsed}
        onToggle={() => setCollapsed((c) => !c)}
        activeId={activeId}
        onSelect={onSelectNav}
      />
      <div className="flex-1 flex flex-col min-w-0">
        <TitleBar
          title={activeId === 'home' ? 'MC-RuxLauncher — Играть' : 'MC-RuxLauncher'}
          onMinimize={windowControls.minimize}
          onMaximize={windowControls.maximize}
          onClose={windowControls.close}
        />
        <main className="flex-1 overflow-y-auto p-6 bg-app min-w-0">
          {children}
        </main>
      </div>
    </div>
  );
}
