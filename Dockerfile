FROM maven:3.9.10-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY backendDevTest/pom.xml backendDevTest/pom.xml
COPY existingApis.yaml similarProducts.yaml ./
COPY backendDevTest/src backendDevTest/src

RUN mvn -q -f backendDevTest/pom.xml -DskipTests dependency:go-offline
RUN mvn -q -f backendDevTest/pom.xml package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/backendDevTest/target/backendDevTest-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 5000
ENTRYPOINT ["java", "-jar", "app.jar"]