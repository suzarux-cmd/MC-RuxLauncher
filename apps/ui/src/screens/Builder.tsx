import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Plus, Package, Download, Save, Edit } from 'lucide-react';
import { Button } from '../components/Button';
import { EmptyState } from '../components/basic';
import { Badge } from '../components/basic';
import { SearchInput } from '../components/basic';
import { SegmentedControl } from '../components/basic';
import { Tabs } from '../components/basic';
import { Modal } from '../components/basic';
import { Skeleton } from '../components/basic';

export default function Builder() {
  const { t } = useTranslation();
  const [activeTab, setActiveTab] = useState<'compose' | 'library' | 'settings'>('compose');
  const [showExportModal, setShowExportModal] = useState(false);

  const mods = [
    { id: '1', name: 'Sodium', version: '1.20.4-1.0.0', loader: 'Fabric', size: '2.4 MB', enabled: true },
    { id: '2', name: 'Iris Shaders', version: '1.20.4-1.2.0', loader: 'Fabric', size: '8.1 MB', enabled: true },
    { id: '3', name: 'Jei', version: '1.20.4-11.0.0', loader: 'Forge', size: '1.8 MB', enabled: false },
  ];

  const totalSize = mods.reduce((acc, m) => acc + parseFloat(m.size), 0);

  return (
    <div className="max-w-7xl mx-auto space-y-6">
      <div className="flex flex-col lg:flex-row lg:items-start justify-between gap-4">
        <div>
          <h1 className="text-display-h1">{t('nav.builder')}</h1>
          <p className="text-body-sm text-text-2 mt-1">Создавайте собственные модпаки и экспортируйте их</p>
        </div>
        <Button variant="primary" onClick={() => {}} className="w-auto">
          <Save size={18} className="mr-2" /> Сохранить черновик
        </Button>
      </div>

      <div className="bg-surface border border-border-strong rounded-card p-4">
        <Tabs
          items={[
            { id: 'compose', label: 'Сборка' },
            { id: 'library', label: 'Библиотека' },
            { id: 'settings', label: 'Параметры' },
          ]}
          activeId={activeTab}
          onChange={(v) => setActiveTab(v as any)}
        />
      </div>

      <div className={`grid grid-cols-1 lg:grid-cols-12 gap-6 ${activeTab === 'compose' ? '' : 'hidden'}`}>
        {/* Left: Build composition */}
        <div className="lg:col-span-4 space-y-4">
          <div className="bg-surface border border-border-strong rounded-card p-4">
            <h3 className="text-h3 mb-3">Состав сборки</h3>
            <div className="space-y-2">
              {mods.map((mod) => (
                <div key={mod.id} className="flex items-center gap-3 p-2 bg-surface-2 rounded-control">
                  <div className="w-8 h-8 bg-surface rounded-control flex items-center justify-center text-text-2">
                    <span className="text-sm font-bold">{mod.name.charAt(0)}</span>
                  </div>
                  <div className="flex-1 min-w-0">
                    <div className="text-body font-medium truncate">{mod.name}</div>
                    <div className="flex gap-1 text-caption text-text-2">
                      <span>{mod.loader}</span>
                      <span>{mod.version}</span>
                      <span>{mod.size}</span>
                    </div>
                  </div>
                  <div className="flex items-center gap-2">
                    <span className={`w-2 h-2 rounded-full ${mod.enabled ? 'bg-ok' : 'bg-text-3'}`} />
                    <button className="p-1 hover:bg-surface-3 rounded text-text-3 hover:text-text-1">
                      <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" /></svg>
                    </button>
                  </div>
                </div>
              ))}
              <div className="pt-3 border-t border-border-subtle">
                <div className="flex justify-between text-body font-medium mb-1">
                  <span>{t('label.size')}</span>
                  <span>{totalSize.toFixed(1)} MB</span>
                </div>
                <div className="text-caption text-text-2">{mods.length} модов в сборке</div>
              </div>
            </div>
          </div>

          <div className="bg-err/5 border border-err/10 rounded-card p-4">
            <div className="flex items-start gap-2">
              <AlertTriangle className="mt-0.5 text-err" />
              <div className="text-body-sm text-err">
                Предупреждение: мод «Jei» не совместим с выбранным загрузчиком Fabric.
              </div>
            </div>
          </div>
        </div>

        {/* Center: Add from library */}
        <div className="lg:col-span-6 space-y-4">
          <div className="bg-surface border border-border-strong rounded-card p-4">
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-h3">Добавить из библиотеки</h3>
              <Button variant="secondary" size="sm" onClick={() => {}}>
                <Plus size={14} className="mr-1" /> Добавить все совместимые
              </Button>
            </div>
            <SearchInput placeholder="Поиск модов…" onSearch={() => {}} className="w-full mb-4" />
            <SegmentedControl
              options={[
                { value: 'modrinth', label: 'Modrinth' },
                { value: 'curseforge', label: 'CurseForge' },
              ]}
              value="modrinth"
              onChange={() => {}}
              className="w-full"
            />
            <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
              {[1, 2, 3].map((i) => (
                <div key={i} className="bg-surface-2 border border-border-subtle rounded-control p-3">
                  <div className="flex items-center gap-3 mb-2">
                    <div className="w-8 h-8 bg-surface rounded-control flex items-center justify-center text-text-2">M</div>
                    <div className="flex-1">
                      <div className="text-body font-medium truncate">Mod {i}</div>
                      <div className="text-caption text-text-2">Fabric · 1.20.4</div>
                    </div>
                    <Button variant="ghost" size="sm" onClick={() => {}}>
                      <Plus size={14} />
                    </Button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>

        {/* Right: Build settings */}
        <div className="lg:col-span-2 space-y-4">
          <div className="bg-surface border border-border-strong rounded-card p-4">
            <h3 className="text-h3 mb-3">Параметры сборки</h3>
            <div className="space-y-3">
              <div>
                <label className="text-label text-text-2 block mb-1">Название сборки</label>
                <input type="text" className="w-full px-3 py-2 bg-surface-2 border border-border-subtle rounded-control text-text-1 focus:outline-none focus:ring-2 focus:ring-focus" placeholder="Моя сборка" />
              </div>
              <div>
                <label className="text-label text-text-2 block mb-1">Версия сборки</label>
                <input type="text" className="w-full px-3 py-2 bg-surface-2 border border-border-subtle rounded-control text-text-1 focus:outline-none focus:ring-2 focus:ring-focus" placeholder="1.0.0" />
              </div>
              <div>
                <label className="text-label text-text-2 block mb-1">Версия Minecraft</label>
                <select className="w-full px-3 py-2 bg-surface-2 border border-border-subtle rounded-control text-text-1 focus:outline-none focus:ring-2 focus:ring-focus">
                  <option>1.20.4</option>
                  <option>1.20.1</option>
                  <option>1.19.4</option>
                </select>
              </div>
              <div>
                <label className="text-label text-text-2 block mb-1">Загрузчик</label>
                <select className="w-full px-3 py-2 bg-surface-2 border border-border-subtle rounded-control text-text-1 focus:outline-none focus:ring-2 focus:ring-focus">
                  <option>Fabric</option>
                  <option>Forge</option>
                  <option>NeoForge</option>
                  <option>Quilt</option>
                </select>
              </div>
              <div>
                <label className="text-label text-text-2 block mb-1">Описание</label>
                <textarea rows={3} className="w-full px-3 py-2 bg-surface-2 border border-border-subtle rounded-control text-text-1 focus:outline-none focus:ring-2 focus:ring-focus" placeholder="Описание сборки…" />
              </div>
            </div>
          </div>

          <div className="bg-surface border border-border-strong rounded-card p-4">
            <h3 className="text-h3 mb-3">Коврик</h3>
            <div className="flex items-center justify-center h-24 bg-surface-2 rounded-card border-2 border-dashed border-border-subtle mb-3">
              <span className="text-text-3">PNG 256×256</span>
            </div>
            <Button variant="secondary" size="sm" className="w-full" onClick={() => {}}>
              Загрузить изображение
            </Button>
          </div>
        </div>
      </div>

      {activeTab === 'library' && (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
          <Skeleton width="100%" height="200px" className="mb-3" />
          <Skeleton width="100%" height="200px" className="mb-3" />
          <Skeleton width="100%" height="200px" className="mb-3" />
          <Skeleton width="100%" height="200px" className="mb-3" />
        </div>
      )}

      {activeTab === 'settings' && (
        <div className="bg-surface border border-border-strong rounded-card p-6">
          <h3 className="text-h3 mb-4">Настройки экспорта</h3>
          <div className="space-y-3">
            <div className="flex items-center justify-between">
              <span className="text-body text-text-1">Формат экспорта</span>
              <SegmentedControl
                options={[
                  { value: 'mrpack', label: '.mrpack' },
                  { value: 'zip', label: '.zip' },
                ]}
                value="mrpack"
                onChange={() => {}}
              />
            </div>
            <div className="flex items-center justify-between">
              <span className="text-body text-text-1">Включить overrides</span>
              <span className="w-8 h-4 bg-surface-2 rounded-full relative">
                <span className="w-3 h-3 bg-accent absolute right-1 top-0.5 rounded-full" />
              </span>
            </div>
          </div>
          <div className="mt-6 flex gap-2">
            <Button variant="secondary" onClick={() => setShowExportModal(true)}>
              <Download size={18} className="mr-2" /> Экспортировать
            </Button>
            <Button variant="primary" onClick={() => {}}>
              <Package size={18} className="mr-2" /> Установить
            </Button>
          </div>
        </div>
      )}

      {showExportModal && (
        <Modal isOpen onClose={() => setShowExportModal(false)} size="m" title="Экспортировать модпак">
          <div className="space-y-4">
            <div className="flex items-center justify-between">
              <span className="text-body text-text-1">Формат</span>
              <select className="px-3 py-2 bg-surface border border-border-strong rounded-control text-text-1 focus:outline-none focus:ring-2 focus:ring-focus">
                <option>.mrpack</option>
                <option>.zip</option>
              </select>
            </div>
            <div className="flex gap-2 justify-end">
              <Button variant="ghost" size="sm" onClick={() => setShowExportModal(false)}>Отмена</Button>
              <Button variant="primary" size="sm" onClick={() => setShowExportModal(false)}>Экспортировать</Button>
            </div>
          </div>
        </Modal>
      )}
    </div>
  );
}

function AlertTriangle({ className = '' }: { className?: string }) {
  return (
    <svg className={className} fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
    </svg>
  );
}
