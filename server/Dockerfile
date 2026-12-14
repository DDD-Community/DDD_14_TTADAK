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
# 운영 DB의 서버 인증서를 확인하는 AWS RDS 인증서 묶음 (application-prod.yml의 sslrootcert)
# 주소 출처: https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/UsingWithRDS.SSL.html
# checksum: 2026-12-14에 받은 파일의 SHA-256. AWS가 갱신해 빌드가 실패하면 다시 계산한다
# chmod: URL로 받으면 600이라 ttadak 사용자가 읽게 644로 연다
ADD --checksum=sha256:90a6f1a7978a1b1b096dca6c57511ca48d3b8cf052f8e704baf358f34ea2f21b --chmod=644 \
    https://truststore.pki.rds.amazonaws.com/global/global-bundle.pem rds-global-bundle.pem
COPY --from=build /workspace/build/libs/*.jar app.jar

USER ttadak
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
