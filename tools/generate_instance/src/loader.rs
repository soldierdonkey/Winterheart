//! The baseModLoader block.

use crate::{FILE, MINECRAFT_VERSION};
use serde_json::{json, Value};
use std::fs;
use std::path::Path;

/// The baseModLoader block, and where it came from.
pub fn mod_loader(forge: &str, install: &Path, instances: &Path) -> Result<(Value, String), String> {
    let name = format!("forge-{forge}");
    // Another instance on the same build has the complete block, install profile included.
    if let Some((loader, instance)) = copy(&name, instances) {
        return Ok((loader, format!("copied from {instance}")));
    }
    let full = format!("{MINECRAFT_VERSION}-{forge}");
    let version = install.join("versions").join(&name).join(format!("{name}.json"));
    let version_json = if version.is_file() {
        Some(fs::read_to_string(&version).map_err(|e| format!("can't read {}: {e}", version.display()))?)
    } else {
        None
    };
    let origin = match version_json {
        Some(_) => "from the installed Forge, without its install profile",
        None => "name only, this Forge build isn't installed",
    };
    let loader = json!({
        "forgeVersion": forge,
        "name": name,
        "type": 1,
        "downloadUrl": format!("https://modloaders.forgecdn.net/647622546/maven/net/minecraftforge/forge/{full}/forge-{full}.jar"),
        "filename": format!("forge-{full}.jar"),
        "installMethod": 3,
        "latest": false,
        "recommended": false,
        "versionJson": version_json,
        "librariesInstallLocation": format!("{{0}}/libraries/net/minecraftforge/forge/{full}"),
        "minecraftVersion": MINECRAFT_VERSION,
        "installProfileJson": null,
    });
    Ok((loader, origin.to_string()))
}

/// The first complete block for this build among the instances, and that instance's folder name.
fn copy(name: &str, instances: &Path) -> Option<(Value, String)> {
    let mut folders: Vec<_> = fs::read_dir(instances).ok()?.filter_map(Result::ok).map(|e| e.path()).collect();
    folders.sort();
    folders.into_iter().find_map(|folder| {
        // Files that are missing or unreadable are skipped.
        let mut instance: Value = serde_json::from_slice(&fs::read(folder.join(FILE)).ok()?).ok()?;
        let loader = instance.get_mut("baseModLoader")?.take();
        let filled = |key: &str| loader[key].as_str().is_some_and(|s| !s.is_empty());
        let complete = filled("versionJson") && filled("installProfileJson");
        (complete && loader["name"] == name && loader["minecraftVersion"] == MINECRAFT_VERSION)
            .then(|| (loader, folder.file_name().unwrap_or_default().to_string_lossy().into_owned()))
    })
}
