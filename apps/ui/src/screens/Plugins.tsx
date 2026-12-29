import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Plus, Plug, Download, Folder, Trash2, EyeOff, Eye } from 'lucide-react';
import { Button } from '../components/Button';
import { EmptyState } from '../components/basic';
import { Badge } from '../components/basic';
import { SearchInput } from '../components/basic';
import { Modal } from '../components/basic';
import { Skeleton } from '../components/basic';
import { Switch } from '../components/basic';

export default function Plugins() {
  const { t } = useTranslation();
  const [search, setSearch] = useState('');
  const [showInstallModal, setShowInstallModal] = useState(false);

  const plugins = [
    { id: '1', name: 'Auto-Updater', author: 'MC-Rux Team', version: '1.0.0', enabled: true, description: 'Автоматическое обновление лаунчера и модов' },
    { id: '2', name: 'Discord Rich Presence', author: 'Community', version: '0.5.2', enabled: false, description: 'Показ текущего статуса в Discord' },
    { id: '3', name: 'Custom Themes', author: 'MC-Rux Team', version: '2.1.0', enabled: true, description: 'Дополнительные темы оформления' },
    { id: '4', name: 'Backup Manager', author: 'Community', version: '1.3.0', enabled: false, description: 'Резервное копирование инстансов', error: 'Ошибка загрузки' },
  ];

  return (
    <div className="max-w-6xl mx-auto space-y-6">
      <div className="flex flex-col lg:flex-row lg:items-start justify-between gap-4">
        <div>
          <h1 className="text-display-h1">{t('nav.plugins')}</h1>
          <p className="text-body-sm text-text-2 mt-1">Расширяйте возможности лаунчера с помощью плагинов</p>
        </div>
        <div className="flex gap-2">
          <Button variant="secondary" size="sm" onClick={() => {}}>
            <Folder size={16} className="mr-1" /> Открыть папку плагинов
          </Button>
          <Button variant="primary" size="sm" onClick={() => setShowInstallModal(true)}>
            <Plus size={16} className="mr-1" /> Установить из файла
          </Button>
        </div>
      </div>

      <div className="bg-warn/10 border border-warn/20 rounded-control p-3 mb-4">
        <div className="flex items-start gap-2">
          <span className="mt-0.5 text-warn">⚠</span>
          <span className="text-body-sm text-warn">Плагины расширяют лаунчер. Устанавливайте только доверенные плагины.</span>
        </div>
      </div>

      <div className="bg-surface border border-border-strong rounded-card p-4">
        <SearchInput placeholder="Поиск плагинов…" onSearch={setSearch} className="w-full lg:w-96" />
      </div>

      <div className="flex flex-col lg:flex-row gap-4">
        <div className="flex-1 min-w-0">
          <div className="space-y-2">
            {plugins.map((plugin) => (
              <div key={plugin.id} className="flex items-center justify-between p-3 bg-surface-2 rounded-control hover:bg-surface-3 transition-state">
                <div className="flex items-center gap-3">
                  <div className="w-10 h-10 bg-surface rounded-control flex items-center justify-center text-text-2">
                    <span className="text-lg font-bold">{plugin.name.charAt(0).toUpperCase()}</span>
                  </div>
                  <div>
                    <div className="text-body font-medium">{plugin.name}</div>
                    <div className="flex items-center gap-1 text-caption text-text-2">
                      <span>{plugin.author}</span>
                      <span>·</span>
                      <span>{plugin.version}</span>
                    </div>
                    <div className="text-body-sm text-text-2 mt-1 line-clamp-1">{plugin.description}</div>
                  </div>
                </div>
                <div className="flex items-center gap-2">
                  <div className="flex items-center gap-1">
                    <span className={`w-2 h-2 rounded-full ${plugin.enabled ? 'bg-ok' : 'bg-text-3'}`} />
                    <span className="text-caption text-text-2">{plugin.enabled ? 'Включён' : 'Выключен'}</span>
                  </div>
                  <Switch checked={plugin.enabled} onChange={() => {}} />
                  <button className="p-1 hover:bg-err/10 rounded text-text-3 hover:text-err" title="Удалить">
                    <Trash2 size={16} />
                  </button>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>

      {showInstallModal && (
        <Modal isOpen onClose={() => setShowInstallModal(false)} size="m" title="Установить плагин из файла">
          <div className="space-y-4">
            <div>
              <label className="text-label text-text-2 block mb-1">Выберите файл плагина</label>
              <div className="border border-border-subtle border-dashed rounded-control p-6 text-center text-text-2 hover:text-text-1 transition-state">
                <Download size={24} className="mx-auto mb-2 text-text-3" />
                <div>Перетащите файл или нажмите для выбора</div>
                <div className="text-caption text-text-3 mt-1">Поддерживаемые форматы: .zip, .jar, .js</div>
              </div>
            </div>
            <div className="bg-surface-2 border border-border-subtle rounded-control p-3 mb-4">
              <div className="flex items-start gap-2 text-body-sm text-text-2">
                <span className="mt-0.5 text-text-3">ℹ</span>
                <div>Перед установкой будет показана проверка манифеста и список разрешений плагина.</div>
              </div>
            </div>
            <div className="flex gap-2 justify-end">
              <Button variant="ghost" size="sm" onClick={() => setShowInstallModal(false)}>Отмена</Button>
              <Button variant="primary" size="sm" onClick={() => setShowInstallModal(false)}>Установить</Button>
            </div>
          </div>
        </Modal>
      )}
    </div>
  );
}
