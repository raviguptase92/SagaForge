# Build stage
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app

# Copy root POM and module POMs
COPY pom.xml .
COPY sagaforge-core/pom.xml sagaforge-core/
COPY sagaforge-storage/pom.xml sagaforge-storage/
COPY sagaforge-idempotency/pom.xml sagaforge-idempotency/
COPY sagaforge-reliability/pom.xml sagaforge-reliability/
COPY sagaforge-observability/pom.xml sagaforge-observability/
COPY sagaforge-orchestrator/pom.xml sagaforge-orchestrator/
COPY sagaforge-demo-app/pom.xml sagaforge-demo-app/

# Download dependencies (offline mode later)
RUN mvn dependency:go-offline -B || true

COPY sagaforge-core/src sagaforge-core/src
COPY sagaforge-storage/src sagaforge-storage/src
COPY sagaforge-idempotency/src sagaforge-idempotency/src
COPY sagaforge-reliability/src sagaforge-reliability/src
COPY sagaforge-observability/src sagaforge-observability/src
COPY sagaforge-orchestrator/src sagaforge-orchestrator/src
COPY sagaforge-demo-app/src sagaforge-demo-app/src

RUN mvn package -DskipTests -B -pl sagaforge-demo-app -am

# Runtime stage
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/sagaforge-demo-app/target/sagaforge-demo-app-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
