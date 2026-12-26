FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml ./
COPY src ./src
RUN mvn --batch-mode --no-transfer-progress -DskipTests package

FROM eclipse-temurin:21-jre
COPY --from=build /app/target/compralo-*.jar /app.jar
USER nobody
EXPOSE 8080
CMD ["java", "-jar", "/app.jar"]
