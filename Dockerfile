# 1. Base image (Java 17 runtime environment)
FROM eclipse-temurin:17-jdk-alpine

# 2. Container lo app directory ni set cheyadam
WORKDIR /app

# 3. Target folder lo unna JAR file ni container loki copy cheyadam
COPY target/campuslost-0.0.1-SNAPSHOT.jar app.jar

# 4. App run aye port (8085) expose cheyadam
EXPOSE 8085

# 5. Application ni run chese command
ENTRYPOINT ["java", "-jar", "app.jar"]