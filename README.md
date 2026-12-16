# ZimConvert 2.0

**A tiny one-window media converter for Windows: video, audio, photo, video → audio, audio → video.**
**Мини-конвертер медиа в одном окне: видео, аудио, фото, видео → аудио, аудио → видео.**

[![Download](https://img.shields.io/github/v/release/Zimberkik/ZimConvert?label=download&color=2ea44f)](https://github.com/Zimberkik/ZimConvert/releases/latest) [![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

ZimConvert © 2026 ZimSoft · MIT License · @Zimberkik

---

## 🇬🇧 English

### What it is

ZimConvert is a small dark-themed Java/Swing converter powered by ffmpeg. One window, five tabs,
one exe — no separate Java or ffmpeg installation needed, everything is bundled.

### Features

- **Five tabs**: Video, Audio, Photo, Video → Audio, Audio → Video
- **Video → MP4 / MKV / MOV / AVI / WebM** with codec (H.264 / H.265), quality and bitrate presets
- **Audio → MP3 / OGG / FLAC** with bitrate presets
- **Photo → JPG / PNG / WebP / BMP** with quality control
- **Video → Audio** (extract soundtrack) and **Audio → Video** (cover image + sound)
- **Live progress** in percent (ffprobe duration + ffmpeg `-progress`)
- **Cancel** button: active only while rendering — kills ffmpeg and deletes the unfinished output file
- Output is written next to the source as `name_conv.ext`, existing files are never overwritten
- On error: ffmpeg log in a dialog, logs saved to `%LOCALAPPDATA%\ZimConvert\logs`
- Built-in **i** guide button, custom flat dark UI, no dependencies beyond the bundled runtime

### Install

Download `ZimConvert-2.0.0.exe` from [Releases](https://github.com/Zimberkik/ZimConvert/releases/latest) and run it.
Installs to `C:\Program Files\ZimConvert` with Desktop and Start Menu shortcuts and a normal uninstaller.

### Build

Requires JDK 17+ (with `jpackage`), WiX Toolset v3.11 in `PATH`, and ffmpeg binaries.

1. Put ffmpeg into `stage\ffmpeg\bin\` (`ffmpeg.exe`, `ffprobe.exe` and the DLLs).
2. Run:

```powershell
powershell -ExecutionPolicy Bypass -File build.ps1 -Version 2.0.0
```

The script compiles `ZimConvert.java`, packs `ZimConvert.jar` and builds `dist\ZimConvert-<version>.exe`.

### Layout

```
ZimConvert.java   single-file Swing app (UI + ffmpeg logic)
icon.png / ico    app icon
build.ps1         compile → jar → jpackage
stage\ffmpeg\bin  ffmpeg + ffprobe (not in repo, add your own)
```

---

## 🇷🇺 Русский

### Что это

ZimConvert — компактный тёмный конвертер медиа на Java/Swing с движком ffmpeg. Одно окно, пять
вкладок, один exe — ни Java, ни ffmpeg отдельно ставить не нужно, всё вшито.

### Возможности

- **Пять вкладок**: Видео, Аудио, Фото, Видео → Аудио, Аудио → Видео
- **Видео → MP4 / MKV / MOV / AVI / WebM** с выбором кодека (H.264 / H.265), качества и битрейта
- **Аудио → MP3 / OGG / FLAC** с пресетами битрейта
- **Фото → JPG / PNG / WebP / BMP** с настройкой качества
- **Видео → Аудио** (вытащить дорожку) и **Аудио → Видео** (картинка + звук)
- **Прогресс в процентах** (длительность через ffprobe + ffmpeg `-progress`)
- Кнопка **Cancel**: активна только во время рендера — убивает ffmpeg и удаляет недоделанный файл
- Результат рядом с исходником: `имя_conv.ext`, существующие файлы не перезаписываются
- При ошибке: лог ffmpeg в окне, логи складываются в `%LOCALAPPDATA%\ZimConvert\logs`
- Встроенный гайд по кнопке **i**, плоский тёмный интерфейс, никаких зависимостей кроме вшитой Java

### Установка

Скачай `ZimConvert-2.0.0.exe` из [Releases](https://github.com/Zimberkik/ZimConvert/releases/latest) и запусти.
Ставится в `C:\Program Files\ZimConvert`, создаёт ярлыки на рабочем столе и в меню Пуск, есть штатное удаление.

### Сборка

Нужны JDK 17+ (с `jpackage`), WiX Toolset v3.11 в `PATH` и бинарники ffmpeg.

1. Положи ffmpeg в `stage\ffmpeg\bin\` (`ffmpeg.exe`, `ffprobe.exe` и DLL).
2. Запусти:

```powershell
powershell -ExecutionPolicy Bypass -File build.ps1 -Version 2.0.0
```

Скрипт компилирует `ZimConvert.java`, собирает `ZimConvert.jar` и делает `dist\ZimConvert-<версия>.exe`.

### Структура

```
ZimConvert.java   всё приложение в одном файле (UI + логика ffmpeg)
icon.png / ico    иконка
build.ps1         компиляция → jar → jpackage
stage\ffmpeg\bin  ffmpeg + ffprobe (в репозиторий не входят, положи свои)
```
