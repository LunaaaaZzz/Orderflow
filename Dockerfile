# ---- Build stage ----
FROM maven:3.8.8-eclipse-temurin-8 AS build
WORKDIR /workspace

# Copy POMs first so dependency resolution is cached independently of source changes
COPY pom.xml .
COPY sky-common/pom.xml sky-common/pom.xml
COPY sky-pojo/pom.xml sky-pojo/pom.xml
COPY sky-server/pom.xml sky-server/pom.xml
RUN mvn -B -ntp -q dependency:go-offline || true

COPY sky-common/src sky-common/src
COPY sky-pojo/src sky-pojo/src
COPY sky-server/src sky-server/src
RUN mvn -B -ntp -q clean package -DskipTests

# ---- Runtime stage ----
FROM eclipse-temurin:8-jre-jammy
WORKDIR /app
COPY --from=build /workspace/sky-server/target/sky-server-1.0-SNAPSHOT.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
