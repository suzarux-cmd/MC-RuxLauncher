import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Play, Folder, AlertCircle, RefreshCw } from 'lucide-react';
import { Button } from '../components/Button';
import { EmptyState } from '../components/basic';
import { ErrorState } from '../components/basic';
import { Skeleton } from '../components/basic';
import { Badge } from '../components/basic';
import { Avatar } from '../components/basic';
import { ProgressBar } from '../components/basic';

export default function Home() {
  const { t } = useTranslation();
  const [loading, setLoading] = useState(true);
  const [instances, setInstances] = useState<Array<{ id: string; name: string; version: string; loader: string; mods: number; lastLaunch: string }>>([]);
  const [activeInstance, setActiveInstance] = useState<{ name: string; version: string; loader: string; mods: number; lastLaunch?: string } | null>(null);
  const [launching, setLaunching] = useState(false);
  const [launchProgress, setLaunchProgress] = useState(0);

  useEffect(() => {
    // Simulate loading instances
    const timer = setTimeout(() => {
      setInstances([
        { id: '1', name: 'My Survival', version: '1.20.4', loader: 'Fabric', mods: 12, lastLaunch: 'Вчера' },
      ]);
      setActiveInstance({ name: 'My Survival', version: '1.20.4', loader: 'Fabric', mods: 12 });
      setLoading(false);
    }, 600);
    return () => clearTimeout(timer);
  }, []);

  const handleLaunch = () => {
    setLaunching(true);
    setLaunchProgress(0);
    const interval = setInterval(() => {
      setLaunchProgress((p) => {
        if (p >= 100) {
          clearInterval(interval);
          setLaunching(false);
          return 100;
        }
        return p + 10;
      });
    }, 200);
  };

  if (loading) {
    return (
      <div className="flex flex-col items-center justify-center h-full">
        <Skeleton width="200px" height="40px" />
        <Skeleton width="320px" height="24px" className="mt-4" />
        <Skeleton width="400px" height="120px" className="mt-6" />
      </div>
    );
  }

  return (
    <div className="max-w-5xl mx-auto space-y-8">
      <div className="flex flex-col lg:flex-row lg:items-start justify-between gap-4">
        <div>
          <h1 className="text-display-h1">{t('home.title')}</h1>
          <p className="text-body-sm text-text-2 mt-1">{t('home.subtitle')}</p>
        </div>
        <div className="flex items-center gap-2">
          <Avatar size="xl" src="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='64' height='64' viewBox='0 0 64 64'%3E%3Crect width='64' height='64' fill='%23171d20'/%3E%3Ccircle cx='32' cy='32' r='20' fill='%236cc94a'/%3E%3C/svg%3E" alt="" />
          <div className="text-right hidden lg:block">
            <div className="text-body font-medium">Nickname</div>
            <Badge variant="info" className="mt-1">Офлайн-профиль</Badge>
          </div>
        </div>
      </div>

      {/* Active instance hero */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        <div className="lg:col-span-7">
          <div className="bg-surface border border-border-strong rounded-card p-6">
            <div className="flex items-start justify-between mb-4">
              <div>
                <h2 className="text-h3">{activeInstance?.name || '—'}</h2>
                <div className="flex gap-2 mt-1">
                  <Badge variant="info">{activeInstance?.loader}</Badge>
                  <Badge variant="default">{activeInstance?.version}</Badge>
                  <Badge variant="success">{t('instances.mods_count', { count: activeInstance?.mods })}</Badge>
                </div>
              </div>
              <div className="text-right">
                <div className="text-body-sm text-text-2">{t('label.last_launch')}</div>
                <div className="text-body text-text-1">{activeInstance?.lastLaunch || '—'}</div>
              </div>
            </div>
            <div className="mt-6">
              <Button
                variant="primary"
                size="lg"
                loading={launching}
                disabled={launching}
                onClick={handleLaunch}
                className="w-full"
              >
                {launching ? t('home.launch_loading') : t('btn.play')}
              </Button>
              {launching && (
                <div className="mt-3">
                  <ProgressBar value={launchProgress} />
                  <div className="text-caption text-text-2 mt-1">{launchProgress}%</div>
                </div>
              )}
              <div className="mt-4 flex gap-2">
                <Button variant="ghost" size="sm" onClick={() => {}} className="flex-1">
                  <Folder size={16} className="mr-2" /> {t('home.open_folder')}
                </Button>
              </div>
            </div>
          </div>
        </div>

        <div className="lg:col-span-5">
          <div className="bg-surface border border-border-strong rounded-card p-6">
            <h3 className="text-h3 mb-4">Аккаунт</h3>
            <div className="flex items-center gap-3 mb-4">
              <Avatar size="lg" src="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='64' height='64' viewBox='0 0 64 64'%3E%3Crect width='64' height='64' fill='%23171d20'/%3E%3Ccircle cx='32' cy='32' r='20' fill='%236cc94a'/%3E%3C/svg%3E" alt="" />
              <div>
                <div className="text-body font-medium">Nickname</div>
                <Badge variant="default" className="mt-1">Офлайн-профиль</Badge>
              </div>
            </div>
            <Button variant="secondary" size="sm" onClick={() => {}} className="w-full">
              Сменить аккаунт
            </Button>
          </div>
        </div>
      </div>

      {/* Recent instances */}
      <div>
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-h3">{t('home.recent')}</h2>
          <Button variant="ghost" size="sm">{t('btn.new_instance')}</Button>
        </div>
        {instances.length === 0 ? (
          <EmptyState
            title={t('instances.no_instances')}
            subtitle={t('instances.create_first')}
            action={
              <div className="flex gap-2">
                <Button variant="primary" onClick={() => {}}>{t('btn.new_instance')}</Button>
                <Button variant="secondary" onClick={() => {}}>{t('home.install_modpack')}</Button>
              </div>
            }
          />
        ) : (
          <div className="flex gap-4 overflow-x-auto pb-2">
            {instances.map((inst) => (
              <div key={inst.id} className="flex-shrink-0 w-64 bg-surface border border-border-strong rounded-card p-4 cursor-pointer hover:bg-surface-2 transition-state group">
                <div className="flex items-center gap-2 mb-3">
                  <div className="w-8 h-8 bg-surface-2 rounded-control flex items-center justify-center text-text-2">
                    <Play size={14} />
                  </div>
                  <span className="text-label font-medium truncate">{inst.name}</span>
                </div>
                <div className="flex gap-1 mb-2">
                  <Badge variant="info" className="text-[10px]">{inst.loader}</Badge>
                  <Badge variant="default" className="text-[10px]">{inst.version}</Badge>
                </div>
                <div className="text-body-sm text-text-2 mb-1">{t('instances.mods_count', { count: inst.mods })}</div>
                <div className="text-caption text-text-3">{inst.lastLaunch}</div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Empty state when no instances at all */}
      {instances.length === 0 && activeInstance === null && (
        <EmptyState
          title={t('instances.no_instances')}
          subtitle={t('instances.create_first')}
          action={
            <div className="flex gap-2 justify-center">
              <Button variant="primary" onClick={() => {}}>{t('btn.new_instance')}</Button>
              <Button variant="secondary" onClick={() => {}}>{t('home.install_modpack')}</Button>
            </div>
          }
        />
      )}
    </div>
  );
}
