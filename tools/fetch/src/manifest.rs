//! The mods.json format, and the helpers both commands use.

use serde::{Deserialize, Serialize};
use sha1::{Digest, Sha1};
use std::fs::{self, File};
use std::io;
use std::path::Path;
use std::time::Duration;

pub const FILE: &str = "mods.json";
const USER_AGENT: &str = "winterheart-fetch";

#[derive(Serialize, Deserialize, Clone, Copy, PartialEq, Eq, Debug)]
#[serde(rename_all = "lowercase")]
pub enum Source {
    /// Downloaded from the CurseForge CDN.
    Curseforge,
    /// Downloaded from the Modrinth CDN.
    Modrinth,
    /// Downloaded by the user in a browser.
    Manual,
    /// Tracked in git.
    Repo,
}

#[derive(Serialize, Deserialize, Clone, Debug)]
#[serde(rename_all = "camelCase")]
pub struct Entry {
    pub file: String,
    pub source: Source,
    #[serde(skip_serializing_if = "Option::is_none")]
    pub sha1: Option<String>,
    #[serde(skip_serializing_if = "Option::is_none")]
    pub size: Option<u64>,
    #[serde(skip_serializing_if = "Option::is_none")]
    pub url: Option<String>,
    #[serde(skip_serializing_if = "Option::is_none")]
    pub page: Option<String>,
    #[serde(skip_serializing_if = "Option::is_none")]
    pub project_id: Option<u64>,
    #[serde(skip_serializing_if = "Option::is_none")]
    pub file_id: Option<u64>,
}

impl Entry {
    pub fn repo(file: &str) -> Entry {
        Entry { file: file.to_string(), source: Source::Repo, sha1: None, size: None, url: None, page: None, project_id: None, file_id: None }
    }

    /// Rejects entries that could write outside their folder or can't be verified.
    fn validate(&self, folder: Folder) -> Result<(), String> {
        let name = &self.file;
        if name.contains(['/', '\\', ':']) || name.starts_with('.') || !name.ends_with(folder.suffix) {
            return Err(format!("{FILE}: bad file name {name:?}"));
        }
        if self.source == Source::Repo {
            return Ok(());
        }
        let hex = |h: &String| h.len() == 40 && h.bytes().all(|b| b.is_ascii_digit() || (b'a'..=b'f').contains(&b));
        if !self.sha1.as_ref().is_some_and(hex) || self.size.is_none() {
            return Err(format!("{FILE}: {name} needs a lowercase sha1 and a size"));
        }
        let needed = if self.source == Source::Manual { &self.page } else { &self.url };
        if !needed.as_ref().is_some_and(|u| u.starts_with("https://")) {
            return Err(format!("{FILE}: {name} needs an https url (manual entries: page)"));
        }
        Ok(())
    }
}

/// A folder the manifest fills, and the files in it that the manifest covers.
#[derive(Clone, Copy, PartialEq, Eq, Debug)]
pub struct Folder {
    pub dir: &'static str,
    pub suffix: &'static str,
}

pub const MODS: Folder = Folder { dir: "mods", suffix: ".jar" };
pub const RESOURCEPACKS: Folder = Folder { dir: "resourcepacks", suffix: ".zip" };
pub const SHADERPACKS: Folder = Folder { dir: "shaderpacks", suffix: ".zip" };
pub const FOLDERS: [Folder; 3] = [MODS, RESOURCEPACKS, SHADERPACKS];

#[derive(Serialize, Deserialize, Default)]
pub struct Manifest {
    pub mods: Vec<Entry>,
    #[serde(default)]
    pub resourcepacks: Vec<Entry>,
    #[serde(default)]
    pub shaderpacks: Vec<Entry>,
}

impl Manifest {
    pub fn entries(&self, folder: Folder) -> &[Entry] {
        match folder {
            MODS => &self.mods,
            RESOURCEPACKS => &self.resourcepacks,
            SHADERPACKS => &self.shaderpacks,
            _ => unreachable!("no manifest list for {}/", folder.dir),
        }
    }

    pub fn set_entries(&mut self, folder: Folder, entries: Vec<Entry>) {
        match folder {
            MODS => self.mods = entries,
            RESOURCEPACKS => self.resourcepacks = entries,
            SHADERPACKS => self.shaderpacks = entries,
            _ => unreachable!("no manifest list for {}/", folder.dir),
        }
    }
}

pub fn load(path: &Path) -> Result<Manifest, String> {
    let text = fs::read_to_string(path).map_err(|e| format!("can't read {}: {e}", path.display()))?;
    let manifest: Manifest = serde_json::from_str(&text).map_err(|e| format!("{}: {e}", path.display()))?;
    for folder in FOLDERS {
        for entry in manifest.entries(folder) {
            entry.validate(folder)?;
        }
    }
    Ok(manifest)
}

pub fn sha1_file(path: &Path) -> io::Result<String> {
    let mut hasher = Sha1::new();
    io::copy(&mut File::open(path)?, &mut hasher)?;
    Ok(hasher.finalize().iter().map(|b| format!("{b:02x}")).collect())
}

/// Names of the folder's files with its suffix, sorted. Subfolders (unzipped packs) belong to git.
pub fn files(root: &Path, folder: Folder) -> Result<Vec<String>, String> {
    let dir = &root.join(folder.dir);
    let read = match fs::read_dir(dir) {
        Ok(read) => read,
        Err(e) if e.kind() == io::ErrorKind::NotFound => return Ok(Vec::new()),
        Err(e) => return Err(format!("can't list {}: {e}", dir.display())),
    };
    let mut names: Vec<String> = read
        .filter_map(Result::ok)
        .filter(|e| e.path().is_file())
        .filter_map(|e| e.file_name().into_string().ok())
        .filter(|n| n.ends_with(folder.suffix) && !n.starts_with('.'))
        .collect();
    names.sort();
    Ok(names)
}

pub fn agent() -> ureq::Agent {
    ureq::AgentBuilder::new()
        .user_agent(USER_AGENT)
        .timeout_connect(Duration::from_secs(30))
        .timeout_read(Duration::from_secs(60))
        .build()
}
