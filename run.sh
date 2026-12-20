#!/usr/bin/env bash
set -euo pipefail

project_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
javafx_lib="$project_dir/lib/javafx-sdk/lib"

if ! command -v javac >/dev/null || ! command -v java >/dev/null; then
    echo "Install a JDK 21 or newer and make java and javac available on PATH." >&2
    exit 1
fi
if [[ ! -f "$javafx_lib/javafx.controls.jar" ]]; then
    echo "Linux JavaFX SDK not found at $javafx_lib" >&2
    exit 1
fi

build_dir="$(mktemp -d "${TMPDIR:-/tmp}/student-grading.XXXXXX")"
trap 'rm -rf -- "$build_dir"' EXIT

javac --release 21 --module-path "$javafx_lib" --add-modules javafx.controls,javafx.fxml \
    -d "$build_dir" "$project_dir/Main.java" "$project_dir"/entities/*.java \
    "$project_dir"/enums/*.java "$project_dir"/exceptions/*.java \
    "$project_dir"/system/*.java "$project_dir"/ui/*.java "$project_dir"/useCases/*.java

java --module-path "$javafx_lib" --add-modules javafx.controls,javafx.fxml \
    "-Dgrading.data.path=$project_dir/grading-system.csv" -cp "$build_dir" Main
