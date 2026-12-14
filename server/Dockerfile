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
ADD --checksum=sha256:90a6f1a7978a1b1b096dca6c57511ca48d3b8cf052f8e704baf358f34ea2f21b --chmod=644 \
    https://truststore.pki.rds.amazonaws.com/global/global-bundle.pem rds-global-bundle.pem
COPY --from=build /workspace/build/libs/*.jar app.jar

USER ttadak
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
