
# ==========================================
# STAGE 1: BUILD STAGE
# ==========================================
FROM maven:3.9-eclipse-temurin-21-alpine AS build

# Set /app as the working directory inside the build container.
WORKDIR /app

# Copy only pom.xml first.
# This allows Docker to cache Maven dependencies separately.
# Dependencies are downloaded again only when pom.xml changes.
COPY pom.xml .

# Download all Maven dependencies in advance.
# This improves build performance by using Docker layer caching.
RUN mvn dependency:go-offline

# Copy the application source code into the container.
COPY src ./src

# Clean previous build artifacts and package the application.
# -DskipTests skips test execution because tests can run separately in CI.
# The generated executable JAR is stored inside /app/target/.
RUN mvn clean package -DskipTests


# ==========================================
# STAGE 2: RUNTIME STAGE
# ==========================================

# Use only Eclipse Temurin JRE 21 on Alpine Linux.
# Unlike the build stage, this image does not contain Maven or the full JDK.
# This reduces the final Docker image size.
FROM eclipse-temurin:21-jre-alpine

# Set /app as the working directory inside the runtime container.
WORKDIR /app

# Copy the generated JAR from the build stage.
# Only the application artifact is copied, not Maven or source code.
COPY --from=build /app/target/*.jar app.jar

# Document that the Spring Boot application listens on port 8083.
# EXPOSE does not publish the port automatically.
EXPOSE 8083

# Start the Spring Boot application when the container starts.
# Using JSON/exec form allows Java to receive container signals directly.
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
