#!/usr/bin/env bash
set -e

cd -- "$(dirname -- "$0")"

if ! command -v mvn >/dev/null 2>&1; then
    echo "Maven is required. Install Maven and try again." >&2
    exit 1
fi

if ! docker compose version >/dev/null 2>&1; then
    echo "Docker Compose is required. Install Docker Desktop or enable Docker Compose." >&2
    exit 1
fi

if ! docker info >/dev/null 2>&1; then
    echo "Docker Engine is unavailable. Start Docker Desktop and try again." >&2
    exit 1
fi

docker compose up -d --wait --wait-timeout 60 resource-db song-db

# Give each Maven launcher and its Java child a separate process group.
set -m
song_pid=
resource_pid=

stop_apps() {
    if [[ -n "$song_pid" ]]; then
        kill -TERM -- "-$song_pid" 2>/dev/null || true
    fi
    if [[ -n "$resource_pid" ]]; then
        kill -TERM -- "-$resource_pid" 2>/dev/null || true
    fi
    wait || true
}

trap stop_apps EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

mvn -f song-service/pom.xml spring-boot:run &
song_pid=$!
mvn -f resource-service/pom.xml spring-boot:run &
resource_pid=$!

while kill -0 "$song_pid" 2>/dev/null && kill -0 "$resource_pid" 2>/dev/null; do
    sleep 1
done

if ! kill -0 "$song_pid" 2>/dev/null; then
    wait "$song_pid"
else
    wait "$resource_pid"
fi
