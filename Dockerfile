FROM eclipse-temurin:25-jdk-alpine
LABEL authors="Pinky.S"
WORKDIR /app
COPY target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar", "--spring.profiles.active=docker"]

ENTRYPOINT ["top", "-b"]