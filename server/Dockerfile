# Stage 1: Build the application using Maven
FROM maven:3.9-eclipse-temurin-25-alpine AS build
WORKDIR /app

# Copy the project configuration and source code
COPY pom.xml .
COPY shared shared
COPY server server
# Copy placeholders for other modules so the root POM scan doesn't fail
COPY api/pom.xml api/
COPY client/pom.xml client/

# Build specifically the server module and its dependencies
RUN mvn clean package -pl server -am -DskipTests -ntp

# Stage 2: Runtime image
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

# Copy the compiled JAR from the build stage
COPY --from=build /app/server/target/server-1.0-SNAPSHOT.jar server.jar

# Expose the TCP game port and the Spring Boot HTTP port
EXPOSE 5555 8080

# Run the server
ENTRYPOINT ["java", "-jar", "server.jar"]
