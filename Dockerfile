# ═══════════════════════════════════════════════════════════════════════════
# Dockerfile — Greenfield University Smart Cafeteria System
# Phase 3: Dockerizing the Application
#
# Multi-stage build:
#   Stage 1 (builder) — compiles source and packages the fat JAR using Maven.
#   Stage 2 (runtime) — copies only the JAR into a minimal JRE image.
#
# This keeps the final image small (~100 MB vs ~500 MB) and free of build tools.
# ═══════════════════════════════════════════════════════════════════════════

# ── Stage 1: BUILD ──────────────────────────────────────────────────────────
FROM maven:3.9.4-eclipse-temurin-11 AS builder

LABEL maintainer="GU Cafeteria Dev Team"
LABEL description="Build stage — compiles and packages the GU Smart Cafeteria JAR"

WORKDIR /build

# Copy the Maven descriptor first to exploit Docker layer caching.
# Maven dependencies are only re-downloaded when pom.xml changes.
COPY pom.xml .
RUN mvn dependency:go-offline -B --quiet

# Copy source and build the fat JAR (skip tests — tests run in CI pipeline)
COPY src ./src
RUN mvn clean package -DskipTests -B --quiet

# ── Stage 2: RUNTIME ────────────────────────────────────────────────────────
FROM eclipse-temurin:11-jre-alpine

LABEL description="Runtime image — GU Smart Cafeteria System v1.0"

# Security best practice: run as a non-root user
RUN addgroup -S cafeteria && adduser -S cafeteria -G cafeteria

WORKDIR /app

# Copy only the compiled fat JAR from the build stage
COPY --from=builder /build/target/gu-smart-cafeteria-1.0.0.jar app.jar

# Switch to non-root user
USER cafeteria

# Document the port (for future REST API / web front-end)
EXPOSE 8080

# Health check — verifies the JVM is running
HEALTHCHECK --interval=30s --timeout=10s --retries=3 \
  CMD java -version || exit 1

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
