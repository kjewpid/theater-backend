#!/bin/bash

cd "$(dirname "$0")"
chmod +x mvnw

(
    until curl -fsS http://localhost:8080/ > /dev/null 2>&1; do
        sleep 2
    done
    open http://localhost:8080/
) &

./mvnw spring-boot:run