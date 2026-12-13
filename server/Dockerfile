FROM bellsoft/liberica-openjdk-debian:25 AS build
WORKDIR /workspace

COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle gradle
RUN ./gradlew --no-daemon dependencies > /dev/null

COPY config config
COPY src/main src/main
RUN ./gradlew --no-daemon bootJar

FROM bellsoft/liberica-openjre-debian:25
RUN useradd --system --no-create-home ttadak

WORKDIR /app
COPY --from=build /workspace/build/libs/*.jar app.jar

USER ttadak
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
