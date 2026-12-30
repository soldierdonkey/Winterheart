#!/usr/bin/env bash
# Creates a new Winterheart mod from this template.
#
#   ./new-mod.sh <mod_id> "<Mod Name>" "<one-line description>" [--dev] [--standalone [--private]]
#   ./new-mod.sh winterheart_foo "Winterheart: Foo" "Adds foo to Winterheart."
#   ./new-mod.sh foo "Foo" "Adds foo." --standalone
#
# --dev makes a DEV-ONLY mod (debug tooling): no CurseForge plugin, publish task or project id,
# and mods.toml gets displayTest="IGNORE_ALL_VERSION". Dev-only mods must never ship in the modpack export.
#
# --standalone gives the mod its own GitHub repo, mounted here as a git submodule. It asks for confirmation,
# then creates the repo (public, or private with --private) and pushes the new mod to it. Such a mod must not
# depend on a core mod specific to this modpack, must have use cases outside it, and its id has no
# winterheart_ prefix. Needs gh, logged in. See docs/features/submodules.md.
#
# Needs Rust: the text edits are done by tools/new_mod, which this builds.
set -euo pipefail

usage() { sed -n '2,14p' "$0" | sed 's/^# \{0,1\}//'; exit "${1:-1}"; }
die() { echo "new-mod: $*" >&2; exit 1; }

[ $# -ge 1 ] && { [ "$1" = -h ] || [ "$1" = --help ]; } && usage 0
[ $# -lt 3 ] && usage
ID="$1"; NAME="$2"; DESC="$3"; shift 3
DEV="" STANDALONE="" VISIBILITY=public
while [ $# -gt 0 ]; do
  case "$1" in
    --dev) DEV=--dev ;;
    --standalone) STANDALONE=yes ;;
    --private) VISIBILITY=private ;;
    *) die "unknown option $1" ;;
  esac
  shift
done
[[ "$ID" =~ ^[a-z][a-z0-9_]*$ ]] || die "mod_id must be lowercase letters, digits and underscores"
[ "$VISIBILITY" = public ] || [ -n "$STANDALONE" ] || die "--private only applies with --standalone"

HERE="$(cd "$(dirname "$0")" && pwd -P)"
ROOT="$(cd "$HERE/../.." && pwd -P)"
DEST="$HERE/../$ID"
[ -e "$DEST" ] && die "$DEST already exists"
cargo build --quiet --release --manifest-path "$ROOT/tools/new_mod/Cargo.toml"
TOOL="$ROOT/tools/new_mod/target/release/new-mod"

# Everything that can fail is checked before asking, and nothing is created before a yes.
if [ -n "$STANDALONE" ]; then
  PACK_ID="winterheart"
  if [ "$ID" = "$PACK_ID" ] || [[ "$ID" == "${PACK_ID}_"* ]]; then
    die "standalone mods skip the ${PACK_ID}_ prefix: pick an id that makes sense outside this modpack"
  fi
  [ "$(git -C "$ROOT" rev-parse --show-toplevel 2>/dev/null || true)" = "$ROOT" ] || die "$ROOT is not a git repo"
  git -C "$ROOT" diff --quiet -- .gitmodules || die ".gitmodules has unstaged changes: stage or revert them first"
  if [ -n "$(git -C "$ROOT" ls-files -- "mod-src/$ID")" ] ||
     (cd "$ROOT" && [ -e "$(git rev-parse --git-path "modules/mod-src/$ID")" ]); then
    die "git already knows mod-src/$ID (tracked files, or a leftover submodule in .git/modules/mod-src/$ID)"
  fi
  command -v gh >/dev/null || die "--standalone needs the GitHub CLI (gh)"
  OWNER="$(gh api user --jq .login 2>/dev/null)" || die "gh can't reach GitHub or isn't logged in (gh auth login)"
  gh repo view "$OWNER/$ID" >/dev/null 2>&1 && die "https://github.com/$OWNER/$ID already exists"
  URL="https://github.com/$OWNER/$ID.git"

  [ -t 0 ] || die "--standalone asks for confirmation: run it in an interactive terminal"
  cat <<WARN
WARNING: this creates a NEW GitHub repository.

  Repository:  https://github.com/$OWNER/$ID  ($(echo "$VISIBILITY" | tr '[:lower:]' '[:upper:]'))
  Pushed:      the new mod, as its first commit on main
  This repo:   gets it as a git submodule at mod-src/$ID (staged, not committed)

A standalone mod must meet both:
  1. It does not depend on a core mod specific to this modpack.
  2. It has use cases outside this modpack.

WARN
  read -r -p "Create the repository? [y/N] " answer || answer=
  case "$answer" in [yY]|[yY][eE][sS]) ;; *) echo "Nothing was created."; exit 1 ;; esac

  # Scaffold outside this repo; the submodule is cloned into mod-src/ after the push.
  WORK="$(mktemp -d)"
  CREATED="" DONE=""
  cleanup() {
    if [ -n "$CREATED" ] && [ -z "$DONE" ]; then
      cat >&2 <<FAIL

new-mod: failed after creating https://github.com/$OWNER/$ID. The new mod is kept in $WORK/$ID.
To finish by hand (skip what already worked):
  git -C "$WORK/$ID" push $URL main
  git -C "$ROOT" submodule add -b main $URL mod-src/$ID
  add !mods/$ID-*.jar to .gitignore
Or delete the repository on GitHub, remove $ROOT/mod-src/$ID and
$ROOT/.git/modules/mod-src/$ID if present, and run this again.
FAIL
    else
      rm -rf "$WORK"
    fi
  }
  trap cleanup EXIT
  DEST="$WORK/$ID"
fi

# winterheart_foo -> CamelCase class name
CLASS="$(echo "$ID" | awk -F_ '{for(i=1;i<=NF;i++) printf toupper(substr($i,1,1)) substr($i,2)}')"

mkdir "$DEST"
( cd "$HERE" && tar --exclude=new-mod.sh --exclude=build --exclude=.gradle --exclude=run --exclude=bin -cf - . ) | tar -xf - -C "$DEST"

# Rename placeholder paths (deepest first)
find "$DEST" -depth -name '*__MOD_*' | while read -r p; do
  d="$(dirname "$p")"; b="$(basename "$p")"
  b="${b//__MOD_ID__/$ID}"; b="${b//__MOD_CLASS__/$CLASS}"
  mv "$p" "$d/$b"
done

# Replace placeholders inside text files
"$TOOL" fill "$DEST" "$ID" "$CLASS" "$NAME" "$DESC"
[ -z "$DEV" ] || "$TOOL" dev "$DEST" "$ID"

if [ -n "$STANDALONE" ]; then
  # The mod's own repo: no pack branding in the README, and its own ignore and line-ending rules.
  "$TOOL" standalone "$DEST" "$ID"
  printf '%s\n' .DS_Store .idea/ '*.iml' build/ .gradle/ bin/ out/ run/ > "$DEST/.gitignore"
  printf '%s\n' 'gradlew text eol=lf' '*.sh text eol=lf' '*.bat text eol=crlf' '*.jar binary' > "$DEST/.gitattributes"
  chmod +x "$DEST/gradlew"

  git -C "$DEST" init -q
  git -C "$DEST" symbolic-ref HEAD refs/heads/main
  # Commit as whoever commits to this repo.
  for key in user.name user.email; do
    value="$(git -C "$ROOT" config "$key" || true)"
    [ -z "$value" ] || git -C "$DEST" config "$key" "$value"
  done
  git -C "$DEST" add -A
  git -C "$DEST" commit -q -m "$ID: create from the mod template"

  gh repo create "$OWNER/$ID" "--$VISIBILITY" --description "$DESC" >/dev/null
  CREATED=yes
  # Authenticate as the gh account that now owns the repo, whatever git has cached.
  auth=(-c credential.helper= -c 'credential.helper=!gh auth git-credential')
  git -C "$DEST" "${auth[@]}" push -q "$URL" main
  git -C "$ROOT" "${auth[@]}" submodule add -q -b main "$URL" "mod-src/$ID"

  # The jar doesn't match the pack's own-mod pattern, so it needs its own exception to stay in git.
  "$TOOL" gitignore "$ROOT/.gitignore" "!mods/$ID-*.jar"

  DONE=yes
  echo "Created https://github.com/$OWNER/$ID and added it at mod-src/$ID ($CLASS${DEV:+, dev-only})"
  echo "Next: write the Java/data and a LICENSE if you want one, build, and commit in mod-src/$ID."
  echo "Then follow docs/features/submodules.md#adding-a-new-submodule-mod (doc, feature-map, README index, CHANGELOG, update-pointers.sh)."
else
  echo "Created $DEST ($CLASS${DEV:+, dev-only})"
  echo "Next: write the Java/data, then follow docs/features/winterheart-mod-template.md (doc, feature-map, README index, CHANGELOG)."
fi
[ "$DEV" = "--dev" ] && echo "DEV-ONLY: add it to the never-export list (see docs/features/winterheart-mod-template.md#dev-only-mods)."
exit 0
