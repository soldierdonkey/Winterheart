//! Writes minecraftinstance.json, the CurseForge app's instance file, for a clone that has none.
//! Lists the files of mods.json that CurseForge knows and that are on disk, so run ./fetch.sh first.
//! See docs/features/instance-file.md.

#![recursion_limit = "256"] // the json! blocks are long

mod addons;
mod loader;

use serde_json::json;
use std::ffi::OsString;
use std::fs;
use std::path::{Path, PathBuf, MAIN_SEPARATOR};
use std::process::ExitCode;

pub const FILE: &str = "minecraftinstance.json";
pub const MINECRAFT_VERSION: &str = "1.20.1";
/// Minecraft on CurseForge.
pub const GAME_ID: u32 = 432;
pub const NEVER: &str = "0001-01-01T00:00:00";
const PACK_NAME: &str = "Winterheart";
const FORGE_VERSION: &str = "47.4.10";

const HELP: &str = "\
Usage: ./generate-instance.sh [options]
Writes minecraftinstance.json for a clone that has none. Run ./fetch.sh first.
  --name <name>      instance name in the app (default: Winterheart)
  --forge <version>  Forge build, e.g. 47.4.10 (default: 47.4.10)
  --memory <MB>      heap size (default: the app's own setting)
  --force            replace an existing minecraftinstance.json, keeping it as a .bak file
  --help             show this text

Environment: MC_INSTALL overrides the CurseForge install dir (default: ../../Install, else the app's
default location).";

struct Options {
    name: String,
    forge: String,
    memory: Option<u64>,
    force: bool,
}

/// The options, or None for --help.
fn parse(args: impl Iterator<Item = String>) -> Result<Option<Options>, String> {
    let mut options = Options { name: PACK_NAME.into(), forge: FORGE_VERSION.into(), memory: None, force: false };
    let mut args = args;
    while let Some(arg) = args.next() {
        // Both "--name X" and "--name=X".
        let (option, inline) = match arg.split_once('=') {
            Some((option, value)) => (option, Some(value.to_string())),
            None => (arg.as_str(), None),
        };
        let mut value = || {
            inline.clone().or_else(|| args.next().filter(|v| !v.starts_with("--"))).ok_or(format!("{option} needs a value"))
        };
        match option {
            "--name" => options.name = value()?,
            "--forge" => options.forge = value()?,
            "--memory" => {
                let mb = value()?.parse().ok().filter(|mb| *mb > 0);
                options.memory = Some(mb.ok_or("--memory must be a positive number of MB")?);
            }
            "--force" if inline.is_none() => options.force = true,
            "--help" | "-h" if inline.is_none() => return Ok(None),
            _ => return Err(format!("unknown option {arg} (see --help)")),
        }
    }
    if !options.forge.starts_with(|c: char| c.is_ascii_digit()) {
        return Err(format!("--forge must be a version such as 47.4.10 (got {})", options.forge));
    }
    Ok(Some(options))
}

/// An environment variable, unless it is unset or empty.
fn env(name: &str) -> Option<OsString> {
    std::env::var_os(name).filter(|v| !v.is_empty())
}

/// The instance root as an absolute path, which the app stores.
fn game_dir() -> Result<PathBuf, String> {
    let dir = env("GENERATE_INSTANCE_GAME_DIR").map_or_else(|| PathBuf::from("."), PathBuf::from);
    let full = fs::canonicalize(&dir).map_err(|e| format!("can't open {}: {e}", dir.display()))?;
    // On Windows canonicalize returns \\?\C:\..., which isn't how the app writes paths.
    Ok(match full.to_str().and_then(|p| p.strip_prefix(r"\\?\")) {
        Some(plain) if !plain.starts_with("UNC") => PathBuf::from(plain),
        _ => full,
    })
}

/// The CurseForge install dir, found the way run-pack finds it (default_install in tools/run_pack/src/main.rs):
/// MC_INSTALL, else <minecraft>/Install/ next to the Instances/ folder, else the app's default location.
fn install_dir(root: &Path) -> PathBuf {
    if let Some(dir) = env("MC_INSTALL") {
        return PathBuf::from(dir);
    }
    if let Some(install) = root.ancestors().nth(2).map(|m| m.join("Install")) {
        if install.join("versions").is_dir() {
            return install;
        }
    }
    let (home, default) = if cfg!(windows) {
        ("USERPROFILE", "curseforge/minecraft/Install")
    } else {
        ("HOME", "Documents/curseforge/minecraft/Install")
    };
    Path::new(&env(home).unwrap_or_default()).join(default)
}

fn run(options: &Options) -> Result<(), String> {
    let root = game_dir()?;
    let target = root.join(FILE);
    if target.exists() && !options.force {
        return Err(format!("{FILE} already exists. The app keeps more in it than this tool can write; pass --force to replace it."));
    }
    let guid = uuid::Uuid::new_v4().to_string();
    let now = jiff::Timestamp::now().strftime("%Y-%m-%dT%H:%M:%S.%6fZ").to_string();
    let (loader, origin) = loader::mod_loader(&options.forge, &install_dir(&root), root.parent().unwrap_or(&root))?;
    let addons = addons::list(&root, &guid, &now)?;
    let count = addons.len();

    let instance = json!({
        "baseModLoader": loader,
        "isUnlocked": true,
        "javaArgsOverride": null,
        "lastPlayed": NEVER,
        "playedCount": 0,
        "timePlayed": 0,
        "manifest": null,
        "fileDate": NEVER,
        "installedModpack": null,
        "projectID": 0,
        "fileID": 0,
        "customAuthor": null,
        "modpackOverrides": [],
        "isMemoryOverride": options.memory.is_some(),
        "allocatedMemory": options.memory.unwrap_or(0),
        "memoryAllocatedType": u8::from(options.memory.is_some()),
        "profileImagePath": null,
        "groupId": null,
        "isVanilla": false,
        "guid": guid,
        "gameTypeID": GAME_ID,
        "installPath": format!("{}{MAIN_SEPARATOR}", root.display()),
        "name": options.name,
        "cachedScans": [],
        "isValid": true,
        "lastPreviousMatchUpdate": NEVER,
        "lastRefreshAttempt": NEVER,
        "isEnabled": true,
        "gameVersion": MINECRAFT_VERSION,
        "gameVersionFlavor": null,
        "gameVersionTypeId": null,
        "preferenceAlternateFile": false,
        "preferenceAutoInstallUpdates": false,
        "preferenceDeleteOrphanedDependencies": false,
        "preferenceDeleteSavedVariables": false,
        "preferenceReleaseType": 1,
        "preferenceModdingFolderPath": null,
        "syncProfile": {
            "PreferenceEnabled": false,
            "PreferenceAutoSync": true,
            "PreferenceAutoDelete": false,
            "PreferenceBackupSavedVariables": false,
            "GameInstanceGuid": "00000000-0000-0000-0000-000000000000",
            "SyncProfileID": 0,
            "SavedVariablesProfile": null,
            "LastSyncDate": NEVER,
        },
        "installDate": now,
        "installedAddons": addons,
        "installedGamePrerequisites": [],
        "wasNameManuallyChanged": false,
        "wasGameVersionTypeIdManuallyChanged": false,
    });

    // Written aside first, so a failure never leaves a half-written file.
    let cache = root.join(".cache");
    let partial = cache.join(FILE);
    fs::create_dir_all(&cache)
        .and_then(|()| fs::write(&partial, instance.to_string()))
        .map_err(|e| format!("can't write {}: {e}", partial.display()))?;
    if target.exists() {
        let backup = format!("{FILE}.{}.bak", jiff::ZonedDateTime::now().strftime("%Y%m%d-%H%M%S"));
        fs::rename(&target, root.join(&backup)).map_err(|e| format!("can't rename {FILE} to {backup}: {e}"))?;
        println!("Kept the old file as {backup}");
    }
    fs::rename(&partial, &target).map_err(|e| format!("can't move {} into place: {e}", partial.display()))?;
    println!("Wrote {FILE}: {}, Minecraft {MINECRAFT_VERSION}, forge-{} ({origin}), {count} addons", options.name, options.forge);
    Ok(())
}

fn main() -> ExitCode {
    let (message, code) = match parse(std::env::args().skip(1)) {
        Ok(None) => {
            println!("{HELP}");
            return ExitCode::SUCCESS;
        }
        Ok(Some(options)) => match run(&options) {
            Ok(()) => return ExitCode::SUCCESS,
            Err(message) => (message, 1),
        },
        Err(message) => (message, 2),
    };
    eprintln!("generate-instance: {message}");
    ExitCode::from(code)
}
