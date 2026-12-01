# ---------- Step 1: build the .jar with Maven ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B package -DskipTests

# ---------- Step 2: run it on a small Java runtime image ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/secure-bank.jar app.jar

# SECURITY: don't run as root inside the container.
RUN useradd --system bank && mkdir data && chown bank data
USER bank

# Let Java use at most 75% of the container's memory (free hosting has 512 MB).
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
