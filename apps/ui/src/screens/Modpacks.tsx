import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Search, Download, FileText, Package, Plus } from 'lucide-react';
import { Button } from '../components/Button';
import { EmptyState } from '../components/basic';
import { Badge } from '../components/basic';
import { SearchInput } from '../components/basic';
import { SegmentedControl } from '../components/basic';

export default function Modpacks() {
  const { t } = useTranslation();
  const [source, setSource] = useState<'modrinth' | 'curseforge'>('modrinth');
  const [search, setSearch] = useState('');

  const modpacks = [
    { id: '1', name: 'Better MC', author: 'Community', downloads: 150000, version: '1.20.4', loader: 'Fabric', mods: 120, icon: '#6cc94a' },
    { id: '2', name: 'Tech Reborn', author: 'ModDev', downloads: 89000, version: '1.20.1', loader: 'Forge', mods: 85, icon: '#63d2f2' },
    { id: '3', name: 'Magic World', author: 'Arcane', downloads: 210000, version: '1.19.2', loader: 'Fabric', mods: 65, icon: '#b592ff' },
  ];

  return (
    <div className="max-w-7xl mx-auto space-y-6">
      <div className="flex flex-col lg:flex-row lg:items-start justify-between gap-4">
        <div>
          <h1 className="text-display-h1">{t('nav.modpacks')}</h1>
          <p className="text-body-sm text-text-2 mt-1">Готовые модпаки для установки в один клик</p>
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
        <SearchInput placeholder="Поиск модпаков…" onSearch={setSearch} className="w-full lg:w-96" />
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        {modpacks.map((pack) => (
          <div key={pack.id} className="bg-surface border border-border-strong rounded-card p-4 hover:bg-surface-2 transition-state">
            <div className="h-32 bg-surface-2 rounded-card mb-4 flex items-center justify-center text-text-3 relative overflow-hidden">
              <div className="w-16 h-16" style={{ backgroundColor: pack.icon + '20', borderRadius: '8px' }} />
              <span className="absolute -bottom-2 left-1/2 -translate-x-1/2 text-xs font-bold text-text-1 bg-surface/90 px-2 py-0.5 rounded">{pack.version}</span>
            </div>
            <h3 className="text-body font-medium mb-1 line-clamp-2">{pack.name}</h3>
            <div className="flex items-center gap-1 text-caption text-text-2 mb-2">
              <span>{pack.author}</span>
            </div>
            <div className="flex gap-2 mb-3">
              <Badge variant="info" className="text-[10px]">{pack.loader}</Badge>
              <Badge variant="default" className="text-[10px]">{pack.version}</Badge>
            </div>
            <div className="flex items-center justify-between">
              <span className="text-caption font-medium text-text-1">{pack.downloads.toLocaleString()} скачиваний</span>
              <Button variant="secondary" size="sm" onClick={() => {}}>
                <Download size={14} className="mr-1" /> {t('btn.install')}
              </Button>
            </div>
          </div>
        ))}
      </div>

      <div className="bg-surface border border-border-strong rounded-card p-6">
        <h3 className="text-h3 mb-4">Импортировать файл</h3>
        <p className="text-body-sm text-text-2 mb-4">Загрузите .mrpack или .zip файл модпака</p>
        <Button variant="primary" onClick={() => {}} className="w-auto">
          <Plus size={18} className="mr-2" /> Импортировать файл
        </Button>
      </div>
    </div>
  );
}
