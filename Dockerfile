# Etapa 1: Construcción (Multi-Stage Build)
FROM maven:3.9.6-eclipse-temurin-21 AS builder

WORKDIR /build

# Copiamos primero el pom padre
COPY pom.xml .

# Copiamos los pom de los submódulos
COPY shared/pom.xml shared/
COPY server/pom.xml server/
COPY client/pom.xml client/

# Descargamos las dependencias de Maven (esta capa se cachea para acelerar futuras builds)
RUN mvn dependency:go-offline -B -pl server -am

# Copiamos el código fuente de todos los módulos
COPY shared/src shared/src
COPY server/src server/src
COPY client/src client/src

# Construimos específicamente el módulo server (y las dependencias internas del shared)
# El plugin maven-shade-plugin preparará el Fat JAR en /build/server/target/server-1.0-SNAPSHOT.jar
RUN mvn clean package -pl server -am -DskipTests

# Etapa 2: Imagen final ligera para ejecución
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copiamos únicamente el binario compilado desde la etapa 1
COPY --from=builder /build/server/target/server-*.jar /app/server.jar

# Exponemos el puerto definido en config.yaml (por defecto 5555)
EXPOSE 5555

# Ejecutamos el servidor
ENTRYPOINT ["java", "-jar", "/app/server.jar"]
