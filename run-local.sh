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

# Local apps use the same host ports as the Compose apps, so stop those first.
# Database containers stay up for the local applications.
docker compose stop eureka-server resource-service song-service
docker compose up -d --wait --wait-timeout 60 resource-db song-db

# Give each Maven launcher and its Java child a separate process group.
set -m
song_pid=
resource_pid=
eureka_pid=

stop_apps() {
    if [[ -n "$song_pid" ]]; then
        kill -TERM -- "-$song_pid" 2>/dev/null || true
    fi
    if [[ -n "$resource_pid" ]]; then
        kill -TERM -- "-$resource_pid" 2>/dev/null || true
    fi
    if [[ -n "$eureka_pid" ]]; then
        kill -TERM -- "-$eureka_pid" 2>/dev/null || true
    fi
    wait || true
}

trap stop_apps EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

mvn -f eureka-server/pom.xml spring-boot:run &
eureka_pid=$!
mvn -f song-service/pom.xml spring-boot:run &
song_pid=$!
mvn -f resource-service/pom.xml spring-boot:run &
resource_pid=$!

while kill -0 "$eureka_pid" 2>/dev/null && kill -0 "$song_pid" 2>/dev/null && kill -0 "$resource_pid" 2>/dev/null; do
    sleep 1
done

if ! kill -0 "$eureka_pid" 2>/dev/null; then
    wait "$eureka_pid"
elif ! kill -0 "$song_pid" 2>/dev/null; then
    wait "$song_pid"
else
    wait "$resource_pid"
fi
