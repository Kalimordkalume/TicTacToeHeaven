# Build Stage
FROM maven:3.9-eclipse-temurin-25-alpine AS build
WORKDIR /app

# Copy root pom and modules
COPY pom.xml .
COPY shared shared
COPY api api
# Copy placeholders for other modules so the root POM scan doesn't fail
COPY server/pom.xml server/
COPY client/pom.xml client/

# Build only the api module
RUN mvn clean package -pl api -am -DskipTests -ntp

# Runtime Stage
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

# Copy the built jar from the build stage
COPY --from=build /app/api/target/api-1.0-SNAPSHOT.jar api.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "api.jar"]
