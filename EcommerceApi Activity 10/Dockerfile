# Multi-stage Dockerfile for building and running the Spring Boot app

# Build stage: use Maven to compile and package the application
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /workspace

# Copy everything and build
COPY . /workspace
# Ensure the Maven wrapper is executable (presence may vary on Windows)
RUN if [ -f ./mvnw ]; then chmod +x ./mvnw; fi
RUN ./mvnw -B -DskipTests package

# Runtime stage: minimal JRE image
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Copy the packaged jar from the build stage
COPY --from=build /workspace/target/*.jar /app/app.jar

# Expose default Spring Boot port (Render provides $PORT at runtime)
EXPOSE 8080

# Run the jar and allow overriding port via $PORT (Render sets PORT environment variable)
ENTRYPOINT ["sh", "-c", "java -jar /app/app.jar --server.port=${PORT:-8080}"]
