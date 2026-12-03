#!/usr/bin/env bash
set -euo pipefail
: "${TECHLAB_DB_PASSWORD:?Defina TECHLAB_DB_PASSWORD}"
: "${TECHLAB_ROOT_PASSWORD:?Defina TECHLAB_ROOT_PASSWORD}"

docker compose down -v
docker compose up -d mysql
docker compose ps
echo "Espere hasta que techlab-mysql aparezca healthy."
./mvnw clean test
