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

Le pipeline est configuré pour construire et analyser
les images AMD64 et ARM64 séparément, puis publier
un manifeste multi-architecture sur GHCR.

- Push sur main : tags `latest` et `sha-<commit>`.
- Push d'un tag Git vX.Y.Z : image Docker taguée X.Y.Z.

Par exemple, le tag Git v1.1.0 correspond à l'image :

```bash
docker pull ghcr.io/maintenance-tp4/incidents-labo-api-backend:1.1.0
```

Une authentification est nécessaire si l'image est privée.

La publication effective de la version 1.1.0 reste à valider.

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

Les images AMD64 et ARM64 sont construites et analysées
dans des jobs distincts.

Les dépendances externes du pipeline sont sécurisées
par des SHA de commit complets.

La validation locale de la version 1.1.0 a donné les résultats suivants :

- Java 25 LTS.
- 70 tests automatisés réussis.
- Compilation Maven réussie.
- Rapport JaCoCo généré.
- Validation actionlint réussie.
- Validation Helm lint réussie.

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

- Correction de la validation des incidents.
- Correction des dépendances vulnérables détectées par Trivy.
- Sécurisation des références GitHub Actions par SHA complet.

### Code smells corrigés

- Réusinage des énumérations utilisées pour les statuts et priorités.
- Amélioration de la couverture des tests automatisés.

### Nouvelles fonctionnalités

- Recherche et filtrage avancé des incidents.
- Export CSV.
- Historique des changements de statut.
- Commentaires horodatés de suivi des incidents.
- Statistiques des incidents par local.

## Déploiement Kubernetes

Le backend est conçu pour être déployé sur Azure Kubernetes
Service (AKS) avec Helm.

### Architecture

- Deployment : un réplica backend.
- Service : ClusterIP sur le port 8080.
- ConfigMap : configuration de l'application.
- Secret GHCR : authentification au registre privé.
- Ingress : routage des requêtes API.
- Images compatibles AMD64 et ARM64.
- Sondes startup, readiness et liveness.

L'Ingress principal est configuré dans le chart Helm du frontend.
Il transmet les requêtes `/api` au Service `labfix-backend`.

### Stockage des données

Les repositories Java utilisent des collections LinkedHashMap
pour conserver les données en mémoire.

Un seul réplica backend est utilisé afin d'éviter des données
indépendantes et incohérentes entre plusieurs pods.

Les données sont perdues lors du redémarrage de l'application.
Aucune base de données externe ni aucun volume persistant
n'est configuré actuellement.

### Structure des fichiers

- `k8s/` : manifestes Kubernetes.
- `helm/labfix-backend/Chart.yaml` : métadonnées du chart.
- `helm/labfix-backend/values.yaml` : paramètres du déploiement.
- `helm/labfix-backend/templates/` : modèles Kubernetes.

### Prérequis

- Cluster Azure AKS opérationnel.
- kubectl configuré.
- Helm installé.
- Namespace 6176721 disponible.
- Secret ghcr-secret présent dans le namespace.
- Image backend 1.1.0 publiée sur GHCR.

Le fichier `k8s/secret.example.yaml` ne contient aucun
identifiant réel et ne doit pas être appliqué directement.

Le fichier `k8s/ingress.example.yaml` est fourni à titre
d'exemple. Le routage principal est assuré par le frontend.

### Validation du chart Helm

```bash
helm lint helm/labfix-backend
helm template labfix-backend helm/labfix-backend --namespace 6176721
```

### Installation ou mise à jour

Après la publication de l'image Docker :

```bash
kubectl get secret ghcr-secret -n 6176721
helm upgrade --install labfix-backend helm/labfix-backend --namespace 6176721 --set image.tag=1.1.0 --wait --timeout 5m
```

### Vérification du déploiement

```bash
kubectl get pods,services -n 6176721
kubectl rollout status deployment/labfix-backend -n 6176721
kubectl logs deployment/labfix-backend -n 6176721
helm list -n 6176721
```

### Retour à une version précédente

```bash
helm history labfix-backend -n 6176721
helm rollback labfix-backend NUMERO_REVISION -n 6176721
```

Remplacer NUMERO_REVISION par la révision souhaitée.

Un rollback ne permet pas de restaurer les données
précédemment conservées en mémoire.

### État de validation

Les manifestes Kubernetes et le chart Helm ont été générés
et validés localement.

La validation réelle sur Azure AKS, le déploiement continu
et les tests d'intégration restent à effectuer.

## Frontend

[Dépôt GitHub du frontend](https://github.com/Maintenance-TP4/incidents-labo-api-Frontend)
