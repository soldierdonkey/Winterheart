//! The installedAddons list, from mods.json and the files on disk.

use crate::{GAME_ID, MINECRAFT_VERSION, NEVER};
use md5::Md5;
use serde::Deserialize;
use serde_json::{json, Value};
use sha1::{Digest, Sha1};
use std::fs;
use std::path::Path;

/// Shader packs aren't here: no launcher file to copy the category section from was available, and the app
/// doesn't need them listed to run the pack.
#[derive(Deserialize)]
struct Manifest {
    #[serde(default)]
    mods: Vec<Entry>,
    #[serde(default)]
    resourcepacks: Vec<Entry>,
}

#[derive(Deserialize)]
#[serde(rename_all = "camelCase")]
struct Entry {
    file: String,
    source: String,
    sha1: Option<String>,
    url: Option<String>,
    page: Option<String>,
    project_id: Option<u64>,
    file_id: Option<u64>,
}

/// A mods.json list and the launcher's category section for it.
struct Section {
    dir: &'static str,
    package_type: u32,
    category: u32,
    json: Value,
}

fn mods() -> Section {
    Section {
        dir: "mods",
        package_type: 6,
        category: 6,
        json: json!({"id": 8, "gameId": GAME_ID, "name": "Mods", "packageType": 6, "path": "mods",
            "initialInclusionPattern": ".", "gameCategoryId": 6}),
    }
}

fn resourcepacks() -> Section {
    Section {
        dir: "resourcepacks",
        package_type: 3,
        category: 12,
        json: json!({"id": 9, "gameId": GAME_ID, "name": "Resource Packs", "packageType": 3, "path": "resourcepacks",
            "initialInclusionPattern": r"([^\/\\]+\.zip)$", "extraIncludePattern": r"([^\/\\]+\.zip)$",
            "gameCategoryId": 12}),
    }
}

/// The addons to list. Fails if a file that should be on disk isn't, or differs from mods.json.
pub fn list(root: &Path, guid: &str, now: &str) -> Result<Vec<Value>, String> {
    let path = root.join("mods.json");
    let text = fs::read_to_string(&path).map_err(|e| format!("can't read {}: {e}", path.display()))?;
    let manifest: Manifest = serde_json::from_str(&text).map_err(|e| format!("{}: {e}", path.display()))?;

    let (mut found, mut missing) = (Vec::new(), Vec::new());
    for (section, entries) in [(mods(), manifest.mods), (resourcepacks(), manifest.resourcepacks)] {
        for entry in entries {
            let (Some(project), Some(file_id)) = (entry.project_id.filter(|id| *id != 0), entry.file_id.filter(|id| *id != 0)) else {
                continue;
            };
            let sha1 = entry.sha1.as_deref().ok_or_else(|| format!("mods.json: {} needs a sha1", entry.file))?;
            let path = root.join(section.dir).join(&entry.file);
            let data = if path.is_file() {
                Some(fs::read(&path).map_err(|e| format!("can't read {}: {e}", path.display()))?)
            } else {
                None
            };
            match data.filter(|d| hex(&Sha1::digest(d)) == sha1) {
                Some(data) => found.push(addon(&entry, (project, file_id, sha1), &section, data, &path, guid, now)),
                None => missing.push(format!("\n  {}/{}", section.dir, entry.file)),
            }
        }
    }
    if missing.is_empty() {
        Ok(found)
    } else {
        Err(format!("missing or different from mods.json, run ./fetch.sh first:{}", missing.concat()))
    }
}

fn addon(entry: &Entry, ids: (u64, u64, &str), section: &Section, data: Vec<u8>, path: &Path, guid: &str, now: &str) -> Value {
    let (project, file_id, sha1) = ids;
    let name = &entry.file;
    // fetch --generate uses another source only when the author opted out of third-party downloads.
    let open_download = entry.source == "curseforge";
    let site = entry.page.as_deref()
        .filter(|page| page.starts_with("https://www.curseforge.com/"))
        .and_then(|page| page.split("/files/").next());
    let title = match site.and_then(|s| s.rsplit('/').next()) {
        Some(slug) => title_case(slug),
        None => Path::new(name).file_stem().unwrap_or_default().to_string_lossy().into_owned(),
    };
    let (size, md5) = (data.len(), hex(&Md5::digest(&data)));
    json!({
        "instanceID": uuid::Uuid::new_v4().to_string(),
        "modSource": 0,
        "addonID": project,
        "gameID": GAME_ID,
        "categoryClassID": section.category,
        "categorySection": section.json,
        "categoryIds": [],
        "gameInstanceID": guid,
        "name": title,
        "modFolderPath": path.parent().unwrap_or(path).to_string_lossy(),
        "fileNameOnDisk": name,
        "authors": [],
        "primaryAuthor": null,
        "primaryCategoryId": 0,
        "packageType": section.package_type,
        "webSiteURL": site,
        "issuesURL": null,
        "wikiURL": null,
        "thumbnailUrl": null,
        "tags": [],
        "installedFile": {
            "id": file_id,
            "fileName": name,
            "fileDate": NEVER,
            "fileLength": size,
            "releaseType": 1,
            "fileStatus": 4,
            "downloadUrl": entry.url.as_ref().filter(|_| open_download),
            "isAlternate": false,
            "alternateFileId": 0,
            "serverPackFileId": 0,
            "dependencies": [],
            "isAvailable": true,
            "modules": [],
            "packageFingerprint": fingerprint(data),
            "gameVersion": [MINECRAFT_VERSION],
            "sortableGameVersion": [],
            "isCompatibleWithClient": false,
            "isEarlyAccessContent": false,
            "restrictProjectFileAccess": 0,
            "projectStatus": 4,
            "projectId": project,
            "fileNameOnDisk": name,
            "hashes": [{"type": 1, "value": sha1}, {"type": 2, "value": md5}],
        },
        "dateInstalled": now,
        "dateUpdated": now,
        "status": 5, // up to date
        "installSource": 0,
        "preferenceReleaseType": null,
        "preferenceAutoInstallUpdates": null,
        "preferenceAlternateFile": false,
        "isEnabled": true,
        "isLocked": false,
        "filePaths": [path.to_string_lossy()],
        "preferenceIsIgnored": false,
        "isModified": false,
        "isWorkingCopy": false,
        "isFuzzyMatch": false,
        "manifestName": null,
        "installedTargets": [],
        "latestFile": null,
        "allowModDistribution": open_download,
        "exportDisabledReason": 0,
        "groupId": null,
    })
}

/// CurseForge's file fingerprint: MurmurHash2 (seed 1) of the bytes without whitespace.
fn fingerprint(mut data: Vec<u8>) -> u32 {
    const M: u32 = 0x5BD1_E995;
    data.retain(|b| !matches!(b, b'\t' | b'\n' | b'\r' | b' '));
    let mut h = 1 ^ data.len() as u32;
    let mut words = data.chunks_exact(4);
    for word in &mut words {
        let k = u32::from_le_bytes([word[0], word[1], word[2], word[3]]).wrapping_mul(M);
        h = h.wrapping_mul(M) ^ (k ^ (k >> 24)).wrapping_mul(M);
    }
    let rest = words.remainder();
    if !rest.is_empty() {
        let k = rest.iter().rev().fold(0, |k, b| k << 8 | u32::from(*b));
        h = (h ^ k).wrapping_mul(M);
    }
    h = (h ^ (h >> 13)).wrapping_mul(M);
    h ^ (h >> 15)
}

/// A project's URL slug as a name: "just-enough-items-3d" -> "Just Enough Items 3D".
fn title_case(slug: &str) -> String {
    let mut after_letter = false;
    slug.chars()
        .map(|c| {
            let c = if c == '-' { ' ' } else if after_letter { c.to_ascii_lowercase() } else { c.to_ascii_uppercase() };
            after_letter = c.is_alphabetic();
            c
        })
        .collect()
}

fn hex(bytes: &[u8]) -> String {
    bytes.iter().map(|b| format!("{b:02x}")).collect()
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn fingerprints() {
        // From the Python version, whose output matched the app's own fingerprints.
        let known: [(&[u8], u32); 6] = [
            (b"", 1540447798),
            (b"a", 626045324),
            (b"ab c", 1621425345),
            (b"hello world\r\n", 2824650221),
            (b"abcdefgh", 1080400154),
            (b"\xff\xfe\xfd\xfc\xfb\xfa\xf9", 2420652382),
        ];
        for (data, expected) in known {
            assert_eq!(fingerprint(data.to_vec()), expected, "{data:?}");
        }
    }

    #[test]
    fn titles() {
        assert_eq!(title_case("just-enough-items-3d"), "Just Enough Items 3D");
        assert_eq!(title_case("l2-library"), "L2 Library");
    }
}
