plugins {
    java
    id("org.springframework.boot") version "4.1.3"
    id("io.spring.dependency-management") version "1.1.7"
    id("com.diffplug.spotless") version "8.12.0"
}

group = "com.ttadak"
version = "0.0.1-SNAPSHOT"
description = "ttadak-server"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

// Spring Boot 의존성 관리 밖에 있는 라이브러리의 버전
val archunitVersion = "1.5.1"
val poiVersion = "5.4.1"
val springAiVersion = "2.0.3"
val pdfboxVersion = "3.0.8"
val querydslVersion = "7.8"
val icu4jVersion = "79.1"
val lombok = "org.projectlombok:lombok"

dependencyManagement {
    imports {
        mavenBom("org.springframework.ai:spring-ai-bom:$springAiVersion")
    }
}

dependencies {
    // Web & Security & Validation
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-api:3.2.1")

    // DB & Migration
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.flywaydb:flyway-database-postgresql")
    runtimeOnly("org.postgresql:postgresql")
    // QueryDSL. 원조(com.querydsl)는 5.1.0 뒤로 릴리스가 없어 OpenFeign이 이어받은 판을 쓴다
    implementation("io.github.openfeign.querydsl:querydsl-jpa:$querydslVersion")
    annotationProcessor("io.github.openfeign.querydsl:querydsl-apt:$querydslVersion:jpa")

    // docx 글 뽑기
    implementation("org.apache.poi:poi-ooxml:$poiVersion")
    // POI가 쓰는 zip 읽기. 열기 전에 같은 방식으로 풀린 크기를 센다. 테스트(testcontainers가 1.28.0을 가져옴)와 운영이 같은 버전을 쓰게 적는다
    implementation("org.apache.commons:commons-compress:1.28.0")
    // 화면과 같은 한국어 정렬
    implementation("com.ibm.icu:icu4j:$icu4jVersion")
    // AI
    implementation("org.springframework.ai:spring-ai-client-chat")
    implementation("org.springframework.ai:spring-ai-anthropic")

    // PDF 글 뽑기
    implementation("org.apache.pdfbox:pdfbox:$pdfboxVersion")

    // Lombok
    compileOnly(lombok)
    annotationProcessor(lombok)
    testCompileOnly(lombok)
    testAnnotationProcessor(lombok)

    // Testing
    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.testcontainers:testcontainers-postgresql")
    testImplementation("org.springframework.security:spring-security-test")
    testImplementation("com.tngtech.archunit:archunit-junit5:$archunitVersion")
    testImplementation("org.awaitility:awaitility")
    testRuntimeOnly   ("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
    useJUnitPlatform()
    // 테스트가 읽는 Nginx 설정이 바뀌면 테스트를 다시 돌린다.
    inputs.dir("infra/nginx")
    // 개발 PC의 시간대가 한국이어도, 앱의 시간대 설정이 빠지면 테스트가 실패하게 한다.
    systemProperty("user.timezone", "UTC")
}

// 프로필을 정하지 않은 bootRun은 local로 실행한다. 다른 실행은 프로필의 기본값이 없다.
tasks.named<org.springframework.boot.gradle.tasks.run.BootRun>("bootRun") {
    if (System.getenv("SPRING_PROFILES_ACTIVE").isNullOrBlank()) {
        systemProperty("spring.profiles.active", "local")
    }
}

// 실행하는 jar는 bootJar 하나다.
tasks.named<Jar>("jar") {
    enabled = false
}

// 코드 형식. 기준은 .editorconfig와 config/spotless/eclipse-formatter.xml이다.
spotless {
    java {
        target("src/**/*.java")
        eclipse().configFile("config/spotless/eclipse-formatter.xml")
        // 아래 커스텀 단계의 코드를 바꾸면 숫자를 올린다. 그래야 Spotless가 모든 파일을 다시 검사한다.
        bumpThisNumberIfACustomStepChanges(3)
        custom("recordAnnotationNewLine", RecordAnnotationNewLine())
        removeUnusedImports()
        importOrder("\\#", "")
        trimTrailingWhitespace()
        endWithNewline()
    }
}

// record 컴포넌트의 어노테이션은 한 줄에 하나씩 두고, 필드는 그 아랫줄에 둔다. 어노테이션이 있는 record는 컴포넌트 사이를
// 한 줄 띄운다. Eclipse의 통합 옵션(insert_new_line_after_annotation)은 메서드 매개변수까지 나누고, record 전용 옵션은
// 효과가 없어서 Eclipse 다음 단계에서 record 헤더만 고친다.
class RecordAnnotationNewLine : com.diffplug.spotless.FormatterFunc, java.io.Serializable {

    override fun apply(source: String): String {
        val recordHeader =
            Regex("""^( *)(?:(?:public|protected|private|static) )*record \w+(?:<.*>)?\($""")
        val result = mutableListOf<String>()
        val components = mutableListOf<String>()
        var headerEnd: String? = null

        for (line in source.split("\n")) {
            val end = headerEnd
            if (end == null) {
                recordHeader.find(line)?.let { headerEnd = it.groupValues[1] + ")" }
                result.add(line)
            } else if (line.startsWith(end)) {
                result.addAll(format(components))
                result.add(line)
                components.clear()
                headerEnd = null
            } else {
                components.add(line)
            }
        }

        // 닫는 괄호를 찾지 못하면 그대로 둔다.
        return (result + components).joinToString("\n")
    }

    private fun format(lines: List<String>): List<String> {
        val text = """"(?:\\.|[^"\\])*""""
        val annotation = """@[\w.]+(?:\((?:[^()"]|$text|\((?:[^()"]|$text)*\))*\))?"""
        // 들여쓰기, 어노테이션들, 필드. Eclipse가 필드를 이미 다음 줄로 넘겼으면 필드는 없다.
        val annotatedLine = Regex("""^( +)($annotation(?: $annotation)*)(?: ([^@ ].*))?$""")

        val split = lines.flatMap { line ->
            val match = annotatedLine.find(line) ?: return@flatMap listOf(line)
            val (indent, annotations, component) = match.destructured
            val parts = Regex(annotation).findAll(annotations).map { it.value }.toList()

            (parts + listOfNotNull(component.ifEmpty { null })).map { indent + it }
        }

        if (split.none { it.trimStart().startsWith("@") }) {
            return split
        }

        var depth = 0
        return split.flatMapIndexed { index, line ->
            // 문자열 안의 괄호와 쉼표는 세지 않는다. 괄호나 꺾쇠가 모두 닫힌 곳의 쉼표가 컴포넌트의 끝이다.
            val code = line.replace(Regex(text), "")
            depth += code.count { it in "({<" } - code.count { it in ")}>" }
            val endsComponent = depth == 0 && code.trimEnd().endsWith(",")
            val needsBlankLine = endsComponent && split.getOrNull(index + 1)?.isNotBlank() == true

            if (needsBlankLine) listOf(line, "") else listOf(line)
        }
    }
}
