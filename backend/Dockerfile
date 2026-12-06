FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S ems && adduser -S ems -G ems
COPY --from=build /workspace/target/ems-0.0.1-SNAPSHOT.jar app.jar
USER ems
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
