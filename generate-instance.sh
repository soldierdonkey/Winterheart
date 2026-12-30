#!/usr/bin/env bash
# Writes minecraftinstance.json, the CurseForge app's instance file, for a clone that has none. Builds and runs
# the Rust tool in tools/generate_instance. ./generate-instance.sh --help lists the options.
# See docs/features/instance-file.md.
set -euo pipefail
DIR="$(cd "$(dirname "$0")" && pwd)"
cargo build --quiet --release --manifest-path "$DIR/tools/generate_instance/Cargo.toml"
GENERATE_INSTANCE_GAME_DIR="$DIR" exec "$DIR/tools/generate_instance/target/release/generate-instance" "$@"
