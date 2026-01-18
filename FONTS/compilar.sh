#!/bin/bash
# =============================================================================
# Script de compilacio - Subgrup 22.1
# Sistema de Gestio d'Enquestes amb Clustering
# =============================================================================

echo "Compilant el projecte..."

# Opcio 1: Si Maven esta disponible (recomanat)
if command -v mvn &> /dev/null; then
    echo "Usant Maven..."
    mvn clean compile
    if [ $? -eq 0 ]; then
        echo "Compilacio completada amb exit!"
        echo "Per executar: java -jar ../EXE/gui-aplicacio.jar"
    else
        echo "Error durant la compilacio amb Maven"
        exit 1
    fi
else
    # Opcio 2: Compilacio manual amb javac
    echo "Maven no disponible. Usant javac..."
    
    # Crear directori target si no existeix
    mkdir -p target/classes
    
    # Compilar totes les classes
    find main -name "*.java" > sources.txt
    javac -d target/classes @sources.txt
    
    if [ $? -eq 0 ]; then
        echo "Compilacio completada amb exit!"
        rm sources.txt
    else
        echo "Error durant la compilacio"
        rm sources.txt
        exit 1
    fi
fi

echo ""
echo "=== Compilacio finalitzada ==="
