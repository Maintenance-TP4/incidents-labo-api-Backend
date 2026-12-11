# Changelog

Toutes les modifications importantes du backend sont documentées dans ce fichier.

Le projet respecte le versionnage sémantique (SemVer).

## [1.2.0]

### Added

- Calcul du temps moyen de résolution des incidents par local.
- Identification du poste le plus signalé.
- Gestion des statistiques indisponibles et des égalités.
- Ajout de six tests unitaires JUnit.

### Changed

- Extension additive du contrat REST des statistiques.
- Réutilisation de l'historique horodaté des changements de statut.
- Passage de 70 à 76 tests automatisés réussis localement.
- Actualisation du chart Helm et des références GHCR.
- Mise à jour de la documentation.

### Fixed

- Conversion des dates en instants pour le calcul des durées,
  conformément à la règle de fiabilité SonarCloud.

Version mineure SemVer : ajout compatible au contrat REST.

## [1.1.0]

### Added

- Pipeline CI GitHub Actions.
- Tests automatisés et rapport de couverture JaCoCo.
- Analyse de qualité SonarCloud.
- Dockerisation du backend.
- Analyse de sécurité Trivy.
- Configuration de la publication automatique sur GHCR.
- Configuration de la création automatique des GitHub Releases.
- Recherche et filtrage avancé des incidents.
- Export CSV des incidents.
- Historique des changements de statut.
- Commentaires horodatés sur les incidents.
- Statistiques des incidents par local.
- Ajout des manifestes Kubernetes.
- Ajout du chart Helm backend.
- Ajout du déploiement continu sur Azure AKS.
- Authentification Azure avec OIDC et une identité managée.
- Vérification automatique du rollout Kubernetes.
- Configuration des sondes startup, readiness et liveness.
- Configuration du Service ClusterIP et du ConfigMap.

### Changed

- Mise à jour des dépendances Spring Boot.
- Sécurisation des actions GitHub avec des SHA complets.
- Adaptation du pipeline Docker aux architectures AMD64 et ARM64.
- Configuration de la publication des images multi-architecture sur GHCR.
- Configuration d'un seul réplica backend en raison du stockage en mémoire.
- Validation du déploiement sur Azure AKS.
- Validation du pipeline de déploiement continu.
- Mise à jour de la documentation finale.

### Fixed

- Correction des dépendances vulnérables détectées par Trivy.
