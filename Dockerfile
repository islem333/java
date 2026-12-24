# syntax=docker/dockerfile:1
# ===== Image du serveur HeroForge (API REST Spring Boot) =====
# Construction en deux étapes : Maven compile le JAR, puis seule une JRE légère est gardée.

# --- Étape 1 : compilation ---
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

# Les pom.xml d'abord : tant qu'ils ne changent pas, Docker réutilise le cache.
COPY pom.xml .
COPY heroforge-core/pom.xml heroforge-core/
COPY heroforge-backend/pom.xml heroforge-backend/
COPY heroforge-client/pom.xml heroforge-client/

COPY heroforge-core/src heroforge-core/src
COPY heroforge-backend/src heroforge-backend/src

# Compile uniquement le back-end et le core (-am). Le cache ~/.m2 évite de tout retélécharger.
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -q -pl heroforge-backend -am package -DskipTests

# --- Étape 2 : exécution ---
FROM eclipse-temurin:21-jre
WORKDIR /app

# Utilisateur non root
RUN useradd --system --create-home heroforge && mkdir -p /app/data && chown heroforge /app/data
USER heroforge

COPY --from=build /build/heroforge-backend/target/heroforge-backend-1.0.0.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
