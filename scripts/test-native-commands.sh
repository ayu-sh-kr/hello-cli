#!/usr/bin/env bash

# Builds the native CLI and verifies create, rename, and delete against a temporary directory.
set -euo pipefail

project_dir=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
binary="$project_dir/bin/hello-cli"
temporary_dir=$(mktemp -d "${TMPDIR:-/tmp}/hello-cli-native-test.XXXXXX")

cleanup() {
  rm -rf "$temporary_dir"
}
trap cleanup EXIT

cd "$project_dir"
./gradlew nativeCompile

if [[ ! -x "$binary" ]]; then
  echo "Native executable was not produced at $binary" >&2
  exit 1
fi

echo "Testing create..."
"$binary" create draft.txt --path "$temporary_dir"
[[ -f "$temporary_dir/draft.txt" ]]

printf 'native command test content\n' > "$temporary_dir/draft.txt"

echo "Testing rename..."
"$binary" rename draft.txt published.txt --path "$temporary_dir"
[[ ! -e "$temporary_dir/draft.txt" ]]
[[ -f "$temporary_dir/published.txt" ]]
[[ $(<"$temporary_dir/published.txt") == "native command test content" ]]

echo "Testing delete..."
"$binary" delete published.txt --path "$temporary_dir"
[[ ! -e "$temporary_dir/published.txt" ]]

echo "Native create, rename, and delete checks passed."
