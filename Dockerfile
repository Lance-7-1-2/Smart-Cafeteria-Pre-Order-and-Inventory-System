# ═══════════════════════════════════════════════════════════════════════════
# Dockerfile — GU Smart Cafeteria System (Console + Web)
# ═══════════════════════════════════════════════════════════════════════════

# ── Stage 1: BUILD ──────────────────────────────────────────────────────────
FROM maven:3.9.4-eclipse-temurin-17 AS builder

WORKDIR /build

COPY pom.xml .
RUN mvn dependency:go-offline -B -q

COPY src ./src
RUN mvn clean package -DskipTests -B -q

# ── Stage 2: RUNTIME ────────────────────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine

LABEL description="GU Smart Cafeteria System v1.0"

RUN addgroup -S cafeteria && adduser -S cafeteria -G cafeteria

WORKDIR /app

COPY --from=builder /build/target/gu-smart-cafeteria-1.0.0.jar app.jar

USER cafeteria

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
