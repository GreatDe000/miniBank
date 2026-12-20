FROM eclipse-temurin:21-jdk AS build

WORKDIR /src

COPY gradlew build.gradle settings.gradle ./
COPY gradle/ gradle/
COPY src/ src/

RUN chmod +x gradlew && ./gradlew --no-daemon installDist

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /src/build/install/miniBank/ ./

RUN chmod 644 /app/lib/*.jar

USER 10001:10001

ENTRYPOINT ["/app/bin/miniBank"]
