FROM maven:3.10-eclipse-temurin-21 AS build
WORKDIR /app

COPY settings.xml pom.xml ./
RUN mvn -B -s settings.xml dependency:go-offline

COPY src src
RUN mvn -B -s settings.xml package -DskipTests
