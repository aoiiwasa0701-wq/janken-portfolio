FROM maven:3-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
COPY src/ src/
RUN mvn -B package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/target/janken-1.0.0.jar /app/janken.jar
ENV JANKEN_SCORE_FILE=/app/data/score.txt
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/janken.jar"]
