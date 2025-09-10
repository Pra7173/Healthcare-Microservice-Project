#FROM amazoncorretto:17-alpine-jdk
#MAINTAINER pranav
#COPY target/patient-0.0.1-SNAPSHOT.jar patient-0.0.1-SNAPSHOT.jar
#ENTRYPOINT ["java","-jar","/patient-0.0.1-SNAPSHOT.jar"]

# Stage 1: Build the Spring Boot JAR using Maven
FROM maven:3.9.4-amazoncorretto-21 AS build

# Set working directory
WORKDIR /app

# Copy project files into the container
COPY pom.xml .
COPY src ./src

# Build the application JAR (skip tests for speed)
RUN mvn clean package -DskipTests

# Stage 2: Run the Spring Boot application with Amazon Corretto
FROM amazoncorretto:21-alpine3.18

WORKDIR /app

# Copy the JAR built in Stage 1
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]