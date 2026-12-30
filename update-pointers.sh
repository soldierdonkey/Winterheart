#!/usr/bin/env bash
# Records the submodules' current commits in this repo, as one commit, together with each moved mod's jar
# and anything you already staged (docs, CHANGELOG.md). Run from anywhere inside the instance.
# Usage: ./update-pointers.sh [--push] [--dry-run] [-m "<message>"] [submodule name or path...]
#   no names     every submodule that has moved
#   --push       push submodule commits that aren't on their remote yet (otherwise they stop the run)
#   --dry-run    show what would be committed; changes and pushes nothing
#   -m           commit message; required when several submodules moved, or one moved by several commits
# This repo is never pushed.
# See docs/features/submodules.md.
set -euo pipefail
cd "$(dirname "$0")"

die() { echo "update-pointers: $*" >&2; exit 1; }

push=no dry=no msg= names=()
while [ $# -gt 0 ]; do
    case "$1" in
        --push) push=yes ;;
        --dry-run) dry=yes ;;
        -m) [ $# -ge 2 ] || die "-m needs a message"; msg=$2; shift ;;
        -h|--help) sed -n '2,9p' "$0" | sed 's/^# \{0,1\}//'; exit 0 ;;
        -*) die "unknown option $1" ;;
        *) names+=("${1%/}") ;;
    esac
    shift
done

[ -f .gitmodules ] || die "no submodules (.gitmodules is missing)"
all=()
while read -r _ path; do all+=("$path"); done < <(git config -f .gitmodules --get-regexp '\.path$')
[ ${#all[@]} -gt 0 ] || die "no submodules listed in .gitmodules"

paths=()
if [ ${#names[@]} -eq 0 ]; then
    paths=("${all[@]}")
else
    for n in "${names[@]}"; do
        found=
        for p in "${all[@]}"; do
            if [ "$p" = "$n" ] || [ "${p##*/}" = "$n" ]; then found=$p; paths+=("$p"); fi
        done
        [ -n "$found" ] || die "no submodule named $n"
    done
fi

# Check everything before pushing or staging anything.
moved=() to_push=()
for p in "${paths[@]}"; do
    [ -e "$p/.git" ] || continue   # not checked out
    head=$(git -C "$p" rev-parse HEAD)
    recorded=$(git rev-parse -q --verify "HEAD:$p" || true)
    if [ -n "$(git -C "$p" status --porcelain)" ]; then
        echo "note: $p has uncommitted changes, which are not included" >&2
    fi
    [ "$head" != "$recorded" ] || continue

    # Never move a pointer backwards or sideways, e.g. after a pull without `git submodule update`.
    if [ -n "$recorded" ]; then
        git -C "$p" cat-file -e "$recorded^{commit}" 2>/dev/null || git -C "$p" fetch -q origin
        git -C "$p" merge-base --is-ancestor "$recorded" "$head" 2>/dev/null ||
            die "$p is at ${head:0:7}, which doesn't contain the recorded ${recorded:0:7}. Run 'git submodule update $p', or merge in $p first."
    fi

    # A pointer to a commit nobody else can fetch breaks their checkout.
    git -C "$p" fetch -q origin || die "can't fetch $p"
    if [ -z "$(git -C "$p" branch -r --contains "$head")" ]; then
        [ "$push" = yes ] || die "$p has commits that aren't on its remote. Push them, or use --push."
        branch=$(git config -f .gitmodules "submodule.$p.branch" || echo main)
        git -C "$p" merge-base --is-ancestor "origin/$branch" "$head" ||
            die "$p is behind origin/$branch. Rebase in $p first."
        to_push+=("$p $branch")
    fi
    moved+=("$p")
done

[ ${#moved[@]} -gt 0 ] || { echo "No submodule pointers to update."; exit 0; }

if [ -z "$msg" ]; then
    [ ${#moved[@]} -eq 1 ] || die "several submodules moved (${moved[*]}): give -m, or name one"
    p=${moved[0]}
    recorded=$(git rev-parse -q --verify "HEAD:$p" || true)
    range=${recorded:+$recorded..}HEAD
    [ -n "$recorded" ] && [ "$(git -C "$p" rev-list --count "$range")" = 1 ] ||
        die "$p moved by more than one commit: give -m"
    msg=$(git -C "$p" log -1 --format=%B)
fi

# The moved mods' jars (a version bump removes one file and adds another).
files=("${moved[@]}")
for p in "${moved[@]}"; do
    case "$p" in mod-src/*) ;; *) continue ;; esac
    changed=no
    while IFS= read -r jar; do
        [ -n "$jar" ] || continue
        files+=("$jar"); changed=yes
    done < <({ git diff --name-only HEAD -- "mods/${p##*/}-[0-9]*.jar"
               git ls-files --others --exclude-standard -- "mods/${p##*/}-[0-9]*.jar"; } | sort -u)
    [ "$changed" = yes ] || echo "warning: the ${p##*/} jar in mods/ is unchanged. Did you build it?" >&2
done

for p in "${moved[@]}"; do
    echo "== $p"
    recorded=$(git rev-parse -q --verify "HEAD:$p" || true)
    git -C "$p" log --oneline ${recorded:+$recorded..HEAD}
done
echo "== commit contents"
{ printf '%s\n' "${files[@]}"; git diff --cached --name-only; } | sort -u

if [ "$dry" = yes ]; then echo "(dry run: nothing pushed or committed)"; exit 0; fi

# Stage before pushing, so a failure here leaves the mod repos untouched. A path that is in neither the index nor the
# working tree is an already staged deletion (e.g. the old jar after a version bump); git add would reject it.
add=()
for f in "${files[@]}"; do
    if [ -e "$f" ] || git ls-files --error-unmatch -- "$f" >/dev/null 2>&1; then add+=("$f"); fi
done
git add -A -- "${add[@]}"
for entry in ${to_push[@]+"${to_push[@]}"}; do
    git -C "${entry% *}" push -q origin "HEAD:${entry##* }"
done
git commit -q -m "$msg"
git log -1 --stat --format='Committed %h %s'
