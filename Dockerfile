# ============================================================
# Stage 1 — Build
# Use full JDK to compile and package the application
# ============================================================
FROM eclipse-temurin:11-jdk-alpine AS builder

WORKDIR /app

# Copy Maven wrapper and pom first (layer caching — only re-downloads deps if pom changes)
COPY pom.xml .
COPY .mvn/ .mvn/
COPY mvnw .

RUN chmod +x mvnw && ./mvnw dependency:go-offline -q

# Copy source and build
COPY src ./src
RUN ./mvnw clean package -DskipTests -q

# ============================================================
# Stage 2 — Run
# Use minimal JRE image — much smaller than JDK
# ============================================================
FROM eclipse-temurin:11-jre-alpine

WORKDIR /app

# Create a non-root user and group for minimal privilege
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Copy only the built jar from the build stage
COPY --from=builder /app/target/*.jar app.jar

# Give ownership to non-root user
RUN chown appuser:appgroup app.jar

# Switch to non-root user
USER appuser

# Expose application port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=5s --start-period=15s --retries=3 \
  CMD wget -qO- http://localhost:8080/actuator/health || exit 1

# Run the jar
ENTRYPOINT ["java", "-jar", "app.jar"]
