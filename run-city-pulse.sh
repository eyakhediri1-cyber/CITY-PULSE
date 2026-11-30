#!/usr/bin/env bash

set -e

# Répertoire racine du projet
PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# Java 25 réservé à CITY-PULSE
export JAVA_HOME="/usr/lib/jvm/java-25-openjdk-amd64"
export PATH="$JAVA_HOME/bin:$PATH"

# Vérification Java
if [ ! -x "$JAVA_HOME/bin/java" ]; then
    echo "ERREUR : Java 25 introuvable."
    exit 1
fi

echo "========== CITY-PULSE ENVIRONMENT =========="
java -version
echo ""

# Chargement des variables d'environnement
if [ -f "$PROJECT_DIR/.env" ]; then
    set -a
    source "$PROJECT_DIR/.env"
    set +a
else
    echo "ERREUR : fichier .env introuvable."
    exit 1
fi

# Lancement backend
cd "$PROJECT_DIR/backend/city-pulse-api"

echo "========== STARTING CITY-PULSE =========="
mvn spring-boot:run
