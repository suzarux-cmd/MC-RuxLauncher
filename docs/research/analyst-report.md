# MC-RuxLauncher — Отчёт аналитика (M0): источники, API, библиотеки

Дата: 2026-12-29. Автор: agent-analyst. Все цифры (stars, лицензии) получены через GitHub API,
Modrinth API v2 и Mojang launchermeta на дату отчёта. «—» = поле пусто.

## 1. Открытые Minecraft-лаунчеры (GitHub)

| Репозиторий | Ссылка | Лицензия | ★ | Язык | Описание |
|---|---|---|---|---|---|
| Voxelum/x-minecraft-launcher (XMCL) | https://github.com/Voxelum/x-minecraft-launcher | **MIT** | 1760 | TypeScript | Open-source лаунчер с современным UX, disk-efficient инстансы; внутри — библиотеки `@xmcl/*` (MIT) |
| kai59244/Minecraft-Instance-Launcher | https://github.com/kai59244/Minecraft-Instance-Launcher | **MIT** | 177 | C++ | Инстанс-менеджер: mods, Forge, Fabric, Quilt |
| Pierce01/MinecraftLauncher-core (MCLC) | https://github.com/Pierce01/MinecraftLauncher-core | **MIT** | 393 | JavaScript | Лёгкое ядро: скачивает и запускает Minecraft (vanilla/modded) в Node.js |
| Voxelum/minecraft-launcher-core-node | https://github.com/Voxelum/minecraft-launcher-core-node | **MIT** | 220 | TypeScript | Пакеты для install/launch Minecraft (`@xmcl/core` и др.) |
| CmlLib/CmlLib.Core | https://github.com/CmlLib/CmlLib.Core | **MIT** | 286 | C# | Библиотека: All Version, Auth, Forge, Java, Crossplatform |
| baibao132/SquareMinecraftLauncherCore | https://github.com/baibao132/SquareMinecraftLauncherCore | **MIT** | 135 | C# | Ядро лаунчера |
| HMCL-dev/HMCL | https://github.com/HMCL-dev/HMCL | GPL-3.0 | 11337 | Java | Многофункциональный кроссплатформенный лаунчер, офлайн/онлайн аккаунты, i18n |
| PrismLauncher/PrismLauncher | https://github.com/PrismLauncher/PrismLauncher | GPL-3.0 | 11523 | C++ | Форк MultiMC, мульти-инстансы |
| MultiMC/Launcher | https://github.com/MultiMC/Launcher | Apache-2.0 (COPYING.md; API: NOASSERTION) | 4712 | C++ | Родоначальник MultiMC-архитектуры |
| ATLauncher/ATLauncher | https://github.com/ATLauncher/ATLauncher | GPL-3.0 | 870 | Java | Интеграция модпаков, Java-код — хороший образец структуры для Java-ядра (только чтение!) |
| PolyMC/PolyMC | https://github.com/PolyMC/PolyMC | GPL-3.0 | 2132 | C++ | Форк MultiMC |
| modrinth/code | https://github.com/modrinth/code | смешанная (NOASSERTION) | 2645 | Rust | Монорепо Modrinth (сайт/App/API) — референс API-клиента |
| modrinth/labrinth | https://github.com/modrinth/labrinth | AGPL-3.0 | 512 | Rust | (архив) Бэкенд API Modrinth — исходник OpenAPI-спеки |
| modrinth/minotaur | https://github.com/modrinth/minotaur | LGPL-2.1 | 138 | Java | Gradle-плагин публикации в Modrinth |

Вывод по лицензиям: Prism/MultiMC/PolyMC/HMCL/ATLauncher — copyleft (GPL/AGPL), код копировать в
наш проект нельзя; допустимо изучать архитектуру и идеи. MIT-кандидаты для заимствования кода:
XMCL + `@xmcl/*`, MCLC (JS), Minecraft-Instance-Launcher (C++), CmlLib.Core (C#, только как референс).

## 2. API

### Modrinth (Labrinth) API v2
- Документация: https://docs.modrinth.com/api/ (OpenAPI, v2.7.0), OAuth-гайд: https://docs.modrinth.com/guide/oauth/
- Base URL: `https://api.modrinth.com/v2` (staging: staging-api.modrinth.com)
- Авторизация: `Authorization: <personal access token>` (PAT, префикс `mrp_`, https://modrinth.com/settings/account).
  Для чтения (поиск/проект/версии/файлы) токен **не нужен**. OAuth2 — для логина пользователя.
- Обязательный `User-Agent`, уникальный: `github_username/project_name/version (contact)`; иначе бан.
- Rate limit: **300 req/min** на IP, заголовки `X-Ratelimit-Limit/Remaining/Reset`.
- CORS: wildcard (можно звать из браузера).
- ID: 8-символьный base62 id (стабильный), slug/username — меняемые; файлы идентифицируются sha1/sha512.
- Версионирование: при смене мажора путь /v2 меняется, старые → 410.

Эндпоинты (проверено вживую):
| Назначение | Метод, путь |
|---|---|
| Поиск проектов | `GET /v2/search?query=jei&facets=[["project_type:mod"]]&index=relevance&offset=0&limit=20` |
| Проект | `GET /v2/project/{id|slug}` |
| Версии проекта | `GET /v2/project/{id|slug}/version` |
| Версия | `GET /v2/version/{id}` |
| Хэш → версия | `GET /v2/version_file/{hash}?algorithm=sha1` |
| Теги версий игры | `GET /v2/tag/game_version` → `{version, version_type, date, major}` |
| Загрузчики | `GET /v2/tag/loader` → fabric, forge, neoforge, quilt, … |
| Категории | `GET /v2/tag/category` |
| Отчёт/статистика | `GET /v2/statistics` |
| Forge updates JSON | `/v2/...` (см. docs) |

Ключевые поля (живые данные):
- `project`: `id, slug, title, description, body, project_type, downloads, followers, categories, loaders,
  game_versions, versions, icon_url, license, source_url, issues_url, client_side, server_side, published, updated, status`
- `version`: `id, project_id, name, version_number, version_type(release/beta/alpha), game_versions[], loaders[],
  dependencies[{version_id, project_id, dependency_type(required/optional/incompatible/embedded)}],
  files[{id, hashes{sha1,sha512}, url, filename, primary, size}], date_published, downloads`
- `search.hits[0]`: `project_id, project_type, slug, title, description, categories, display_categories,
  versions[], downloads, follows, icon_url, date_created, date_modified, latest_version, license,
  client_side, server_side, color`

Пример (проверено): `GET https://api.modrinth.com/v2/project/sodium` → `id=AANobbMI`,
`downloads=271745233`, `loaders=["fabric","neoforge","quilt"]`;
`/project/sodium/version` → `files[0].hashes.sha1="db5d21e783f2cf8d8beaaca2e4e41acf39368463"`.
Скачивание — прямым GET по `files[].url` (cdn.modrinth.com), сверять sha1/sha512 и `size`.

### CurseForge API (v1)
- Документация: https://docs.curseforge.com/ (через web доступна, 200) и https://dev.curseforge.com/.
- Base URL: `https://api.curseforge.com/v1`
- Авторизация: заголовок **`x-api-key`** — ключ только из https://console.curseforge.com (бесплатный
  аккаунт). Без ключа `GET /v1/games` → **403** (проверено). Публичного анонного доступа нет.
- Основные эндпоинты: `GET /v1/games`, `GET /v1/mods/search?gameId=432&classId=6&searchFilter=&sortField=&modLoaderType=`,
  `GET /v1/mods/{modId}`, `GET /v1/mods/{modId}/files`, `GET /v1/files/{fileId}`, `GET /v1/files/{fileId}/download-url`,
  `GET /v1/mods/{modId}/dependencies` (см. docs; classId 6=Mods, 4471=Modpacks; gameId 432=Minecraft).
- Готовый MIT-клиент с типами (референс эндпоинтов): npm `@xmcl/curseforge` (v2.3.0), описание:
  «An implementation of curseforge (official) API in https://docs.curseforge.com/».
- Ограничение: для модпаков CF часто отдаёт только `projectID`+`fileID` → имя/URL берутся через API с ключом.
  При сборке модпака хранить `projectID`, `fileID`, `required`.

### Форматы модпаков
**Modrinth .mrpack** — zip: в корне `modrinth.index.json`, опционально `overrides/`, `client-overrides/`, `server-overrides/`. Структура `modrinth.index.json`:
```json
{
  "formatVersion": 1,
  "game": "minecraft",
  "versionId": "1.20.1-1.0.0",
  "name": "Pack Name",
  "summary": "desc",
  "files": [{
    "path": "mods/sodium.jar",
    "hashes": { "sha1": "...", "sha512": "..." },
    "env": { "client": "required", "server": "unsupported" },
    "downloads": ["https://cdn.modrinth.com/..."],
    "fileSize": 123456
  }],
  "dependencies": { "minecraft": "1.20.1", "forge": "47.2.0", "fabric-loader": "0.15.0", "quilt-loader": "..." }
}
```
`env` значения: `required | optional | unsupported`. Референсы: https://github.com/nothub/mrpack-install (Go, MIT),
https://github.com/Patbox/mrpack4server (Java, MIT).

**CurseForge modpack (zip)**: `manifest.json`:
```json
{
  "minecraft": { "version": "1.20.1", "modLoaders": [{ "id": "forge-47.2.0", "primary": true }] },
  "manifestType": "minecraftModpack",
  "manifestVersion": 1,
  "name": "Pack", "version": "1.0.0", "author": "me",
  "files": [{ "projectID": 238222, "fileID": 4500000, "required": true }],
  "overrides": "overrides"
}
```
+ папка `overrides/` (копируется в gameDir). Референс: https://github.com/cdbbnnyCode/modpack-installer (Python, MIT),
конвертер CF→mrpack: https://github.com/Arimodu/curseforge-to-modrinth-cli.

**packwiz** (https://github.com/packwiz/packwiz, Go, MIT) — CLI, экспортирует паки в оба формата (CurseForge/Modrinth)
и ставит их; полезен как референс форматов и как инструмент для тестов.

## 3. Офлайн-аккаунты Minecraft

Механизм офлайн-UUID (стандарт де-факто, совместим с ванильными серверами в offline-mode):
```java
String name = "PlayerName";
UUID offlineUuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8)); // UUID v3 (MD5), 128-bit
```
- В аргументах запуска: `--username <name> --uuid <offlineUuid.toString()> --accessToken 0 --userType legacy --version <id> --gameDir <dir> --assetsDir <assets> --assetIndex <idx> --userProperties {}`.
- Онлайн-ветка (на будущее): Mojang authlib (`authserver.mojang.com/authenticate` устарел → Microsoft OAuth device-code flow через `login.microsoftonline.com/consumers/oauth2/v2.0/devicecode` и XBL/XSTS). Для 0.1-Legacy достаточно offline.
- Публичный API проверки имени: `GET https://api.mojang.com/users/profiles/minecraft/{name}` → 200 (проверено).
- Референсы реализации офлайн-аккаунтов: HMCL (Java, GPL-3.0 — только чтение) `https://github.com/HMCL-dev/HMCL`,
  CmlLib.Core (C#, MIT) `https://github.com/CmlLib/CmlLib.Core`, MCLC (JS, MIT) `https://github.com/Pierce01/MinecraftLauncher-core`,
  XMCL `https://github.com/Voxelum/x-minecraft-launcher`.
- Рекомендация: хранить аккаунты в JSON-модели `{type:"offline", name, uuid(readonly, derived), skin?}`;
  UUID пересчитывать из имени — не хранить как источник истины; поддерживать смену скина только локально (offline
  серверный скин не работает без плагинов).

## 4. Версии Minecraft, загрузчики, моды — источники и эндпоинты (живые)

### Mojang manifest (проверено вживую 2026-12-29)
- Общий манифест: `GET https://launchermeta.mojang.com/mc/game/version_manifest.json`
  → `{ latest:{release,snapshot}, versions:[{id, type(release/snapshot/old_beta/...), url, time, releaseTime}] }`
  (на дату отчёта: latest.release = `26.4.1`, 936 версий).
- JSON версии (по `versions[].url`, хост piston-meta.mojang.com) — ключи:
  `arguments{game:[...], jvm:[{rules, value}]}`, `assetIndex{id,url,totalSize}`, `downloads{client,server}` (url, sha1, size),
  `libraries[{name, downloads:{artifact:{url,path,sha1,size}, classifiers?}, rules, natives?, extract?}]`,
  `mainClass` (`net.minecraft.client.main.Main`), `javaVersion{component, majorVersion}`, `logging`, `type`,
  `complianceLevel`, `minimumLauncherVersion`, `assets`, `id`, `time`, `releaseTime`.
- URL-шаблоны: клиент `piston-data.mojang.com/v1/objects/{sha1}/{sha1}`; библиотеки `libraries.minecraft.net/{path}`;
  asset index `piston-meta.mojang.com/.../{id}.json` → `{objects:{path:{hash,size}}}`; ассеты
  `resources.download.minecraft.net/{hash[0:2]}/{hash}`.
- Правила: JVM-аргументы применяются по `rules` (os.name/os.arch/os.version, features), подстановки
  `${natives_directory}`, `${launcher_name}`, `${launcher_version}`, `${classpath}`, `${auth_player_name}`,
  `${version_name}`, `${game_directory}`, `${assets_root}`, `${assets_index_name}`, `${auth_uuid}`, `${auth_access_token}`,
  `${user_type}`, `${version_type}`, `${user_properties}`, `${library_directory}`, `${classpath_separator}`.
  Classpath = клиентский jar + все libraries (только разрешённые rules, артефакты + нативные classifier по OS).
- Загрузчики:
  - Fabric meta: `GET https://meta.fabricmc.net/v2/versions/loader` → `[{version, stable, maven, separator, build}]`
    (напр. loader 0.20.1); также `/v2/versions/loader/{game}/{loader}/profile/json` — готовый version JSON с mainClass Fabric.
  - Forge maven: `https://maven.minecraftforge.net/net/minecraftforge/forge/maven-metadata.xml`
    (напр. `1.20.1-47.4.32`, `26.4.1-68.0.2`; 4756 версий). Установка Forge = запуск installer (`java -jar forge-installer.jar --installClient <dir>`)
    либо парсинг `install_profile.json`/`version.json` (рекомендуется installer для 0.1).
  - NeoForge maven: `https://maven.neoforged.net/releases/net/neoforged/neoforge/maven-metadata.xml`
    (напр. `21.1.269`, `26.4.1.7-beta`; 1926 версий).
  - Quilt meta: `https://meta.quiltmc.org/v3/versions/loader/{game}/{loader}/profile/json`.

### Библиотеки / SDK
- **XMCL core packages (MIT, npm)**: `@xmcl/core@2.17.2` (version.json parsing и запуск), `@xmcl/modrinth@2.5.3`
  (реализация Modrinth API), `@xmcl/curseforge@2.3.0` (CurseForge API), `@xmcl/nbt@3.0.3`.
  Применимо к React/Node-части Tauri (sidecar/Node-рантайм) или как референс ТЗ для Java-ядра.
- **CmlLib.Core (C#, MIT)** — референс полного цикла (authenticate → install → launch → Forge/Fabric).
- **pf4j/pf4j (Apache-2.0, 2774★)** — фреймворк плагинов для Java (Manifest `Plugin-Class`, `@ExtensionPoint`,
  `PluginManager` с `DefaultPluginManager`, classloading из jar, dependency-резолв). Хороший кандидат под «систему плагинов»
  Java-ядра: https://github.com/pf4j/pf4j . Минимальный собственный вариант: SPI + ServiceLoader + отдельный ClassLoader.
- Для i18n: ICU4J / java.util.ResourceBundle для Java-ядра; i18next/react-i18next для React (RU/EN/ZH). XMCL/HMCL
  как референс наличия zh-локали.

## 5. Итог: «готово к reuse» (компонент → источник → как использовать)

| Компонент MC-RuxLauncher | Источник (лицензия) | Что взять |
|---|---|---|
| Ядро установки/запуска MC (reference) | `@xmcl/core` (MIT), `@xmcl/modrinth`, `@xmcl/curseforge` | Готовые npm-пакеты для TS/Node-части; или порт логики на Java |
| Оффлайн-аккаунты | HMCL, CmlLib.Core, MCLC (MIT/референс) | `UUID.nameUUIDFromBytes("OfflinePlayer:"+name)`, аргументы `--username/--uuid/--accessToken 0 --userType legacy` |
| Modrinth-библиотека | Modrinth API v2 (docs.modrinth.com) + `@xmcl/modrinth` (MIT) | `/v2/search`, `/v2/project/{id}/version`, скачивание + sha1/sha512 |
| CurseForge-библиотека | CurseForge API v1 + `@xmcl/curseforge` (MIT) | `x-api-key`, `/v1/mods/search?gameId=432`, `/v1/mods/{id}/files`, `/v1/files/{id}/download-url` |
| Сборка модпаков | packwiz (MIT), mrpack-install (MIT), modpack-installer (MIT) | Форматы `.mrpack` (modrinth.index.json) и CF manifest.json + overrides |
| Менеджер версий/загрузчиков | Mojang launchermeta, Fabric meta, Forge/NeoForge maven (публичные) | version_manifest.json → version JSON → libraries/assets/args |
| Плагин-система | pf4j (Apache-2.0) | Java SPI-плагины из jar, ExtensionPoint, PluginManager |
| UI/UX и архитектура (reference) | PrismLauncher (GPL-3.0), HMCL (GPL-3.0), ATLauncher (GPL-3.0) | Только идеи/UX, код НЕ копировать |
| Публикация модов | modrinth/minotaur (LGPL-2.1) | Только если понадобится CI-публикация, не для ядра |

### Рекомендации инженеру (кратко)
1. Java 17 ядро: `VersionManifestService` (launchermeta + кэш), `VersionInstaller` (libraries, natives, assets, sha1-верификация
   с параллельным пулом), `GameLauncher` (сборка classpath + args по `rules`, `ProcessBuilder`), `AccountService` (offline),
   `LoaderInstaller` (Fabric meta/installer, Forge/NeoForge installer jar), `ModrinthClient`/`CurseForgeClient` (HTTP-клиент
   с кэшем и rate-limit 300/min для Modrinth, ключ CF в настройках), `ModpackService` (mrpack/CF zip).
2. Всегда проверять sha1/sha512 и `size` после скачивания; кэш артефактов в `libraries/` и `assets/objects/{2}/{hash}`.
3. User-Agent Modrinth: `MC-RuxLauncher/0.1 (+https://github.com/MC-RuxLauncher)` — обязателен.
4. CurseForge без API-ключа не работает — предусмотреть поле ключа в настройках и graceful degradation (только Modrinth).
5. i18n: вынести все строки в ресурсы (RU/EN/ZH) с исходной локалью RU.
6. Плагины: только pf4j/SPI; загрузка только из доверенной папки, sandbox-политика из SECURITY.md.

## Ограничения исследования
- `web_search` (DeepSeek search endpoint) был недоступен (402 Insufficient Balance) — всё собрано через GitHub API,
  docs.modrinth.com, launchermeta и прямые HTTP-запросы.
- Внешние страницы GitHub отдавались в усечённом виде; метаданные (звёзды/лицензии) взяты из GitHub REST API.
- CurseForge dev-сайты за Cloudflare (403 при прямом fetch); текст спецификации — по общедоступной документации
  и `@xmcl/curseforge`, реальный ключ не проверялся.

## 6. Анализ MIT-примеров: архитектура, стек, IPC, безопасность (для M0)

### 6.1 Voxelum/x-minecraft-launcher (XMCL, MIT, TS/Electron) — главный референс нашей архитектуры
- **Стек:** Electron (через Flathub/Flathub build) + React, TypeScript, `@xmcl/*` npm-семейство (`@xmcl/core@2.17.2`, `@xmcl/modrinth@2.5.3`, `@xmcl/curseforge@2.3.0`, `@xmcl/nbt@3.0.3`), Conventional Commits, Kook/Discord уведомления.
- **Архитектура:** ядро `@xmcl/core` — парсит version JSON Mojang, скачивает libraries/assets по hash, формирует classpath, запускает процесс MC. UI (Electron/React) общается с ядром через Node IPC/приложение (то есть мой корневой процесс — Electron main, рендерер — React). Установка и запуск инстансов — «disk efficient» (общие библиотеки/ассеты между инстансами).
- **IPC:** Electron main ↔ renderer (preload bridge), не Tauri. Для нас эквивалент: Tauri 2 JSON-RPC IPC между React UI и Java-ядром.
- **Безопасность/паттерны:** sha1/sha512 проверка файлов Modrinth (`files[].hashes`); обязательный уникальный User-Agent (`github_username/project_name/version (contact)`, иначе бан 403); CORS wildcard Modrinth (доступ из браузера); rate limit 300 req/min Modrinth (заголовки X-Ratelimit-*).

### 6.2 Pierce01/MinecraftLauncher-core (MCLC, MIT, JS/Node)
- **Стек:** Node.js, npm-пакет для запуска vanilla/modded MC. README: «Basically a core for your Electron or script based launchers», стабильная версия 3.18.2.
- **Архитектура:** ядро-сервис (скачивание version JSON, libraries, natives, assets; сборка командной строки JVM; запуск процесса) отдельно от UI-обёртки. Точно повторяет схема Java-ядра MC-RuxLauncher: `VersionManager → ResourceManager → GameLauncher`.
- **Безопасность:** выборочное скачивание по версиям и loaders, проверка версий Mojang manifest.

### 6.3 CmlLib/CmlLib.Core (MIT, C#)
- **Стек:** .NET/C# (но референс архитектуры, не код).
- **Архитектура:** полный цикл в одной библиотеке: authenticate (онлайн/офлайн) → install version → install Forge/Fabric → launch. Интерфейсы: `MinecraftLaunch.Core` (версии, Java, серверы, mods). Подходит как референс для `OfflineAccount`, `VersionManager`, `LoaderInstaller`.
- **Безопасность:** оффлайн UUID через `UUID.nameUUIDFromBytes("OfflinePlayer:"+name)`, офлайн-профили в JSON.

### 6.4 kai59244/Minecraft-Instance-Launcher (MIT, C++)
- **Стек:** C++ (Qt-виджети/управление инстансами).
- **Архитектура:** управление инстансами, mods, Forge/Fabric/Quilt. Референс UI-модели «одно окно: инстансы слева, управление правого» и мод-менеджера с зависимостями loader/game version.

### 6.5 Шаблон безопасности MC-RuxLauncher (из STATUS.md / SECURITY.md)
Уже реализованные модули ядра (компилируются, 0 ошибок):
- `HostPolicy` — allowlist хостов ( launchermeta.mojang.com, piston-data.mojang.com, libraries.minecraft.net, cdn.modrinth.com, api.curseforge.com); любой иной хост блокируется.
- `SecureHttpClient` — вызов через allowlist вместо сырого java.net.http.HttpClient (исправлен баг #3).
- `SafePath` — нормализация и проверка путей (защита от path traversal при распаковке модпаков и assets).
- `ModIntegrity` — sha1/sha512 верификация после скачивания, проверка `size`.
- `SafeZipExtractor` — безопасное извлечение .mrpack/CF zip (без escape из gameDir, skip абсолютных/.. путей).
- `VersionChecker` — сверка version JSON с манифестом.
- STRIDE-угрозы описаны в SECURITY.md (подделка, tampering, info disclosure, DoS rate limit, elevation via plugins).

### 6.6 Выводы для инженера (кратко)
1. Ядро = версия/ресурсный менеджер + launcher-process, отдельно от UI — повторяем схему XMCL/MCLC, реализовано на Java в Gradle-модулях `version-manager`, `resource-manager`, `launcher`.
2. Запуск через ProcessBuilder с classpath из libraries + natives classifier по ОС, args по rules Mojang (уже в ядре).
3. Исключить из ядра всё GPL-копирование: из XMCL/@xmcl/MCLC/CmlLib берём только паттерны, код пишем свой (MIT-совместимый план).
4. Безопасность по примеру наших модулей (sha1/sha512, allowlist, SafePath, SafeZipExtractor) + требование User-Agent к Modrinth и graceful degradation без ключа CurseForge.
