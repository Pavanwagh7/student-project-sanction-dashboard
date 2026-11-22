# =====================================================================
# STAGE 1: Build & Package the Application with Maven & OpenJDK 17
# =====================================================================
FROM eclipse-temurin:17-jdk-jammy AS builder

WORKDIR /app

# 1. Copy maven wrapper and pom.xml first to cache dependencies layer
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

# Make mvnw executable and download dependencies (cache layer)
RUN chmod +x ./mvnw && ./mvnw dependency:go-offline -B

# 2. Copy source code and build production jar (skip tests for build speed)
COPY src ./src
RUN ./mvnw clean package -DskipTests

# =====================================================================
# STAGE 2: Minimal Production JRE Runtime Container
# =====================================================================
FROM eclipse-temurin:17-jre-jammy AS runner

WORKDIR /app

# Create a non-root dedicated application user for enterprise security
RUN addgroup --system springgroup && adduser --system --ingroup springgroup springuser

# Create upload directory with proper permissions for PDF synopses
RUN mkdir -p uploads/proposals && chown -R springuser:springgroup /app

# Copy the built jar from Stage 1
COPY --from=builder /app/target/*.jar app.jar
RUN chown springuser:springgroup app.jar

# Switch to non-root user
USER springuser

# Expose Spring Boot standard port
EXPOSE 8080

# Production JVM flags for container memory optimization
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:+UseG1GC -Djava.security.egd=file:/dev/./urandom"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]