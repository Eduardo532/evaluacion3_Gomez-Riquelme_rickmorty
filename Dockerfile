# Etapa 1: compilación del JAR con Maven y JDK 21
FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src
RUN mvn -B package -DskipTests

# Etapa 2: imagen final ligera solo con JRE 21 y usuario no root
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S appgroup && adduser -S appuser -G appgroup

COPY --from=build --chown=appuser:appgroup /app/target/*.jar app.jar

USER appuser

ENV APP_ENV=production
EXPOSE 3001

ENTRYPOINT ["java", "-jar", "app.jar"]
