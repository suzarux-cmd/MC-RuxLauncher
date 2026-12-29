import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Search, Filter, Download, CheckCircle, AlertTriangle } from 'lucide-react';
import { Button } from '../components/Button';
import { EmptyState } from '../components/basic';
import { ErrorState } from '../components/basic';
import { Badge } from '../components/basic';
import { SearchInput } from '../components/basic';
import { SegmentedControl } from '../components/basic';
import { Skeleton } from '../components/basic';
import { Avatar } from '../components/basic';

export default function Mods() {
  const { t } = useTranslation();
  const [source, setSource] = useState<'modrinth' | 'curseforge'>('modrinth');
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(false);
  const [sort, setSort] = useState('relevance');

  const mods = [
    { id: '1', name: 'Sodium', author: 'jellysquid3', downloads: 271745233, icon: '#6cc94a', loader: 'Fabric', versions: ['1.20.4', '1.20.1'], installed: true },
    { id: '2', name: 'Iris Shaders', author: 'Iris', downloads: 45000000, icon: '#63d2f2', loader: 'Fabric', versions: ['1.20.4', '1.20.1'], installed: false },
    { id: '3', name: 'Jei', author: 'heltrato', downloads: 120000000, icon: '#f4c552', loader: 'Forge', versions: ['1.20.1', '1.19.2'], installed: false },
    { id: '4', name: 'Xaero\'s Minimap', author: 'Xaero', downloads: 85000000, icon: '#e85b46', loader: 'Fabric', versions: ['1.20.4'], installed: false },
  ];

  const handleInstall = (mod: any) => {
    // Would open install modal
  };

  if (loading) {
    return (
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        {[1, 2, 3, 4, 5, 6].map((i) => (
          <div key={i} className="bg-surface border border-border-strong rounded-card p-4">
            <Skeleton width="48px" height="48px" className="mb-3" />
            <Skeleton width="100%" height="16px" className="mb-1" />
            <Skeleton width="60%" height="14px" />
            <Skeleton width="40%" height="14px" className="mt-1" />
          </div>
        ))}
      </div>
    );
  }

  return (
    <div className="max-w-7xl mx-auto space-y-6">
      <div className="flex flex-col lg:flex-row lg:items-start justify-between gap-4">
        <div>
          <h1 className="text-display-h1">{t('mods.title')}</h1>
          <p className="text-body-sm text-text-2 mt-1">Библиотека модов из Modrinth и CurseForge</p>
        </div>
        <SegmentedControl
          options={[
            { value: 'modrinth', label: t('mods.source_modrinth') },
            { value: 'curseforge', label: t('mods.source_curseforge') },
          ]}
          value={source}
          onChange={(v) => setSource(v as any)}
        />
      </div>

      <div className="bg-surface border border-border-strong rounded-card p-4">
        <div className="flex flex-col lg:flex-row gap-4 items-end">
          <SearchInput placeholder={t('mods.search')} onSearch={setSearch} className="lg:w-96" />
          <div className="flex gap-2">
            <SegmentedControl
              options={[
                { value: 'relevance', label: t('mods.sort_relevance') },
                { value: 'downloads', label: t('mods.sort_downloads') },
                { value: 'updated', label: t('mods.sort_updated') },
                { value: 'new', label: t('mods.sort_new') },
              ]}
              value={sort}
              onChange={(v) => setSort(v as any)}
              className="w-80"
            />
            <Button variant="secondary" size="sm" onClick={() => {}}>
              <Filter size={16} className="mr-2" /> {t('mods.reset')}
            </Button>
          </div>
        </div>
      </div>

      {mods.length === 0 ? (
        <EmptyState
          title={t('mods.no_results')}
          subtitle="Попробуйте изменить поисковый запрос или фильтры"
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {mods.map((mod) => (
            <div key={mod.id} className="bg-surface border border-border-strong rounded-card p-4 hover:bg-surface-2 transition-state">
              <div className="flex items-start justify-between mb-3">
                <div className="w-12 h-12 bg-surface-2 rounded-control flex items-center justify-center" style={{ backgroundColor: mod.icon + '20' }}>
                  <span className="text-lg font-bold" style={{ color: mod.icon }}>{mod.name.charAt(0).toUpperCase()}</span>
                </div>
                {mod.installed && <Badge variant="success" className="text-[10px]">{t('mods.installed')}</Badge>}
              </div>
              <h3 className="text-body font-medium mb-1 line-clamp-2">{mod.name}</h3>
              <div className="flex items-center gap-1 text-caption text-text-2 mb-2">
                <Avatar size="sm" src="" />
                <span className="truncate block max-w-[120px]">{mod.author}</span>
              </div>
              <p className="text-body-sm text-text-2 line-clamp-2 mb-3">Популярный мод для оптимизации и улучшения производительности.</p>
              <div className="flex items-center justify-between">
                <div className="text-caption font-medium text-text-1">
                  {mod.downloads.toLocaleString()} {t('label.downloads')}
                </div>
                <Button variant="secondary" size="sm" onClick={() => handleInstall(mod)} disabled={mod.installed}>
                  {mod.installed ? t('mods.installed') : t('mods.install')}
                </Button>
              </div>
            </div>
          ))}
        </div>
      )}

      {source === 'curseforge' && (
        <div className="bg-warn/10 border border-warn/20 rounded-control p-3">
          <AlertTriangle size={16} className="mr-2 text-warn" />
          <span className="text-body-sm text-warn">{t('mods.curseforge_key')}</span>
        </div>
      )}
    </div>
  );
}
