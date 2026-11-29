# Build image dùng chung cho các Spring Boot services.
# Build bằng: docker compose build
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
ARG SERVICE
COPY . .
RUN mvn -B -f "${SERVICE}/pom.xml" -DskipTests clean package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN apk add --no-cache curl
ARG SERVICE
COPY --from=build /workspace/${SERVICE}/target/*.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
