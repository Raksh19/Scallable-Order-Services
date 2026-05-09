# Pre-build the JAR locally first:
#   cd services/order-service && ./gradlew clean bootJar
# Then run: docker compose up --build

FROM eclipse-temurin:17-jre

# Disable the Target OTEL agent that ships in the base image
ENV JAVA_TOOL_OPTIONS=""

WORKDIR /app
COPY build/libs/order-service-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
