# Multi-stage: o estagio de build tem Maven e JDK; a imagem final so tem o JRE.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copia so o pom primeiro: enquanto as dependencias nao mudam, o Docker reaproveita
# esta camada e nao baixa tudo de novo a cada build.
COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline

COPY src ./src
RUN mvn -B -ntp clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S app && adduser -S app -G app
USER app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
