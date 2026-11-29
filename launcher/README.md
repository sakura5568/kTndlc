# kTndlc Launcher

Standalone Windows launcher for the kTndlc Fabric client (Minecraft Java 1.21.4).

## Requirements for development

- Windows 10/11 x64
- Python 3.11 x64
- JDK 21 (only needed to build the Fabric mod)
- Gradle 8.10+ (or a Gradle wrapper)
- Microsoft Entra app registration configured as a public/native client

## Microsoft sign-in setup

The launcher uses `minecraft-launcher-lib` secure PKCE login. Register a Microsoft application for personal Microsoft accounts, enable the Mobile and desktop applications platform, and register this exact redirect URI:

`http://localhost:8765/callback`

Paste its Application (client) ID into Launcher → Settings. No client secret is embedded or requested. Microsoft app registrations may need Microsoft/Minecraft API permission approval; the launcher reports the provider error if the app is not permitted. Minecraft Java entitlement is checked by Microsoft/Xbox/Minecraft authentication. OAuth tokens remain in memory and are not written to disk.

## Build the combined distribution

From the repository root in PowerShell:

```powershell
Set-ExecutionPolicy -Scope Process Bypass
.\build_all.ps1
```

The script builds the Fabric mod, stages the JAR into `launcher/assets`, installs Python dependencies into `.venv-launcher`, and creates `dist/kTndlcLauncher/kTndlcLauncher.exe` with PyInstaller. The launcher downloads official Minecraft files, Fabric Loader, the pinned Fabric API dependency (verified by SHA-512), and the Mojang Java runtime on first run into `%APPDATA%\.ktndlc\game`.

## Run from source

```powershell
py -3.11 -m venv .venv-launcher
.\.venv-launcher\Scripts\Activate.ps1
python -m pip install -r launcher\requirements.txt
python launcher\main.py
```

The launcher is a separate application and does not require TLauncher, Legacy Launcher, Prism Launcher, or the official Minecraft Launcher. A Microsoft account with Minecraft Java entitlement is required.
