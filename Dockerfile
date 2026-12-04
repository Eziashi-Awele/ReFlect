# ------------------------------------------------------------------------------
# Stage 1: Build the Spring Boot JAR using Maven + Java 25
# ------------------------------------------------------------------------------
FROM maven:3.9-eclipse-temurin-25 AS builder
WORKDIR /app

# Copy pom.xml first so Docker caches Maven dependencies between builds
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy application source and package the runnable fat JAR
COPY src src
RUN mvn package -DskipTests -B

# ------------------------------------------------------------------------------
# Stage 2: Minimal runtime image (JRE 25 only, non-root user, tuned for t3.micro)
# ------------------------------------------------------------------------------
FROM eclipse-temurin:25-jre
WORKDIR /app

RUN useradd -r -u 1001 appuser
COPY --from=builder /app/target/*.jar app.jar
USER appuser

EXPOSE 8080
ENV JAVA_OPTS="-Xms128m -Xmx512m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
