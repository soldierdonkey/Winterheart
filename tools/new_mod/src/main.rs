//! The text edits of mod-src/_template/new-mod.sh, which builds and runs this. Not meant to be run by hand.
//! See docs/features/winterheart-mod-template.md.

use std::fs;
use std::path::Path;
use std::process::ExitCode;

const USAGE: &str = "\
Usage (called by mod-src/_template/new-mod.sh):
  new-mod fill <mod-dir> <mod_id> <ModClass> <name> <description>   fill the __MOD_*__ placeholders
  new-mod dev <mod-dir> <mod_id>                                    make it a dev-only mod
  new-mod standalone <mod-dir> <mod_id>                             drop the modpack wording from the README
  new-mod gitignore <file> <line>                                   add a line to the pack's .gitignore";

/// The template's text files that can hold placeholders.
const EXTENSIONS: [&str; 7] = ["java", "gradle", "properties", "toml", "md", "json", "mcmeta"];

// Raw strings, because new-pack.sh fills in the pack's name.
const ADD_ON: &str = r#"**An add-on for the Winterheart modpack.**"#;
const INTERNAL: &str = r#"**Internal tooling for the Winterheart development instance.**"#;
const CREDITS: &str = r#" for the Winterheart modpack. License:"#;

/// Rewrites a text file. The edit sees LF line endings; a CRLF file (a Windows checkout) stays CRLF.
fn edit(path: &Path, change: impl FnOnce(String) -> String) -> Result<(), String> {
    let old = fs::read_to_string(path).map_err(|e| format!("can't read {}: {e}", path.display()))?;
    let crlf = old.contains("\r\n");
    let mut new = change(old.replace("\r\n", "\n"));
    if crlf {
        new = new.replace('\n', "\r\n");
    }
    if new == old {
        return Ok(());
    }
    fs::write(path, new).map_err(|e| format!("can't write {}: {e}", path.display()))
}

/// Removes everything from `start` up to `end`, if both are there. `end` itself stays.
fn cut(text: String, start: &str, end: &str) -> String {
    let Some(from) = text.find(start) else { return text };
    let Some(length) = text[from..].find(end) else { return text };
    format!("{}{}", &text[..from], &text[from + length..])
}

fn fill(dir: &Path, values: &[(&str, &str)]) -> Result<(), String> {
    let error = |e| format!("can't list {}: {e}", dir.display());
    for entry in fs::read_dir(dir).map_err(error)? {
        let entry = entry.map_err(error)?;
        let (path, kind) = (entry.path(), entry.file_type().map_err(error)?);
        if kind.is_dir() {
            if !path.ends_with("gradle/wrapper") {
                fill(&path, values)?;
            }
        } else if kind.is_file() && path.extension().is_some_and(|x| EXTENSIONS.iter().any(|e| x == *e)) {
            edit(&path, |text| values.iter().fold(text, |text, (key, value)| text.replace(key, value)))?;
        }
    }
    Ok(())
}

fn dev(dir: &Path, id: &str) -> Result<(), String> {
    edit(&dir.join("build.gradle"), |text| {
        const END: &str = "// ---- end CurseForge publishing ----\n";
        cut(text, "// ---- CurseForge publishing", END)
            .replacen(END, "", 1)
            .replace("    id 'net.darkhax.curseforgegradle' version '1.1.28'\n", "")
    })?;
    edit(&dir.join("gradle.properties"), |mut text| {
        if let Some(at) = text.find("\n## CurseForge") {
            text.truncate(at + 1);
        }
        text
    })?;
    edit(&dir.join("src/main/resources/META-INF/mods.toml"), |text| text.replace("# displayTest=", "displayTest="))?;
    edit(&dir.join("README.md"), |text| {
        let banner = format!(
            "\n> **⚠ Do not ship this mod.** Leave `{id}-*.jar` out of the modpack export. It is not published to CurseForge.\n\n\
             Forge 1.20.1 mod by"
        );
        cut(text, "### Publishing to CurseForge", "\n## Credits")
            .replace(ADD_ON, INTERNAL)
            .replacen("\nForge 1.20.1 mod by", &banner, 1)
    })
}

fn standalone(dir: &Path, id: &str) -> Result<(), String> {
    let copied = format!(" and copied into the instance's `mods/` folder, replacing any older `{id}-*.jar`.");
    let copied_if = format!(
        ". In a checkout at `mod-src/{id}/` inside a modpack instance, it is also copied into the instance's `mods/` \
         folder, replacing any older `{id}-*.jar`."
    );
    edit(&dir.join("README.md"), |text| {
        text.replace(&format!("{ADD_ON} "), "")
            .replace(&format!("{INTERNAL} "), "")
            .replace(CREDITS, ". License:")
            .replace(&copied, &copied_if)
    })
}

/// Adds the line above the third-party jars, or at the end.
fn gitignore(file: &Path, line: &str) -> Result<(), String> {
    if !file.exists() {
        return fs::write(file, format!("{line}\n")).map_err(|e| format!("can't write {}: {e}", file.display()));
    }
    edit(file, |text| {
        let mut lines: Vec<&str> = text.lines().collect();
        if lines.contains(&line) {
            return text;
        }
        let at = lines.iter().position(|l| l.starts_with("# Third-party jars kept in git")).unwrap_or(lines.len());
        lines.insert(at, line);
        lines.join("\n") + "\n"
    })
}

fn main() -> ExitCode {
    let args: Vec<String> = std::env::args().skip(1).collect();
    let args: Vec<&str> = args.iter().map(String::as_str).collect();
    let result = match args[..] {
        ["fill", dir, id, class, name, description] => fill(
            Path::new(dir),
            &[("__MOD_ID__", id), ("__MOD_CLASS__", class), ("__MOD_NAME__", name), ("__MOD_DESCRIPTION__", description)],
        ),
        ["dev", dir, id] => dev(Path::new(dir), id),
        ["standalone", dir, id] => standalone(Path::new(dir), id),
        ["gitignore", file, line] => gitignore(Path::new(file), line),
        _ => {
            eprintln!("{USAGE}");
            return ExitCode::from(2);
        }
    };
    if let Err(message) = result {
        eprintln!("new-mod: {message}");
        return ExitCode::FAILURE;
    }
    ExitCode::SUCCESS
}
