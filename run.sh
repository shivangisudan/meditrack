#!/usr/bin/env bash
# Run the MediTrack console application. Extra args are passed through, e.g. ./run.sh --loadData
set -euo pipefail
cd "$(dirname "$0")"
java -cp out com.airtribe.meditrack.Main "$@"
