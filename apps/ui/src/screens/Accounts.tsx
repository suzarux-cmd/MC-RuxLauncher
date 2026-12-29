import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { User, Plus, Trash2, Edit2, Check, ChevronRight } from 'lucide-react';
import { Button } from '../components/Button';
import { EmptyState } from '../components/basic';
import { Badge } from '../components/basic';
import { Modal } from '../components/basic';
import { Avatar } from '../components/basic';
import { SearchInput } from '../components/basic';

export default function Accounts() {
  const { t } = useTranslation();
  const [search, setSearch] = useState('');
  const [showAddModal, setShowAddModal] = useState(false);

  const accounts = [
    { id: '1', name: 'Player1', active: true, uuid: '00000000-0000-0000-0000-000000000001' },
    { id: '2', name: 'Игрок2', active: false, uuid: '00000000-0000-0000-0000-000000000002' },
    { id: '3', name: '玩家3', active: false, uuid: '00000000-0000-0000-0000-000000000003' },
  ];

  return (
    <div className="max-w-5xl mx-auto space-y-6">
      <div className="bg-warn/10 border border-warn/20 rounded-control p-4 mb-2">
        <div className="flex items-start gap-2">
          <span className="mt-0.5 text-warn">ℹ</span>
          <span className="text-body-sm text-warn">{t('accounts.offline_banner')}</span>
        </div>
      </div>

      <div className="flex flex-col lg:flex-row lg:items-start justify-between gap-4">
        <div>
          <h1 className="text-display-h1">{t('accounts.title')}</h1>
          <p className="text-body-sm text-text-2 mt-1">Офлайн-аккаунты хранятся только на этом устройстве</p>
        </div>
        <Button variant="primary" onClick={() => setShowAddModal(true)} className="w-auto">
          <Plus size={18} className="mr-2" /> {t('accounts.add_account')}
        </Button>
      </div>

      <div className="bg-surface border border-border-strong rounded-card p-4">
        <SearchInput placeholder="Поиск аккаунтов…" onSearch={setSearch} className="w-full lg:w-96" />
      </div>

      {accounts.length === 0 ? (
        <EmptyState
          title={t('accounts.no_accounts')}
          subtitle="Добавьте первый офлайн-аккаунт для запуска игры"
          action={
            <Button variant="primary" onClick={() => setShowAddModal(true)}>
              {t('accounts.add_account')}
            </Button>
          }
        />
      ) : (
        <div className="space-y-2">
          {accounts.map((acc) => (
            <div key={acc.id} className="flex items-center justify-between p-4 bg-surface-2 rounded-control border border-border-subtle hover:bg-surface-3 transition-state">
              <div className="flex items-center gap-3">
                <Avatar size="md" src="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='64' height='64' viewBox='0 0 64 64'%3E%3Crect width='64' height='64' fill='%23171d20'/%3E%3Ccircle cx='32' cy='32' r='20' fill='%236cc94a'/%3E%3C/svg%3E" alt="" />
                <div>
                  <div className="text-body font-medium">{acc.name}</div>
                  <div className="text-caption text-text-2">{acc.uuid}</div>
                </div>
              </div>
              <div className="flex items-center gap-2">
                {acc.active && (
                  <Badge variant="success" className="text-[10px]">{t('accounts.active')}</Badge>
                )}
                <Button variant="ghost" size="sm" onClick={() => {}}>
                  <Check size={14} className={acc.active ? 'text-ok' : 'text-text-2'} />
                  {acc.active ? t('accounts.active') : t('accounts.set_active')}
                </Button>
                <Button variant="ghost" size="sm" onClick={() => {}}>
                  <Edit2 size={14} />
                </Button>
                <Button variant="danger" size="sm" onClick={() => {}}>
                  <Trash2 size={14} />
                </Button>
              </div>
            </div>
          ))}
        </div>
      )}

      {showAddModal && (
        <Modal isOpen onClose={() => setShowAddModal(false)} size="m" title={t('accounts.add_account')}>
          <div className="space-y-4">
            <div>
              <label className="text-label text-text-2 block mb-1">{t('label.nickname')}</label>
              <input
                type="text"
                className="w-full px-3 py-2 bg-surface border border-border-strong rounded-control text-text-1 focus:outline-none focus:ring-2 focus:ring-focus"
                placeholder={t('onboarding.nick_placeholder')}
              />
              <p className="text-caption text-text-3 mt-1">{t('onboarding.account_hint')}</p>
            </div>
            <div>
              <label className="text-label text-text-2 block mb-1">Скин (PNG, 64×64)</label>
              <div className="border border-border-subtle border-dashed rounded-control p-4 text-center">
                <Plus size={20} className="mx-auto mb-2 text-text-3" />
                <div className="text-body-sm text-text-2">Загрузить скин</div>
              </div>
            </div>
            <div className="flex gap-2 justify-end">
              <Button variant="ghost" size="sm" onClick={() => setShowAddModal(false)}>{t('btn.cancel')}</Button>
              <Button variant="primary" size="sm" onClick={() => setShowAddModal(false)}>{t('btn.save')}</Button>
            </div>
          </div>
        </Modal>
      )}
    </div>
  );
}
