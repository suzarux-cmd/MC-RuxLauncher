import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Plus, Play, Edit, Trash2, Folder, ChevronRight } from 'lucide-react';
import { Button } from '../components/Button';
import { EmptyState } from '../components/basic';
import { ErrorState } from '../components/basic';
import { Badge } from '../components/basic';
import { Modal } from '../components/basic';
import { Skeleton } from '../components/basic';
import { SearchInput } from '../components/basic';
import { SegmentedControl } from '../components/basic';

export default function Instances() {
  const { t } = useTranslation();
  const [search, setSearch] = useState('');
  const [sort, setSort] = useState('recent');
  const [viewMode, setViewMode] = useState('list');
  const [showNewModal, setShowNewModal] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState<string | null>(null);

  const instances = [
    { id: '1', name: 'My Survival', version: '1.20.4', loader: 'Fabric', mods: 12, lastLaunch: 'Вчера', size: '2.4 GB' },
    { id: '2', name: 'Creative World', version: '1.20.1', loader: 'Vanilla', mods: 0, lastLaunch: '5 дней назад', size: '1.2 GB' },
    { id: '3', name: 'Tech Pack', version: '1.19.2', loader: 'Forge', mods: 45, lastLaunch: '2 недели назад', size: '5.8 GB' },
  ];

  const handleDelete = (id: string) => {
    setDeleteTarget(id);
  };

  return (
    <div className="max-w-6xl mx-auto space-y-6">
      <div className="flex flex-col lg:flex-row lg:items-start justify-between gap-4">
        <div>
          <h1 className="text-display-h1">{t('instances.title')}</h1>
          <p className="text-body-sm text-text-2 mt-1">Управляйте своими игровыми инстансами</p>
        </div>
        <Button variant="primary" onClick={() => setShowNewModal(true)} className="w-auto">
          <Plus size={18} className="mr-2" /> {t('instances.new')}
        </Button>
      </div>

      <div className="bg-surface border border-border-strong rounded-card p-4">
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-4">
          <SearchInput placeholder={t('instances.search')} onSearch={setSearch} />
          <SegmentedControl
            options={[
              { value: 'recent', label: t('instances.sort_recent') },
              { value: 'name', label: t('instances.sort_name') },
              { value: 'size', label: t('instances.sort_size') },
            ]}
            value={sort}
            onChange={(v) => setSort(v as any)}
          />
          <div className="flex items-center gap-2">
            <span className="text-caption text-text-3">Вид:</span>
            <button
              onClick={() => setViewMode('list')}
              className={`w-8 h-8 rounded-control flex items-center justify-center transition-state ${
                viewMode === 'list' ? 'bg-surface-3 text-text-1' : 'text-text-2 hover:bg-surface-2'
              }`}
            >
              <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M4 6h16M4 12h16M4 18h16" /></svg>
            </button>
            <button
              onClick={() => setViewMode('grid')}
              className={`w-8 h-8 rounded-control flex items-center justify-center transition-state ${
                viewMode === 'grid' ? 'bg-surface-3 text-text-1' : 'text-text-2 hover:bg-surface-2'
              }`}
            >
              <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M4 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2V6zM14 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2V6zM4 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2v-2zM14 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2v-2z" /></svg>
            </button>
          </div>
        </div>
      </div>

      {instances.length === 0 ? (
        <EmptyState
          title={t('instances.no_instances')}
          subtitle={t('instances.create_first')}
          action={
            <Button variant="primary" onClick={() => setShowNewModal(true)}>
              {t('btn.new_instance')}
            </Button>
          }
        />
      ) : (
        <div className={`grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4 ${viewMode === 'grid' ? '' : 'grid-cols-1'}`}>
          {instances.map((inst) => (
            <div key={inst.id} className="bg-surface border border-border-strong rounded-card p-5 hover:bg-surface-2 transition-state">
              <div className="flex items-start justify-between mb-3">
                <div className="flex items-center gap-2">
                  <div className="w-10 h-10 bg-surface-2 rounded-control flex items-center justify-center text-text-2">
                    <Play size={16} />
                  </div>
                  <span className="text-body font-medium truncate block max-w-[200px]">{inst.name}</span>
                </div>
                <DropdownTrigger inst={inst} onDelete={handleDelete} />
              </div>
              <div className="flex gap-2 mb-3">
                <Badge variant="info" className="text-[11px]">{inst.loader}</Badge>
                <Badge variant="default" className="text-[11px]">{inst.version}</Badge>
              </div>
              <div className="flex items-center justify-between text-caption text-text-2 mb-1">
                <span>{t('instances.mods_count', { count: inst.mods })}</span>
                <span>{inst.size}</span>
              </div>
              <div className="text-body-sm text-text-1 mb-3">{t('label.last_launch')}: {inst.lastLaunch}</div>
              <div className="flex gap-2">
                <Button variant="secondary" size="sm" onClick={() => {}} className="flex-1">
                  <Play size={14} className="mr-1" /> {t('instances.play')}
                </Button>
                <Button variant="ghost" size="sm" onClick={() => {}} className="flex-1">
                  <Folder size={14} className="mr-1" /> {t('btn.open_folder')}
                </Button>
              </div>
            </div>
          ))}
        </div>
      )}

      {showNewModal && (
        <Modal isOpen onClose={() => setShowNewModal(false)} size="m" title={t('btn.new_instance')}>
          <div className="space-y-4">
            <div>
              <label className="text-label text-text-2 block mb-1">{t('wizard.name_placeholder')}</label>
              <input type="text" className="w-full px-3 py-2 bg-surface border border-border-strong rounded-control text-text-1 focus:outline-none focus:ring-2 focus:ring-focus" />
            </div>
            <div>
              <label className="text-label text-text-2 block mb-1">{t('wizard.version_placeholder')}</label>
              <select className="w-full px-3 py-2 bg-surface border border-border-strong rounded-control text-text-1 focus:outline-none focus:ring-2 focus:ring-focus">
                <option>1.20.4</option>
                <option>1.20.1</option>
                <option>1.19.4</option>
                <option>1.19.2</option>
              </select>
            </div>
            <div>
              <label className="text-label text-text-2 block mb-1">{t('label.loader')}</label>
              <select className="w-full px-3 py-2 bg-surface border border-border-strong rounded-control text-text-1 focus:outline-none focus:ring-2 focus:ring-focus">
                <option>{t('wizard.loader_vanilla')}</option>
                <option>{t('wizard.loader_fabric')}</option>
                <option>{t('wizard.loader_forge')}</option>
                <option>{t('wizard.loader_quilt')}</option>
              </select>
            </div>
            <div className="flex gap-2 justify-end">
              <Button variant="ghost" size="sm" onClick={() => setShowNewModal(false)}>{t('btn.cancel')}</Button>
              <Button variant="primary" size="sm" onClick={() => setShowNewModal(false)}>{t('wizard.create')}</Button>
            </div>
          </div>
        </Modal>
      )}

      {deleteTarget && (
        <Modal isOpen onClose={() => setDeleteTarget(null)} size="m" title={t('instances.delete')}>
          <div className="space-y-4">
            <p className="text-body">{t('instances.delete_confirm', { name: 'My Survival' })}</p>
            <p className="text-body-sm text-text-2">{t('instances.delete_warning')}</p>
            <div className="flex gap-2 justify-end">
              <Button variant="ghost" size="sm" onClick={() => setDeleteTarget(null)}>{t('btn.cancel')}</Button>
              <Button variant="danger" size="sm" onClick={() => setDeleteTarget(null)}>{t('btn.delete')}</Button>
            </div>
          </div>
        </Modal>
      )}
    </div>
  );
}

function DropdownTrigger({ inst, onDelete }: { inst: any; onDelete: (id: string) => void }) {
  // Simple inline dropdown simulation
  return (
    <button className="text-text-3 hover:text-text-1 transition-state">
      <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M12 5v.01M12 12v.01M12 19v.01" />
      </svg>
    </button>
  );
}
