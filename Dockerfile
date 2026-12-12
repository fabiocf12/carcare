# ---- Fase 1: compile ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy first the pom.xl and download dependencies
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Then copies the code and generates the .jar ( tests runned on GitHub Actions)
COPY src ./src
RUN mvn -B package -DskipTests

# ---- Fase 2: run ----
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
