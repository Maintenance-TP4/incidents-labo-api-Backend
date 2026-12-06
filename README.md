# Incidents Labo API — Backend

![CI Backend](https://github.com/Maintenance-TP4/incidents-labo-api-Backend/actions/workflows/ci.yml/badge.svg?branch=main)

[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=Maintenance-TP4_incidents-labo-api-Backend&metric=alert_status)](https://sonarcloud.io/dashboard?id=Maintenance-TP4_incidents-labo-api-Backend)

[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=Maintenance-TP4_incidents-labo-api-Backend&metric=coverage)](https://sonarcloud.io/dashboard?id=Maintenance-TP4_incidents-labo-api-Backend)

## Description

API REST permettant de signaler et de gérer les incidents
liés aux postes informatiques des laboratoires.

Projet réalisé dans le cadre du cours 420-515 —
Maintenance de logiciel au Cégep Marie-Victorin.

## Technologies

- Java 25
- Spring Boot
- Maven
- JUnit
- JaCoCo
- Swagger / OpenAPI
- GitHub Actions
- SonarCloud
- Docker
- Trivy
- GitHub Container Registry (GHCR)

## Architecture

Le backend utilise une architecture en couches :

- Controller : gestion des requêtes HTTP.
- Service : logique métier.
- Repository : accès aux données.
- Model : représentation des entités.
- Exception : gestion des erreurs.

## Prérequis

- Java 25
- Git
- Docker Desktop (pour l'exécution avec Docker)

## Installation

Cloner le dépôt :

```bash
git clone https://github.com/Maintenance-TP4/incidents-labo-api-Backend.git
cd incidents-labo-api-Backend
```

## Exécution locale

Sous Windows :

```powershell
.\mvnw.cmd spring-boot:run
```

Sous Linux ou macOS :

```bash
./mvnw spring-boot:run
```

L'API est accessible sur :

http://localhost:8080

Documentation Swagger :

http://localhost:8080/swagger-ui.html

## Tests et couverture

Sous Windows :

```powershell
.\mvnw.cmd clean verify
```

Sous Linux ou macOS :

```bash
./mvnw clean verify
```

Le rapport JaCoCo est disponible dans :

`target/site/jacoco/index.html`

## Docker

Construire l'image :

```bash
docker build -t incidents-labo-api-backend:local .
```

Démarrer le conteneur :

```bash
docker run --rm -p 8080:8080 incidents-labo-api-backend:local
```

## GitHub Container Registry

Image prévue pour les livraisons officielles :

`ghcr.io/maintenance-tp4/incidents-labo-api-backend`

La publication et le téléchargement seront validés
lors de la première release.

## Pipeline CI/CD

Le pipeline GitHub Actions automatise :

1. La compilation Maven.
2. L'exécution des tests.
3. La génération du rapport JaCoCo.
4. L'analyse SonarCloud.
5. La construction de l'image Docker.
6. L'analyse de sécurité Trivy.
7. La publication de l'image sur GHCR.
8. La création des GitHub Releases.

La publication dépend de la réussite des contrôles précédents.

## Stratégie Gitflow

- `main` : versions stables.
- `develop` : intégration.
- `feature/*` : nouvelles fonctionnalités.
- `release/*` : préparation des livraisons.
- `hotfix/*` : corrections urgentes.

Chaque modification passe par une Pull Request
approuvée par un autre membre de l'équipe.

## Versionnage

Le projet utilise le versionnage sémantique (SemVer).

- MAJOR : changement incompatible.
- MINOR : nouvelle fonctionnalité compatible.
- PATCH : correction de bogue.

Consulter le fichier [CHANGELOG.md](CHANGELOG.md).

## Maintenance du logiciel

### Bogues corrigés

À compléter pendant la phase de maintenance.

### Code smells corrigés

À compléter pendant la phase de réusinage.

### Nouvelles fonctionnalités

À compléter pendant la phase de développement.

## Déploiement Kubernetes

Le déploiement avec Kubernetes, Helm et Azure AKS
sera documenté après sa configuration.

## Frontend

[Dépôt GitHub du frontend](https://github.com/Maintenance-TP4/incidents-labo-api-Frontend)
