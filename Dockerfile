# =========================================================
# Krupa Care - Dockerfile
# Multi-stage build: build the WAR with Maven (which resolves
# the servlet API and MySQL driver from Maven Central), then
# run it on a plain Tomcat 9 image.
# =========================================================

# Stage 1: build the WAR
FROM maven:3.9-eclipse-temurin-11 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -B -q clean package -DskipTests

# Stage 2: the final runnable image
FROM tomcat:9.0-jdk11-openjdk
RUN rm -rf /usr/local/tomcat/webapps/ROOT
COPY --from=build /build/target/*.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080
