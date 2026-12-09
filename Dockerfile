# ==========================================
# Étape 1 : Compilation du backend
# ==========================================

FROM eclipse-temurin:25-jdk AS build

WORKDIR /app

# Copier Maven Wrapper et la configuration Maven
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

# Corriger les fins de ligne Windows
# et autoriser l'exécution de Maven Wrapper
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw

# Télécharger les dépendances
RUN ./mvnw -B dependency:go-offline

# Copier le code source
COPY src/ src/

# Compiler et générer le fichier JAR
RUN ./mvnw -B clean package -DskipTests


# ==========================================
# Étape 2 : Exécution du backend
# ==========================================

FROM eclipse-temurin:25-jre AS runtime

# Mettre à jour les paquets système pour corriger
# les vulnérabilités détectées par Trivy
RUN apt-get update && \
    apt-get upgrade -y && \
    rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Créer un utilisateur non-root
RUN groupadd --system appgroup && \
    useradd --system --gid appgroup appuser

# Copier le JAR depuis l'étape de compilation
COPY --from=build /app/target/*.jar app.jar

# Exécuter l'application sans privilèges root
USER appuser

# Port de l'API Spring Boot
EXPOSE 8080

# Démarrer l'application
ENTRYPOINT ["java", "-jar", "app.jar"]