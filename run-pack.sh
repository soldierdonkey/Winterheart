#!/usr/bin/env bash
# Launch the Winterheart instance from the shell (offline, client or dedicated server, headless smoke tests,
# server RCON). Builds and runs the Rust tool in tools/run_pack. ./run-pack.sh --help lists the options.
# See docs/features/run-pack.md.
set -euo pipefail
# Git Bash: pwd -W gives C:/... instead of /c/..., which Windows programs can't open. Other shells don't have it.
DIR="$(cd "$(dirname "$0")" && { pwd -W 2>/dev/null || pwd; })"
cargo build --quiet --release --manifest-path "$DIR/tools/run_pack/Cargo.toml"
# Git Bash would also rewrite arguments that start with / (such as --send "/give ...") as file paths.
export MSYS2_ARG_CONV_EXCL='*'
RUN_PACK_GAME_DIR="$DIR" exec "$DIR/tools/run_pack/target/release/run-pack" "$@"
