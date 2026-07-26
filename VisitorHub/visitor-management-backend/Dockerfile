# Step 1: Build stage
FROM maven:3.8.6-eclipse-temurin-17 AS build
WORKDIR /app

# Cache Maven dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build the application
COPY src ./src
RUN mvn clean install -DskipTests

# Step 2: Runtime stage
FROM openjdk:17-slim-buster
WORKDIR /app

# Copy the WAR file from the build stage
ARG WAR_FILE=target/Visitor-Management-System-0.0.1-SNAPSHOT.war
COPY --from=build /app/${WAR_FILE} /app/app.war

# Expose the application port (Tomcat default is 8080)
EXPOSE 8080

# Add a health check (optional)
HEALTHCHECK --interval=30s --timeout=10s --start-period=10s --retries=3 \
    CMD curl --fail http://localhost:8080/actuator/health || exit 1

# Run the WAR file using Java (embedded Tomcat is used by Spring Boot)
ENTRYPOINT ["java", "-Xms256m", "-Xmx512m", "-jar", "/app/app.war"]