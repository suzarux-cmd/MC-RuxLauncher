# MC-RuxLauncher v0.1-Legacy
Современный легкий и минималистичный лаунчер Minecraft с офлайн-аккаунтами, встроенной библиотекой модов/модпаков Modrinth и CurseForge, сборкой модпаков и системой плагинов.

## Стек
- Java 17+ (Gradle) — ядро (10 модулей)
- Tauri 2 + React — UI через JSON-RPC IPC
- 3 языка: RU / EN / ZH

## Модули
core, version-manager, account-manager, resource-manager, modrinth-client, curseforge-client, modpack-builder, plugin-system, i18n, launcher, apps:ui, security

## Сборка
```bash
./gradlew build
```

## Лицензия
MIT
