from __future__ import annotations

import hashlib
import json
import os
import queue
import shutil
import subprocess
import sys
import time
import urllib.parse
import urllib.request
from http.server import BaseHTTPRequestHandler, HTTPServer
from pathlib import Path

import minecraft_launcher_lib
from PySide6.QtCore import QObject, QThread, Signal, Qt
from PySide6.QtGui import QFont
from PySide6.QtWidgets import (
    QApplication, QComboBox, QFrame, QHBoxLayout, QLabel, QLineEdit,
    QMainWindow, QMessageBox, QPushButton, QProgressBar, QSlider,
    QVBoxLayout, QWidget, QDialog, QFormLayout
)

APP_NAME = "kTndlc Launcher"
APP_VERSION = "1.0.0"
MC_VERSION = "1.21.4"
LOADER_VERSION = None  # Resolve latest stable Fabric loader at install time.
REDIRECT_URI = "http://localhost:8765/callback"
CONFIG_DIR = Path(os.getenv("APPDATA", Path.home())) / ".ktndlc"
GAME_DIR = CONFIG_DIR / "game"
SETTINGS_FILE = CONFIG_DIR / "launcher.json"
CLIENT_JAR_NAME = "ktndlc-client-1.3.7.jar"
FABRIC_API_VERSION_ID = "bQZpGIz0"  # Fabric API 0.119.2+1.21.4


def app_resource(*parts: str) -> Path:
    base = Path(getattr(sys, "_MEIPASS", Path(__file__).resolve().parent))
    return base.joinpath(*parts)


def load_settings() -> dict:
    try:
        data = json.loads(SETTINGS_FILE.read_text("utf-8"))
        return data if isinstance(data, dict) else {}
    except (OSError, ValueError):
        return {}


def save_settings(data: dict) -> None:
    CONFIG_DIR.mkdir(parents=True, exist_ok=True)
    SETTINGS_FILE.write_text(json.dumps(data, indent=2), "utf-8")


def install_fabric_api(mods_dir: Path) -> Path:
    """Fetch the pinned Fabric API build and verify its SHA-512 before use."""
    target = mods_dir / "fabric-api-0.119.2+1.21.4.jar"

    api_url = f"https://api.modrinth.com/v2/version/{FABRIC_API_VERSION_ID}"
    request = urllib.request.Request(
        api_url, headers={"User-Agent": "kTndlcLauncher/1.0.0 (client installer)"}
    )
    with urllib.request.urlopen(request, timeout=30) as response:
        metadata = json.loads(response.read(1_000_000).decode("utf-8"))

    if metadata.get("project_id") != "P7dR8mSH":
        raise RuntimeError("Modrinth returned an unexpected project for Fabric API.")
    if MC_VERSION not in metadata.get("game_versions", []) or "fabric" not in metadata.get("loaders", []):
        raise RuntimeError("Pinned Fabric API build does not match Minecraft 1.21.4 / Fabric.")
    files = [item for item in metadata.get("files", []) if item.get("filename", "").endswith(".jar")]
    if not files:
        raise RuntimeError("Modrinth metadata contains no Fabric API JAR.")
    selected = next((item for item in files if item.get("primary")), files[0])
    expected_hash = selected.get("hashes", {}).get("sha512")
    if not expected_hash:
        raise RuntimeError("Fabric API download metadata has no SHA-512 hash.")
    if target.is_file():
        cached_hash = hashlib.sha512(target.read_bytes()).hexdigest()
        if cached_hash.lower() == expected_hash.lower():
            return target
        target.unlink()

    download_request = urllib.request.Request(
        selected["url"], headers={"User-Agent": "kTndlcLauncher/1.0.0 (client installer)"}
    )
    with urllib.request.urlopen(download_request, timeout=60) as response:
        payload = response.read(50 * 1024 * 1024 + 1)
    if len(payload) > 50 * 1024 * 1024:
        raise RuntimeError("Fabric API download exceeded the 50 MiB safety limit.")
    actual_hash = hashlib.sha512(payload).hexdigest()
    if actual_hash.lower() != expected_hash.lower():
        raise RuntimeError("Fabric API SHA-512 verification failed; file was not installed.")

    temporary = target.with_suffix(".jar.part")
    temporary.write_bytes(payload)
    temporary.replace(target)
    return target


class Worker(QObject):
    status = Signal(str)
    progress = Signal(int)
    done = Signal(object)
    failed = Signal(str)

    def run_task(self, fn, *args):
        try:
            result = fn(*args)
            self.done.emit(result)
        except Exception as exc:
            self.failed.emit(f"{type(exc).__name__}: {exc}")


class LoginWorker(Worker):
    def run(self, client_id: str):
        self.run_task(self.login, client_id)

    def login(self, client_id: str):
        if not client_id.strip():
            raise RuntimeError("Укажи Microsoft OAuth Client ID в настройках лаунчера.")
        self.status.emit("Ожидание авторизации Microsoft…")
        login_url, state, verifier = minecraft_launcher_lib.microsoft_account.get_secure_login_data(
            client_id.strip(), REDIRECT_URI
        )
        callback_queue: queue.Queue[str] = queue.Queue()

        class CallbackHandler(BaseHTTPRequestHandler):
            def do_GET(self):
                callback_queue.put(self.path)
                body = ("<html><body style='font-family:Arial;background:#10131c;color:#eef2ff'>"
                        "<h2>kTndlc</h2><p>Авторизация получена. Можно вернуться в лаунчер.</p>"
                        "</body></html>").encode("utf-8")
                self.send_response(200)
                self.send_header("Content-Type", "text/html; charset=utf-8")
                self.send_header("Content-Length", str(len(body)))
                self.end_headers()
                self.wfile.write(body)

            def log_message(self, *_args):
                return

        try:
            server = HTTPServer(("localhost", 8765), CallbackHandler)
        except OSError as exc:
            raise RuntimeError("Порт 8765 занят. Закрой другое приложение и повтори вход.") from exc
        server.timeout = 1
        import webbrowser
        webbrowser.open(login_url)
        self.status.emit("Войди в Microsoft в открывшемся браузере…")
        deadline = time.monotonic() + 240
        try:
            while time.monotonic() < deadline:
                server.handle_request()
                try:
                    callback_path = callback_queue.get_nowait()
                    break
                except queue.Empty:
                    continue
            else:
                raise TimeoutError("Время ожидания входа истекло.")
        finally:
            server.server_close()

        parsed = urllib.parse.urlparse(callback_path)
        callback_url = f"{REDIRECT_URI}?{parsed.query}"
        auth_code = minecraft_launcher_lib.microsoft_account.parse_auth_code_url(callback_url, state)
        self.status.emit("Проверка лицензии Minecraft…")
        account = minecraft_launcher_lib.microsoft_account.complete_login(
            client_id.strip(), None, REDIRECT_URI, auth_code, verifier
        )
        # Access/refresh tokens stay in memory only; never written to launcher settings.
        return {
            "name": account["name"],
            "uuid": account["id"],
            "token": account["access_token"],
        }


class InstallLaunchWorker(Worker):
    def run(self, account: dict, ram_gb: int):
        self.run_task(self.install_and_launch, account, ram_gb)

    def _callback(self):
        return {
            "setStatus": lambda value: self.status.emit(str(value)),
            "setProgress": lambda value: self.progress.emit(int(value)),
            "setMax": lambda value: self.progress.emit(0),
        }

    def install_and_launch(self, account: dict, ram_gb: int):
        CONFIG_DIR.mkdir(parents=True, exist_ok=True)
        GAME_DIR.mkdir(parents=True, exist_ok=True)
        jar_source = app_resource("assets", CLIENT_JAR_NAME)
        if not jar_source.is_file():
            raise RuntimeError(
                f"Не найден {CLIENT_JAR_NAME}. Сначала собери Fabric-мод командой build_all.ps1."
            )

        self.status.emit(f"Проверка Minecraft {MC_VERSION}…")
        minecraft_launcher_lib.install.install_minecraft_version(
            MC_VERSION, str(GAME_DIR), callback=self._callback()
        )
        self.status.emit("Установка Fabric Loader…")
        fabric = minecraft_launcher_lib.mod_loader.get_mod_loader("fabric")
        installed_id = fabric.install(
            MC_VERSION, str(GAME_DIR), loader_version=LOADER_VERSION,
            callback=self._callback()
        )

        mods_dir = GAME_DIR / "mods"
        mods_dir.mkdir(parents=True, exist_ok=True)
        target_jar = mods_dir / CLIENT_JAR_NAME
        shutil.copy2(jar_source, target_jar)
        self.status.emit("Загрузка Fabric API…")
        install_fabric_api(mods_dir)

        self.status.emit("Подготовка встроенной Java 21…")
        runtime_info = minecraft_launcher_lib.runtime.get_version_runtime_information(
            MC_VERSION, str(GAME_DIR)
        )
        if not runtime_info or runtime_info.get("javaMajorVersion") != 21:
            raise RuntimeError("Не удалось определить официальный Java Runtime 21 для Minecraft 1.21.4.")
        runtime_name = runtime_info["name"]
        java_windowed = minecraft_launcher_lib.runtime.get_executable_path(
            runtime_name, str(GAME_DIR)
        )
        if not java_windowed or not Path(java_windowed).is_file():
            minecraft_launcher_lib.runtime.install_jvm_runtime(
                runtime_name, str(GAME_DIR), callback=self._callback()
            )
            java_windowed = minecraft_launcher_lib.runtime.get_executable_path(
                runtime_name, str(GAME_DIR)
            )
        if not java_windowed or not Path(java_windowed).is_file():
            raise RuntimeError("Не удалось установить встроенную Java 21 из официального runtime Mojang.")

        options = {
            "username": account["name"],
            "uuid": account["uuid"],
            "token": account["token"],
            "executablePath": java_windowed,
            "defaultExecutablePath": java_windowed,
            "gameDirectory": str(GAME_DIR),
            "jvmArguments": [f"-Xms1G", f"-Xmx{ram_gb}G"],
            "launcherName": "kTndlc Launcher",
            "launcherVersion": APP_VERSION,
        }
        command = minecraft_launcher_lib.command.get_minecraft_command(
            installed_id, str(GAME_DIR), options
        )
        self.status.emit("Запуск kTndlc Client…")
        process = subprocess.Popen(command, cwd=GAME_DIR)
        return {"pid": process.pid, "version": installed_id, "jar": str(target_jar)}


class SettingsDialog(QDialog):
    def __init__(self, client_id: str, parent=None):
        super().__init__(parent)
        self.setWindowTitle("kTndlc · Settings")
        self.setModal(True)
        layout = QVBoxLayout(self)
        form = QFormLayout()
        self.client_id = QLineEdit(client_id)
        self.client_id.setPlaceholderText("Microsoft OAuth Application (client) ID")
        form.addRow("Microsoft Client ID", self.client_id)
        layout.addLayout(form)
        hint = QLabel("Нужна регистрация приложения Microsoft с платформой Mobile/Desktop и redirect URI http://localhost:8765/callback. Секрет приложения не требуется.")
        hint.setWordWrap(True)
        hint.setObjectName("muted")
        layout.addWidget(hint)
        save = QPushButton("Save settings")
        save.clicked.connect(self.accept)
        layout.addWidget(save)


class LauncherWindow(QMainWindow):
    def __init__(self):
        super().__init__()
        self.setWindowTitle(APP_NAME)
        self.setMinimumSize(820, 560)
        self.settings = load_settings()
        self.account = None
        self.worker_thread = None
        self.worker = None
        self._build_ui()
        self._set_account_label()

    def _build_ui(self):
        root = QWidget()
        root.setObjectName("root")
        self.setCentralWidget(root)
        outer = QVBoxLayout(root)
        outer.setContentsMargins(34, 26, 34, 28)
        outer.setSpacing(18)

        top = QHBoxLayout()
        brand = QVBoxLayout()
        logo = QLabel("KTNDLC")
        logo.setObjectName("logo")
        subtitle = QLabel("CLIENT  /  LAUNCHER")
        subtitle.setObjectName("muted")
        brand.addWidget(logo)
        brand.addWidget(subtitle)
        top.addLayout(brand)
        top.addStretch(1)
        self.account_label = QLabel("Not signed in")
        self.account_label.setObjectName("account")
        top.addWidget(self.account_label)
        settings_btn = QPushButton("Settings")
        settings_btn.setObjectName("secondary")
        settings_btn.clicked.connect(self.open_settings)
        top.addWidget(settings_btn)
        outer.addLayout(top)

        hero = QFrame()
        hero.setObjectName("hero")
        hero_layout = QVBoxLayout(hero)
        hero_layout.setContentsMargins(28, 26, 28, 24)
        hero_layout.setSpacing(12)
        eyebrow = QLabel("MINECRAFT JAVA EDITION  ·  FABRIC")
        eyebrow.setObjectName("eyebrow")
        title = QLabel("Your world.\nYour rules.")
        title.setObjectName("heroTitle")
        description = QLabel("kTndlc Client brings your game, modules and settings together in one place.")
        description.setObjectName("muted")
        description.setWordWrap(True)
        hero_layout.addWidget(eyebrow)
        hero_layout.addWidget(title)
        hero_layout.addWidget(description)
        outer.addWidget(hero, 1)

        controls = QHBoxLayout()
        left = QVBoxLayout()
        left.addWidget(QLabel("GAME VERSION"))
        self.version = QComboBox()
        self.version.addItem("1.21.4  ·  Fabric")
        self.version.setEnabled(False)
        left.addWidget(self.version)
        controls.addLayout(left, 2)
        right = QVBoxLayout()
        self.ram_label = QLabel("MEMORY  ·  4 GB")
        self.ram = QSlider(Qt.Orientation.Horizontal)
        self.ram.setRange(2, 12)
        self.ram.setValue(4)
        self.ram.valueChanged.connect(lambda value: self.ram_label.setText(f"MEMORY  ·  {value} GB"))
        right.addWidget(self.ram_label)
        right.addWidget(self.ram)
        controls.addLayout(right, 3)
        outer.addLayout(controls)

        actions = QHBoxLayout()
        self.login_btn = QPushButton("Sign in with Microsoft")
        self.login_btn.setObjectName("secondary")
        self.login_btn.clicked.connect(self.sign_in)
        actions.addWidget(self.login_btn)
        self.play_btn = QPushButton("PLAY  →")
        self.play_btn.setObjectName("play")
        self.play_btn.setMinimumHeight(54)
        self.play_btn.clicked.connect(self.play)
        actions.addWidget(self.play_btn, 1)
        outer.addLayout(actions)

        self.progress = QProgressBar()
        self.progress.setRange(0, 0)
        self.progress.hide()
        outer.addWidget(self.progress)
        self.status = QLabel("Ready · Minecraft 1.21.4")
        self.status.setObjectName("muted")
        outer.addWidget(self.status)
        footer = QHBoxLayout()
        footer.addWidget(QLabel("KTNDLC CLIENT 1.0.0"))
        footer.addStretch(1)
        footer.addWidget(QLabel("WINDOWS 10/11  ·  x64"))
        outer.addLayout(footer)

        self.setStyleSheet("""
            QWidget#root { background:#0b0e14; color:#edf1fb; font-family:'Segoe UI'; font-size:13px; }
            QLabel#logo { color:#f3f5ff; font-size:25px; font-weight:900; letter-spacing:5px; }
            QLabel#muted { color:#8d98ad; }
            QLabel#account { color:#c8d2e8; padding:10px 14px; background:#151b27; border:1px solid #252e40; border-radius:10px; }
            QFrame#hero { background:qlineargradient(x1:0,y1:0,x2:1,y2:1,stop:0 #182238,stop:0.55 #171a2a,stop:1 #211a35); border:1px solid #34405a; border-radius:20px; }
            QLabel#eyebrow { color:#9eafff; font-size:10px; font-weight:800; letter-spacing:2px; }
            QLabel#heroTitle { color:#f5f6ff; font-size:42px; font-weight:800; }
            QPushButton { border:0; border-radius:11px; padding:13px 18px; font-weight:700; }
            QPushButton#play { color:#0a0d15; background:qlineargradient(x1:0,y1:0,x2:1,y2:0,stop:0 #a6b5ff,stop:1 #b99bff); font-size:15px; }
            QPushButton#play:hover { background:#c5ceff; }
            QPushButton#secondary { color:#dce4f7; background:#1a2231; border:1px solid #303c52; }
            QPushButton#secondary:hover { background:#242e42; }
            QComboBox { color:#e7ecfa; background:#151b27; border:1px solid #30394c; border-radius:9px; padding:12px; }
            QSlider::groove:horizontal { height:5px; background:#293348; border-radius:2px; }
            QSlider::handle:horizontal { background:#a6b5ff; width:15px; margin:-5px 0; border-radius:7px; }
            QProgressBar { background:#171e2b; border:0; border-radius:4px; height:7px; text-align:center; }
            QProgressBar::chunk { background:#9eafff; border-radius:4px; }
        """)

    def _set_account_label(self):
        self.account_label.setText(self.account["name"] if self.account else "Not signed in")

    def _start_worker(self, worker, *args):
        self.worker_thread = QThread(self)
        self.worker = worker
        worker.moveToThread(self.worker_thread)
        self.worker_thread.started.connect(lambda: worker.run(*args))
        worker.status.connect(self.status.setText)
        worker.progress.connect(self.progress.setValue)
        worker.done.connect(self._worker_done)
        worker.failed.connect(self._worker_failed)
        worker.done.connect(self.worker_thread.quit)
        worker.failed.connect(self.worker_thread.quit)
        self.progress.show()
        self.login_btn.setEnabled(False)
        self.play_btn.setEnabled(False)
        self.worker_thread.start()

    def _worker_done(self, result):
        self.progress.hide()
        self.login_btn.setEnabled(True)
        self.play_btn.setEnabled(True)
        if isinstance(self.worker, LoginWorker):
            self.account = result
            self._set_account_label()
            self.status.setText(f"Signed in as {result['name']}")
        else:
            self.status.setText(f"Minecraft started · PID {result['pid']}")
        self.worker = None

    def _worker_failed(self, message):
        self.progress.hide()
        self.login_btn.setEnabled(True)
        self.play_btn.setEnabled(True)
        self.status.setText("Action failed")
        QMessageBox.critical(self, "kTndlc", message)
        self.worker = None

    def open_settings(self):
        dialog = SettingsDialog(self.settings.get("microsoft_client_id", ""), self)
        if dialog.exec():
            self.settings["microsoft_client_id"] = dialog.client_id.text().strip()
            save_settings(self.settings)

    def sign_in(self):
        self._start_worker(LoginWorker(), self.settings.get("microsoft_client_id", ""))

    def play(self):
        if not self.account:
            QMessageBox.information(self, "kTndlc", "Сначала войди через Microsoft.")
            return
        self._start_worker(InstallLaunchWorker(), self.account, self.ram.value())


def main():
    app = QApplication(sys.argv)
    app.setApplicationName(APP_NAME)
    app.setFont(QFont("Segoe UI", 10))
    window = LauncherWindow()
    window.show()
    sys.exit(app.exec())


if __name__ == "__main__":
    main()
