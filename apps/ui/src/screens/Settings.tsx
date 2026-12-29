import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Globe, Palette, Monitor, Download, Info, HardDrive, Cpu, Cloud } from 'lucide-react';
import { Button } from '../components/Button';
import { SegmentedControl } from '../components/basic';
import { Switch } from '../components/basic';
import { Tabs } from '../components/basic';
import { Badge } from '../components/basic';
import { Modal } from '../components/basic';
import { Banner } from '../components/basic';

const ACCENT_COLORS: [string, string][] = [
  ['grass', '#6cc94a'],
  ['diamond', '#63d2f2'],
  ['gold', '#f4c552'],
  ['redstone', '#e85b46'],
  ['amethyst', '#b592ff'],
  ['copper', '#e09962'],
];

export default function Settings() {
  const { t, i18n } = useTranslation();
  const [activeCategory, setActiveCategory] = useState<'general' | 'appearance' | 'game' | 'downloads' | 'about'>('general');
  const [theme, setTheme] = useState<'deepslate' | 'birch'>('deepslate');
  const [accent, setAccent] = useState<'grass' | 'diamond' | 'gold' | 'redstone' | 'amethyst' | 'copper'>('grass');
  const [animations, setAnimations] = useState(true);
  const [language, setLanguage] = useState('ru');
  const [javaPath, setJavaPath] = useState('');
  const [memory, setMemory] = useState(4096);
  const [gameDir, setGameDir] = useState('');
  const [saved, setSaved] = useState(false);

  const categories = [
    { id: 'general', label: t('settings.general'), icon: <Globe size={18} /> },
    { id: 'appearance', label: t('settings.appearance'), icon: <Palette size={18} /> },
    { id: 'game', label: t('settings.game'), icon: <HardDrive size={18} /> },
    { id: 'downloads', label: t('settings.downloads'), icon: <Download size={18} /> },
    { id: 'about', label: t('settings.about'), icon: <Info size={18} /> },
  ];

  const handleSave = () => {
    setSaved(true);
    setTimeout(() => setSaved(false), 1500);
  };

  const handleLanguageChange = (lng: string) => {
    i18n.changeLanguage(lng);
    setLanguage(lng);
    handleSave();
  };

  const handleThemeChange = (t: 'deepslate' | 'birch') => {
    setTheme(t);
    document.documentElement.setAttribute('data-theme', t);
    handleSave();
  };

  const handleAccentChange = (a: string) => {
    setAccent(a as any);
    document.documentElement.setAttribute('data-accent', a);
    handleSave();
  };

  return (
    <div className="max-w-5xl mx-auto space-y-6">
      <h1 className="text-display-h1">{t('settings.title')}</h1>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        {/* Left: Category navigation */}
        <div className="lg:col-span-3 space-y-1">
          <div className="bg-surface border border-border-strong rounded-card p-4">
            {categories.map((cat) => (
              <button
                key={cat.id}
                onClick={() => setActiveCategory(cat.id as any)}
                className={`w-full flex items-center gap-3 px-3 py-2.5 rounded-control transition-state text-left ${
                  activeCategory === cat.id
                    ? 'bg-accent text-accent-on'
                    : 'text-text-2 hover:text-text-1 hover:bg-surface-2'
                }`}
              >
                {cat.icon}
                <span className="text-body font-medium">{cat.label}</span>
              </button>
            ))}
          </div>
        </div>

        {/* Right: Content */}
        <div className="lg:col-span-9 space-y-6 max-w-2xl">
          {activeCategory === 'general' && (
            <div className="space-y-5">
              <h2 className="text-h3">{t('settings.general')}</h2>
              <div className="bg-surface-2 border border-border-subtle rounded-card p-4 space-y-4">
                <div>
                  <label className="text-label text-text-2 block mb-2">{t('settings.language')}</label>
                  <SegmentedControl
                    options={[
                      { value: 'ru', label: 'Русский' },
                      { value: 'en', label: 'English' },
                      { value: 'zh', label: '中文' },
                    ]}
                    value={language}
                    onChange={handleLanguageChange}
                  />
                </div>
                <div className="flex items-center justify-between pt-3 border-t border-border-subtle">
                  <span className="text-body text-text-1">{t('settings.saved')}</span>
                  {saved && <Badge variant="success" className="text-[10px]">{t('settings.saved')}</Badge>}
                </div>
              </div>
            </div>
          )}

          {activeCategory === 'appearance' && (
            <div className="space-y-5">
              <h2 className="text-h3">{t('settings.appearance')}</h2>
              <div className="bg-surface-2 border border-border-subtle rounded-card p-4 space-y-4">
                <div>
                  <label className="text-label text-text-2 block mb-2">{t('settings.theme')}</label>
                  <div className="flex gap-3">
                    <button
                      onClick={() => handleThemeChange('deepslate')}
                      className={`w-20 h-12 rounded-control border-2 transition-state ${
                        theme === 'deepslate' ? 'border-accent bg-surface-3' : 'border-border-subtle'
                      }`}
                    >
                      <div className="h-6 w-full bg-[#101417] rounded-t-control"></div>
                      <div className="text-[10px] text-text-2 text-center mt-1">Deepslate</div>
                    </button>
                    <button
                      onClick={() => handleThemeChange('birch')}
                      className={`w-20 h-12 rounded-control border-2 transition-state ${
                        theme === 'birch' ? 'border-accent bg-surface-3' : 'border-border-subtle'
                      }`}
                    >
                      <div className="h-6 w-full bg-[#edf1ea] rounded-t-control"></div>
                      <div className="text-[10px] text-text-2 text-center mt-1">Birch</div>
                    </button>
                  </div>
                </div>
                <div>
                  <label className="text-label text-text-2 block mb-2">{t('settings.accent')}</label>
                  <div className="flex gap-2">
                    {ACCENT_COLORS.map(([key, color]) => (
                      <button
                        key={key}
                        onClick={() => handleAccentChange(key as any)}
                        className={`w-10 h-10 rounded-full border-2 transition-state ${
                          accent === key ? 'border-white shadow-[0_0_0_2px_rgba(255,255,255,0.5)]' : 'border-transparent'
                        }`}
                        style={{ backgroundColor: color }}
                        aria-label={key}
                      />
                    ))}
                  </div>
                </div>
                <div className="flex items-center gap-3 pt-3 border-t border-border-subtle">
                  <Switch checked={animations} onChange={setAnimations} />
                  <span className="text-body text-text-1">{t('settings.disable_animations')}</span>
                </div>
              </div>
            </div>
          )}

          {activeCategory === 'game' && (
            <div className="space-y-5">
              <h2 className="text-h3">{t('settings.game')}</h2>
              <div className="bg-surface-2 border border-border-subtle rounded-card p-4 space-y-4">
                <div>
                  <label className="text-label text-text-2 block mb-2">{t('settings.java_path')}</label>
                  <div className="flex gap-2">
                    <input
                      type="text"
                      value={javaPath}
                      onChange={(e) => setJavaPath(e.target.value)}
                      className="flex-1 px-3 py-2 bg-surface border border-border-strong rounded-control text-text-1 focus:outline-none focus:ring-2 focus:ring-focus"
                      placeholder="/usr/lib/jvm/java-17-openjdk"
                    />
                    <Button variant="secondary" size="sm" onClick={() => {}}>
                      Обзор
                    </Button>
                    <Button variant="ghost" size="sm" onClick={() => {}}>
                      <Cpu size={16} className="mr-1" /> {t('settings.java_detect')}
                    </Button>
                  </div>
                  <div className="flex items-center gap-2 mt-2">
                    <span className="w-2 h-2 rounded-full bg-ok"></span>
                    <span className="text-body-sm text-ok">{t('settings.java_found')}</span>
                  </div>
                </div>
                <div>
                  <label className="text-label text-text-2 block mb-2">{t('settings.memory')}</label>
                  <div className="flex items-center gap-3">
                    <input
                      type="range"
                      min="1024"
                      max="32768"
                      step="256"
                      value={memory}
                      onChange={(e) => setMemory(parseInt(e.target.value))}
                      className="w-full accent-accent"
                    />
                    <span className="text-body font-medium text-text-1">{memory} MB</span>
                  </div>
                  <div className="text-caption text-text-3">Рекомендовано: 4096 MB (макс: RAM − 1024 MB)</div>
                </div>
                <div>
                  <label className="text-label text-text-2 block mb-2">{t('settings.game_dir')}</label>
                  <div className="flex gap-2">
                    <input
                      type="text"
                      value={gameDir}
                      onChange={(e) => setGameDir(e.target.value)}
                      className="flex-1 px-3 py-2 bg-surface border border-border-strong rounded-control text-text-1 focus:outline-none focus:ring-2 focus:ring-focus"
                      placeholder="~/.minecraft"
                    />
                    <Button variant="ghost" size="sm" onClick={() => {}}>
                      <HardDrive size={16} className="mr-1" /> {t('btn.open_folder')}
                    </Button>
                  </div>
                </div>
                <div className="pt-3 border-t border-border-subtle">
                  <label className="text-label text-text-2 block mb-2">JVM-аргументы (дополнительно)</label>
                  <textarea
                    rows={3}
                    className="w-full px-3 py-2 bg-surface border border-border-strong rounded-control text-text-1 focus:outline-none focus:ring-2 focus:ring-focus"
                    placeholder="-Xmx4G -XX:+UseG1GC"
                  />
                </div>
              </div>
            </div>
          )}

          {activeCategory === 'downloads' && (
            <div className="space-y-5">
              <h2 className="text-h3">{t('settings.downloads')}</h2>
              <div className="bg-surface-2 border border-border-subtle rounded-card p-4 space-y-4">
                <div>
                  <label className="text-label text-text-2 block mb-2">{t('settings.parallel_downloads')}</label>
                  <SegmentedControl
                    options={[
                      { value: '2', label: '2' },
                      { value: '4', label: '4' },
                      { value: '8', label: '8' },
                    ]}
                    value="4"
                    onChange={() => {}}
                  />
                </div>
                <div className="flex items-center justify-between pt-3 border-t border-border-subtle">
                  <div>
                    <div className="text-body text-text-1">{t('settings.cache_size')}</div>
                    <div className="text-caption text-text-2">0 MB</div>
                  </div>
                  <Button variant="danger" size="sm" onClick={() => {}}>
                    <Cloud size={14} className="mr-1" /> {t('settings.clear_cache')}
                  </Button>
                </div>
              </div>
            </div>
          )}

          {activeCategory === 'about' && (
            <div className="space-y-5">
              <h2 className="text-h3">{t('settings.about')}</h2>
              <div className="bg-surface-2 border border-border-subtle rounded-card p-6 text-center">
                <div className="w-16 h-16 bg-accent rounded-lg flex items-center justify-center mx-auto mb-4">
                  <svg className="w-8 h-8 text-accent-on" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M12 6V4m0 2a2 2 0 100 4m0 4a2 2 0 100 4m0-4v2m0-6V4m0 6V4m0 6v2m0-6h2m-2 4h2m-2 4h2m-2 4h2m-2 4h2M6 12a2 2 0 110-4 2 2 0 010 4zM12 12a2 2 0 110-4 2 2 0 010 4zM18 12a2 2 0 110-4 2 2 0 010 4z" />
                  </svg>
                </div>
                <div className="text-body font-medium text-text-1">MC-RuxLauncher</div>
                <div className="text-caption text-text-2 mt-1">v0.1-Legacy</div>
                <div className="text-caption text-text-3 mt-2">Современный лаунчер Minecraft с офлайн-аккаунтами, модпаками и интеграцией Modrinth/CurseForge.</div>
                <div className="mt-6 flex gap-4 justify-center">
                  <Button variant="ghost" size="sm" onClick={() => {}}>
                    <HardDrive size={16} className="mr-1" /> {t('settings.open_logs')}
                  </Button>
                  <Button variant="ghost" size="sm" onClick={() => {}}>
                    <Globe size={16} className="mr-1" /> {t('settings.github')}
                  </Button>
                </div>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
