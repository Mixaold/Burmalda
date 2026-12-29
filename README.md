<p align="center">
  <img src="media/banner.png" alt="Burmalda — debuff randomizer for Minecraft" width="100%">
</p>

**[v1.3.0 · Download by Minecraft version / Скачать под свою версию](VERSIONS.md)** · [Install](#install) · [Установка](#установка) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/burmalda) · [Modrinth · Fabric 1.21–1.21.11](https://modrinth.com/mod/burmalda)

<p align="center">
  <a href="https://github.com/Mixaold/Burmalda/issues"><img src="media/btn-issues.png" alt="Report a bug" height="51"></a>
  <a href="https://app.lava.top/en/mixaold1337?tabId=donate"><img src="media/btn-donate.png" alt="Donate" height="51"></a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/loader-Fabric%20%7C%20Quilt%20%7C%20Forge%20%7C%20NeoForge-dbd0b4?style=flat-square" alt="Fabric, Quilt, Forge, NeoForge">
  <img src="https://img.shields.io/badge/license-MIT-3d74b0?style=flat-square" alt="MIT">
</p>

<p align="center"><b>English</b> · <a href="#русский">Русский</a></p>

---

## About

Every three minutes, each player gets a random debuff. You might get launched into the air while a friend struggles with the controls. Group events can send a meteor shower or a wave of mobs after everyone at once.

There are **46 solo effects and 23 group events**. The on-screen timers show what’s active and how long you have left. Feeling lucky? The Wheel of Fortune can give you gear or kill you on the spot.

**To start**, type `start` in chat, then confirm with `burmalda`. The Russian phrases `пошла возня` and `бурмалда` work too. You can play alone or with friends. In multiplayer, install the same version on the server and on each player’s computer.

The host and whitelisted players can use `/burmalda menu` to choose an effect and a player.

## Screenshots

<table>
  <tr>
    <td width="50%"><img src="https://cdn.modrinth.com/data/5xb6UoH9/images/515040647c659a4f90b97f85d1162955ca9a7a6f.png" alt="Meteor Storm"><br><sub><b>Meteor Storm</b> — one of the group debuffs</sub></td>
    <td width="50%"><img src="https://cdn.modrinth.com/data/5xb6UoH9/images/5ac08a2bd9a5666ed9256c38453154199d7ec525.jpeg" alt="Military Base"><br><sub><b>Military Base</b> — a whole army base, with drill commands</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="https://cdn.modrinth.com/data/5xb6UoH9/images/8ece6bf7d6dc28228a1b6ac0750793594e02c2ab.png" alt="Real randomness"><br><sub><b>Real randomness</b> — with items and structures</sub></td>
    <td width="50%"><img src="https://cdn.modrinth.com/data/5xb6UoH9/images/d185b22862eae7b3c0f981c5f126c394b2585c8e.gif" alt="Wheel of Fortune"><br><sub><b>Wheel of Fortune</b></sub></td>
  </tr>
</table>

## Install

[Download one JAR](VERSIONS.md) for your Minecraft version and loader. Put it in `mods`.

- **Fabric** (1.16.5+): install [Fabric API](https://modrinth.com/mod/fabric-api). **Quilt** (1.18.2+): use the Fabric JAR and a compatible API version.
- **Forge** (including 1.12.2): use the Forge JAR. **NeoForge**: use the Forge JAR on 1.20.1 and the NeoForge JAR from 1.20.4.

---

## Русский

Каждые три минуты каждый игрок получает случайный эффект. Тебя подбрасывает в воздух, у друга путается управление, а потом на всех сразу обрушивается метеоритный дождь.

В моде **46 личных эффектов и 23 общих события**. Таймеры на экране показывают, что сейчас действует и сколько осталось терпеть. Можно ещё крутануть колесо фортуны и получить экипировку или мгновенную смерть.

**Как начать** — напиши в чат `пошла возня`, затем подтверди словом `бурмалда`. По-английски работают `start` и `burmalda`. Можно играть одному или с друзьями. На сервер и всем игрокам поставьте одну и ту же версию мода.

Хост и игроки из белого списка могут открыть `/burmalda menu`, выбрать эффект и назначить его игроку.

### Установка

[Выбери один файл](VERSIONS.md) под свою версию Minecraft и загрузчик. Положи его в папку `mods`.

- **Fabric** (с 1.16.5): нужен [Fabric API](https://modrinth.com/mod/fabric-api). **Quilt** (с 1.18.2): файл Fabric и совместимая версия API.
- **Forge** (включая 1.12.2): файл Forge. **NeoForge**: на 1.20.1 берите файл Forge, с 1.20.4 — NeoForge.

---

## Build

Example: `./gradlew :26.4-fabric:dist` copies the release JAR to `dist/`. See [targets](settings.gradle.kts) and [version ranges](stonecutter.properties.toml). Forge 1.12.2 has its own [build](legacy-1.12.2/build.gradle).

[MIT](LICENSE)

All supported versions share `main`. [Forge 1.12.2](legacy-1.12.2/) builds separately. [Build targets](settings.gradle.kts) · [Version ranges](stonecutter.properties.toml)
