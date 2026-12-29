import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Play, Palette, User, ChevronRight, ArrowLeft } from 'lucide-react';
import { Button } from '../components/Button';
import { Badge } from '../components/basic';
import { ProgressBar } from '../components/basic';

type Step = 'language' | 'theme' | 'account';

const THEMES = [
  { id: 'deepslate', label: 'Deepslate (тёмная)', preview: '#101417' },
  { id: 'birch', label: 'Birch (светлая)', preview: '#edf1ea' },
];

const ACCENTS = [
  { id: 'grass', label: 'Трава', color: '#6cc94a' },
  { id: 'diamond', label: 'Алмаз', color: '#63d2f2' },
  { id: 'gold', label: 'Золото', color: '#f4c552' },
  { id: 'redstone', label: 'Редстоун', color: '#e85b46' },
  { id: 'amethyst', label: 'Аметист', color: '#b592ff' },
  { id: 'copper', label: 'Медь', color: '#e09962' },
];

export default function Welcome() {
  const { t, i18n } = useTranslation();
  const [step, setStep] = useState<Step>('language');
  const [language, setLanguage] = useState('ru');
  const [theme, setTheme] = useState('deepslate');
  const [accent, setAccent] = useState('grass');
  const [nickname, setNickname] = useState('');

  const isValidNick = /^[\p{L}\p{N}_]{3,16}$/u.test(nickname);
  const progress = step === 'language' ? 33 : step === 'theme' ? 66 : 100;

  const handleLanguageChange = (lng: string) => {
    setLanguage(lng);
    i18n.changeLanguage(lng);
  };

  const handleNext = () => {
    if (step === 'language') setStep('theme');
    else if (step === 'theme') setStep('account');
    else {
      // Complete onboarding
      document.documentElement.setAttribute('data-theme', theme);
      document.documentElement.setAttribute('data-accent', accent);
      window.location.hash = '#/home';
    }
  };

  const handleBack = () => {
    if (step === 'theme') setStep('language');
    else if (step === 'account') setStep('theme');
  };

  return (
    <div className="flex h-full w-full bg-app">
      <div className="flex-1 flex flex-col p-12 max-w-2xl mx-auto">
        <div className="mb-8">
          <div className="flex items-center gap-2 text-label text-text-2 mb-2">
            <span className="w-6 h-6 bg-surface-2 rounded-control flex items-center justify-center text-accent font-bold">
              {step === 'language' ? '1' : step === 'theme' ? '2' : '3'}
            </span>
            <span>
              {step === 'language' ? t('onboarding.step_language') : step === 'theme' ? t('onboarding.step_theme') : t('onboarding.step_account')}
            </span>
          </div>
          <ProgressBar value={progress} className="h-1.5" />
        </div>

        {step === 'language' && (
          <div className="text-center space-y-8">
            <h1 className="text-display-h1">{t('onboarding.title')}</h1>
            <p className="text-body-lg text-text-2">{t('onboarding.subtitle')}</p>
            <div className="flex flex-col gap-3 items-center">
              {[
                { value: 'ru', label: 'Русский', flag: '🇷🇺' },
                { value: 'en', label: 'English', flag: '🇺🇸' },
                { value: 'zh', label: '中文', flag: '🇨🇳' },
              ].map((lang) => (
                <button
                  key={lang.value}
                  onClick={() => handleLanguageChange(lang.value)}
                  className={`w-48 h-16 rounded-card flex items-center gap-3 px-4 border transition-state ${
                    language === lang.value
                      ? 'border-accent bg-surface-3 text-text-1'
                      : 'border-border-subtle hover:border-border-strong hover:text-text-1'
                  }`}
                >
                  <span className="text-2xl">{lang.flag}</span>
                  <span className="text-body font-medium">{lang.label}</span>
                </button>
              ))}
            </div>
            <div className="mt-8 flex gap-2 justify-center">
              <Button variant="ghost" size="sm" onClick={() => { window.location.hash = '#/home'; }}>
                {t('onboarding.skip')}
              </Button>
              <Button variant="primary" size="sm" onClick={handleNext} disabled={!language}>
                {t('btn.next')}
              </Button>
            </div>
          </div>
        )}

        {step === 'theme' && (
          <div className="space-y-8">
            <h1 className="text-display-h1">{t('onboarding.step_theme')}</h1>
            <p className="text-body-lg text-text-2">Выберите тему оформления и акцентный цвет</p>
            <div className="grid grid-cols-2 gap-4">
              {THEMES.map((th) => (
                <button
                  key={th.id}
                  onClick={() => setTheme(th.id)}
                  className={`flex flex-col items-center gap-3 p-4 rounded-card border transition-state ${
                    theme === th.id
                      ? 'border-accent bg-surface-3 text-text-1'
                      : 'border-border-subtle text-text-2 hover:border-border-strong hover:text-text-1'
                  }`}
                >
                  <div className="w-16 h-12 rounded-control" style={{ backgroundColor: th.preview }} />
                  <span className="text-body font-medium">{th.label}</span>
                </button>
              ))}
            </div>
            <div>
              <p className="text-label text-text-2 mb-3">Акцентный цвет</p>
              <div className="flex gap-3">
                {ACCENTS.map((ac) => (
                  <button
                    key={ac.id}
                    onClick={() => setAccent(ac.id)}
                    className={`w-10 h-10 rounded-full border-2 transition-state ${
                      accent === ac.id ? 'border-white shadow-[0_0_0_2px_rgba(255,255,255,0.5)]' : 'border-transparent'
                    }`}
                    style={{ backgroundColor: ac.color }}
                    aria-label={ac.label}
                  />
                ))}
              </div>
            </div>
            <div className="mt-8 flex gap-2 justify-between">
              <Button variant="ghost" size="sm" onClick={handleBack} disabled={step !== 'theme' && step !== 'account'}>
                <ArrowLeft size={16} className="mr-1" /> {t('btn.back')}
              </Button>
              <Button variant="primary" size="sm" onClick={handleNext}>
                {t('btn.next')} <ChevronRight size={16} className="ml-1" />
              </Button>
            </div>
          </div>
        )}

        {step === 'account' && (
          <div className="space-y-8">
            <h1 className="text-display-h1">{t('onboarding.step_account')}</h1>
            <p className="text-body-lg text-text-2">{t('onboarding.account_hint')}</p>
            <div className="space-y-4">
              <div>
                <label className="text-label text-text-2 block mb-2">{t('label.nickname')}</label>
                <input
                  type="text"
                  value={nickname}
                  onChange={(e) => setNickname(e.target.value)}
                  className="w-full px-4 py-3 bg-surface border border-border-strong rounded-control text-text-1 focus:outline-none focus:ring-2 focus:ring-focus"
                  placeholder={t('onboarding.nick_placeholder')}
                />
                {!nickname && !isValidNick && nickname.length > 0 && (
                  <p className="text-caption text-err mt-1">{t('onboarding.nick_invalid')}</p>
                )}
              </div>
              <div className="flex items-center gap-3">
                <div className="w-12 h-12 bg-surface-2 rounded-control flex items-center justify-center text-text-2">
                  <span className="text-lg font-bold">{nickname.charAt(0).toUpperCase() || '?'}</span>
                </div>
                <span className="text-body-sm text-text-2">{nickname || 'Аватар будет сгенерирован из ника'}</span>
              </div>
            </div>
            <div className="mt-8 flex gap-2 justify-between">
              <Button variant="ghost" size="sm" onClick={handleBack}>
                <ArrowLeft size={16} className="mr-1" /> {t('btn.back')}
              </Button>
              <Button variant="primary" size="sm" disabled={!isValidNick || !nickname} onClick={handleNext}>
                {t('onboarding.start')}
              </Button>
            </div>
          </div>
        )}
      </div>

      <div className="hidden lg:flex w-1/3 bg-sidebar border-r border-border-subtle flex-col justify-center items-center p-12">
        <div className="w-32 h-32 bg-surface rounded-full flex items-center justify-center mb-8">
          <Play size={48} className="text-accent" />
        </div>
        <h2 className="text-display-h2 text-text-1 mb-4 text-center">{t('app.name')}</h2>
        <p className="text-body text-text-2 text-center mb-8">{t('app.tagline')}</p>
        <div className="space-y-3 text-center">
          <div className="flex items-center justify-center gap-2 text-text-2">
            <Play size={14} className="text-text-1" />
            <span>{t('home.title')}</span>
          </div>
          <div className="flex items-center justify-center gap-2 text-text-2">
            <Palette size={14} className="text-text-1" />
            <span>{t('settings.appearance')}</span>
          </div>
          <div className="flex items-center justify-center gap-2 text-text-2">
            <User size={14} className="text-text-1" />
            <span>{t('accounts.title')}</span>
          </div>
        </div>
      </div>
    </div>
  );
}
