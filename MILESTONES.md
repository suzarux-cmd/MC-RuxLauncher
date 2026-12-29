# MC-RuxLauncher v0.1-Legacy — Milestone-план

Утверждённый стек: **Java 17+ (Gradle) ядро + Tauri 2 + React UI через IPC (JSON-RPC stdin/stdout)**.
Версия: `0.1.0-Legacy`. Каждый этап утверждается lead перед началом.

## Этапы

| # | Этап | Владелец | Участники | Результат / критерий готовности | Оценка |
|---|------|----------|-----------|---------------------------------|--------|
| M0 | Исследование и источники | agent-analyst | agent-engineer (валидация API) | ✅ Закрыт — docs/research/analyst-report.md: 11 лаунчеров (MIT/Apache/GPL), API Modrinth v2 + CurseForge v1, форматы .mrpack и CF zip, реиспользуемые компоненты | 1 день |
| M1 | Каркас и ядро архитектуры | agent-engineer | — | Модульный Gradle-проект (модули из settings.gradle.kts), IPC-контракт ядра, `docs/ARCHITECTURE.md`, зелёная сборка `gradle build` | 2–3 дня (каркас частично готов) |
| M2 | Дизайн-система и UI | agent-designer (спека) → agent-ui-coder (реализация) | — | DESIGN.md (готов); Tauri 2 + React: AppShell/TitleBar/NavRail, дизайн-токены (Deepslate/Birch, акценты), экраны P0 по DESIGN.md §10: Onboarding, Home + Launch Block, Instances, Accounts, Settings, Mods, состояния (skeleton/empty/error); i18n ru/en/zh | 3–4 дня |
| M3 | Реализация ядра лаунчера | agent-engineer | agent-security | version-manager (Mojang manifest, установка, запуск), account-manager (офлайн-аккаунты, дет. UUID), modrinth-client, curseforge-client, resource-manager, modpack-builder, plugin-system, i18n, launcher + интеграция security-модуля (HostPolicy, SecureHttpClient, SafePath, ModIntegrity, SafeZipExtractor, VersionChecker) | 4–6 дней |
| M4 | Интеграция UI ↔ ядро (IPC) | agent-ui-coder + agent-engineer | — | JSON-RPC stdin/stdout; e2e: онбординг → аккаунт → инстанс → запуск Minecraft; установка мода из Modrinth; модпак (установка/импорт/экспорт); плагины toggle; сохранение настроек | 2–3 дня |
| M5 | Security-аудит | agent-security | agent-engineer | Аудит по SECURITY.md (STRIDE, §7), фиксы, отчёт; все пункты «безопасно для v0.1» пройдены, critical/high = 0 | 1–2 дня |
| M6 | QA и gate ≥ 9/10 | agent-tester | все (фиксы) | Тест-план + прогон (functional, regression, cross-platform Windows/macOS/Linux, негативные сценарии), баг-репорты → фиксы; **оценка ≥ 9/10, критичных багов 0** | 2–3 дня + фикс-петля |
| M7 | Релиз v0.1-Legacy и GitHub | agent-engineer + lead | — | Distribution-сборка (Tauri bundle + Java-ядро), README, релизные артефакты, GitHub-репозиторий `MC-RuxLauncher`, тег `v0.1-Legacy` | 1–2 дня |

**Итого: ~12–18 рабочих дней** (условная оценка; этапы M0–M2 уже частично выполнены).

## Зависимости
`M0 → M1 → M3 → M4 → M5 → M6 → M7`; `M2` — параллельно, после DESIGN.md (готов) и IPC-контракта из M1.

## Зоны ответственности
- **agent-analyst** — M0 + проверка фактов по API/примерам на всех этапах.
- **agent-engineer** — M1, M3, M4 (backend), M7; финальная сборка и интеграция.
- **agent-designer** — M2 (спека DESIGN.md — готова) + дизайн-ревью реализации.
- **agent-ui-coder** — M2 (UI), M4 (frontend).
- **agent-security** — M3 (security-модуль — 6 файлов готовы), M5 (аудит).
- **agent-tester** — M6 + ранние smoke-тесты после M1.
- **agent-junior-manager** — координация, статус, приёмка этапов, отчётность перед lead.
- **lead** — утверждение каждого этапа.

## Текущий статус (на момент составления)
- ✅ DESIGN.md — 375 строк: токены, навигация, все экраны, i18n, приоритеты P0/P1/P2.
- ✅ SECURITY.md — 62 строки: STRIDE, меры, критерии «безопасно для v0.1»; `src/security/` — 6 Java-файлов.
- ✅ Gradle-каркас: `settings.gradle.kts` (core, version-manager, account-manager, resource-manager, modrinth-client, curseforge-client, modpack-builder, plugin-system, i18n, launcher, apps:ui), `build.gradle.kts` (group `com.mcrux`, version `0.1.0-Legacy`, Java 17, JUnit 6.1), первые классы ядра.
- ⏳ agent-analyst и agent-tester пока не прислали планы/источники — напоминания отправлены; их зоны закреплены за M0 и M6.
- ⚠️ Риск: CurseForge требует API-ключ (из конфига, не хардкод); офлайн-аккаунты — неаутентифицированы, только одиночная игра/локальные серверы.
