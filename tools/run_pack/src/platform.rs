//! Everything that differs between Unix (macOS) and Windows.

use std::fs::OpenOptions;
use std::path::{Path, PathBuf};
use std::process::{Child, Command, ExitStatus, Stdio};

/// This OS's name in the version JSONs' rules.
pub const OS_NAME: &str = if cfg!(windows) {
    "windows"
} else if cfg!(target_os = "macos") {
    "osx"
} else {
    "linux"
};
pub const CLASSPATH_SEPARATOR: &str = if cfg!(windows) { ";" } else { ":" };

/// CurseForge's Java 17 under `<install>/java`, or None if it isn't at a known path.
pub fn bundled_java(install: &Path) -> Option<PathBuf> {
    let candidates: &[&str] = if cfg!(windows) {
        &[
            "bin/java.exe",
            "windows-x64/java-runtime-gamma/bin/java.exe",
        ]
    } else {
        &["Contents/Home/bin/java", "bin/java"]
    };
    let root = install.join("java").join("java-runtime-gamma");
    candidates
        .iter()
        .map(|c| root.join(native(c)))
        .find(|p| p.is_file())
}

/// `path` with this OS's separators. The version JSONs and Git Bash use `/` on Windows too.
pub fn native(path: &str) -> String {
    if cfg!(windows) {
        path.replace('/', "\\")
    } else {
        path.to_string()
    }
}

/// Makes a new file readable by its owner only. On Windows it inherits the folder's permissions.
pub fn private_file(options: &mut OpenOptions) -> &mut OpenOptions {
    #[cfg(unix)]
    std::os::unix::fs::OpenOptionsExt::mode(options, 0o600);
    options
}

/// Exit code of the game, with a Unix signal as 128 + its number.
pub fn exit_code(status: ExitStatus) -> i32 {
    #[cfg(unix)]
    if let Some(signal) = std::os::unix::process::ExitStatusExt::signal(&status) {
        return 128 + signal;
    }
    status.code().unwrap_or(1)
}

/// Keeps the terminal's Ctrl-C away from the game; run-pack stops it itself.
pub fn detach(command: &mut Command) {
    #[cfg(unix)]
    std::os::unix::process::CommandExt::process_group(command, 0);
    #[cfg(windows)]
    {
        const CREATE_NEW_PROCESS_GROUP: u32 = 0x0000_0200;
        // No shared console either, so closing the terminal doesn't end a game left running.
        const CREATE_NO_WINDOW: u32 = 0x0800_0000;
        std::os::windows::process::CommandExt::creation_flags(
            command,
            CREATE_NEW_PROCESS_GROUP | CREATE_NO_WINDOW,
        );
    }
}

/// Asks the game to exit. Returns false where that isn't possible: Windows has no SIGTERM.
pub fn terminate(child: &Child) -> bool {
    #[cfg(unix)]
    unsafe {
        libc::kill(child.id() as i32, libc::SIGTERM) == 0
    }
    #[cfg(windows)]
    {
        let _ = child;
        false
    }
}

/// True if a game with this game directory is running, whoever started it.
#[cfg(unix)]
pub fn is_running(game_dir: &Path) -> bool {
    Command::new("pgrep")
        .args(["-f", "--", &format!("--gameDir {}", game_dir.display())])
        .stdout(Stdio::null())
        .status()
        .is_ok_and(|s| s.success())
}

/// True if a game with this game directory is running, whoever started it.
#[cfg(windows)]
pub fn is_running(game_dir: &Path) -> bool {
    // The path goes through the environment, so it needs no quoting. Exit code 3 means found.
    let script = r#"$ErrorActionPreference = 'Stop'
$re = '--gameDir\s+"?' + [regex]::Escape($env:RUN_PACK_FIND) + '\\?(["\s]|$)'
$games = Get-CimInstance Win32_Process -Filter "Name = 'java.exe' OR Name = 'javaw.exe'"
if ($games | Where-Object { "$($_.CommandLine)".Replace('/', '\') -match $re }) { exit 3 }
exit 0"#;
    let code = Command::new("powershell.exe")
        .args(["-NoProfile", "-NonInteractive", "-Command", script])
        .env("RUN_PACK_FIND", game_dir)
        .stdin(Stdio::null())
        .stdout(Stdio::null())
        .stderr(Stdio::null())
        .status()
        .ok()
        .and_then(|s| s.code());
    if !matches!(code, Some(0 | 3)) {
        eprintln!("Can't check whether this instance is already running (PowerShell query failed)");
    }
    code == Some(3)
}

/// macOS can't run the client without a window, so the window exists but the app is kept hidden.
/// NSRunningApplication.hide needs no Accessibility permission. Elsewhere the window stays visible.
#[cfg(target_os = "macos")]
pub fn hide_app(pid: u32) {
    let script = r#"ObjC.import("AppKit");
    function run(a) {
      var app = $.NSRunningApplication.runningApplicationWithProcessIdentifier(parseInt(a[0]));
      if (!app.isNil() && !app.isHidden) app.hide;
    }"#;
    let _ = Command::new("osascript")
        .args(["-l", "JavaScript", "-e", script, &pid.to_string()])
        .stdout(Stdio::null())
        .stderr(Stdio::null())
        .status();
}
#[cfg(not(target_os = "macos"))]
pub fn hide_app(_pid: u32) {}
