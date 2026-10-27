# Multi-Stage-Build

# ============================================================
# [Stage 1: Build] 빌드 도구와 소스코드로 실행 가능한 JAR 생성
# ============================================================
FROM eclipse-temurin:21-jdk-jammy AS builder
WORKDIR /app

# 1. Gradle 캐시 최적화: 소스코드보다 자주 안 바뀌는 설정파일 먼저 복사
COPY gradlew .
COPY gradle gradle
COPY build.gradle settings.gradle ./
RUN chmod +x ./gradlew
RUN ./gradlew dependencies --no-daemon

# 2. 소스코드 복사 및 프로덕션 빌드 (테스트는 CI에서 하므로 제외)
COPY src src
RUN ./gradlew bootJar -x test --no-daemon

# ============================================================
# [Stage 2: Runtime] 가벼운 JRE 환경에서 안전하게 단독 실행
# ============================================================
FROM eclipse-temurin:21-jre-jammy AS runner
WORKDIR /app

# 보안 감사 대비: root가 아닌 전용 일반 사용자(appuser) 생성 후 실행
RUN useradd -ms /bin/bash appuser
USER appuser

# Stage 1에서 빌드된 순수 실행 파일(JAR)만 쏙 가져옴 (용량 80% 절감!)
COPY --from=builder --chown=appuser:appuser /app/build/libs/*.jar app.jar

# 컨테이너 외부 공개 포트
EXPOSE 8080

# JVM 메모리 최적화 옵션을 주며 프로덕션 모드로 기동
ENTRYPOINT ["java", "-Dspring.profiles.active=prod", "-Duser.timezone=Asia/Seoul", "-jar", "app.jar"]