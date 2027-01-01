#!/usr/bin/env bash
# Vérifie le JAR transféré, le démarre et contrôle /health. Usage : livraison.sh [port]
set -euo pipefail

PORT="${1:-18080}"
JAR=reservations-1.0.0.jar
TENTATIVES=15
PID=""

arreter() {
    if [[ -n "$PID" ]] && kill -0 "$PID" 2>/dev/null; then
        kill "$PID"
        wait "$PID" 2>/dev/null || true
        echo "Processus $PID arrêté"
    fi
}
trap arreter EXIT   # exécuté aussi en cas d'échec

[[ "$PORT" =~ ^[0-9]+$ ]] || { echo "Port invalide : $PORT" >&2; exit 2; }

cd target
sha256sum --check "$JAR.sha256"

java -jar "$JAR" "$PORT" > livraison.log 2>&1 &
PID=$!

for ((i = 1; i <= TENTATIVES; i++)); do
    sleep 1
    # Si le port est déjà pris, le JAR s'arrête : on ne doit pas valider le service d'un autre
    if ! kill -0 "$PID" 2>/dev/null; then
        echo "Le JAR s'est arrêté au démarrage :" >&2
        cat livraison.log >&2
        exit 1
    fi
    if REPONSE=$(curl -sS --max-time 2 -w '|%{http_code}' "http://127.0.0.1:$PORT/health" 2>/dev/null) \
        && [[ "$REPONSE" == $'ok\n|200' ]]; then
        echo "GET /health : HTTP 200, contenu ok (tentative $i)"
        exit 0
    fi
    echo "Tentative $i/$TENTATIVES : service pas encore prêt"
done

echo "Le service n'a pas répondu correctement" >&2
exit 1
