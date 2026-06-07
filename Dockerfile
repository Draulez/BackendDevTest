FROM maven:3.9.10-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY backendDevTest/pom.xml .
RUN mvn -q -DskipTests dependency:go-offline
COPY backendDevTest/src ./src
RUN mvn -q package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/target/backendDevTest-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 5000
ENTRYPOINT ["java", "-jar", "app.jar"]