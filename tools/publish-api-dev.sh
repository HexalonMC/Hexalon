#!/usr/bin/env bash
set -euo pipefail

usage()
{
    echo "Usage: tools/publish-api-dev.sh <version> [website-repo]"
    echo "Example: tools/publish-api-dev.sh 1.5.5-dev.20261220.1"
}

if [[ "${1:-}" == "--help" || "${1:-}" == "-h" ]]; then
    usage
    exit 0
fi

if [[ "$#" -lt 1 || "$#" -gt 2 ]]; then
    usage >&2
    exit 2
fi

VERSION="$1"
if [[ ! "$VERSION" =~ ^[0-9]+\.[0-9]+\.[0-9]+-dev(\.[0-9]+)+$ ]]; then
    echo "Version must look like 1.5.5-dev.20261220.1." >&2
    exit 2
fi

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd -- "$SCRIPT_DIR/.." && pwd)"
DEFAULT_WEBSITE_REPO="$(cd -- "$PROJECT_ROOT/.." && pwd)/gamingto12.github.io"
WEBSITE_REPO="${2:-$DEFAULT_WEBSITE_REPO}"

if ! WEBSITE_ROOT="$(git -C "$WEBSITE_REPO" rev-parse --show-toplevel 2>/dev/null)"; then
    echo "Website repository is not a Git worktree: $WEBSITE_REPO" >&2
    exit 1
fi

REMOTE_URL="$(git -C "$WEBSITE_ROOT" remote get-url origin)"
case "$REMOTE_URL" in
    git@github.com:gamingto12/gamingto12.github.io.git|https://github.com/gamingto12/gamingto12.github.io.git)
        ;;
    *)
        echo "Expected gamingto12/gamingto12.github.io as origin, found: $REMOTE_URL" >&2
        exit 1
        ;;
esac

if [[ -n "$(git -C "$WEBSITE_ROOT" status --porcelain --untracked-files=normal)" ]]; then
    echo "Website repository has uncommitted changes; commit or stash them before publishing." >&2
    exit 1
fi

MAVEN_REPO="$WEBSITE_ROOT/maven"
for artifact in hexalon-api hexalon-minecraft-api; do
    version_dir="$MAVEN_REPO/me/gamingto12/$artifact/$VERSION"
    if [[ -e "$version_dir" ]]; then
        echo "Maven version already exists; choose a new dev version: $version_dir" >&2
        exit 1
    fi
done

echo "Publishing Hexalon API artifacts as $VERSION into $MAVEN_REPO"
cd "$PROJECT_ROOT"
./gradlew --no-daemon test publishAllPublicationsToWebsiteRepository \
    "-Pversion=$VERSION" \
    "-PmavenRepoDir=$MAVEN_REPO"

echo
echo "Published locally. Review these changes before committing and pushing:"
git -C "$WEBSITE_ROOT" status --short
