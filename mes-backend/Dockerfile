# ============================================================
# FlowCraft MES Backend - Enterprise Multi-Stage Dockerfile
# Java 21 (Eclipse Temurin) / Non-Root Security Compliance
# ============================================================

# ============================================================
# [Stage 1: Build] 빌드 도구와 소스코드로 실행 가능한 단일 JAR 생성
# ============================================================
FROM eclipse-temurin:21-jdk-jammy AS builder
WORKDIR /app

# 1. Gradle 캐시 최적화: 의존성 설정 파일 먼저 복사하여 레이어 캐싱 유도
COPY gradlew .
COPY gradle gradle
COPY build.gradle settings.gradle ./
RUN chmod +x ./gradlew
RUN ./gradlew dependencies --no-daemon

# 2. 소스코드 복사 및 프로덕션 빌드 (테스트는 CI 파이프라인에서 전담)
COPY src src
RUN ./gradlew bootJar -x test --no-daemon

# ============================================================
# [Stage 2: Runtime] 초경량 JRE 환경에서 안전하게 단독 실행
# ============================================================
FROM eclipse-temurin:21-jre-jammy AS runner
WORKDIR /app

# 보안 감사 준수: root 권한 침해 방지를 위한 비-root 일반 사용자(appuser) 생성
RUN useradd -ms /bin/bash appuser
USER appuser

# Stage 1에서 빌드된 순수 실행 파일(JAR)만 쏙 가져옴 (이미지 용량 80% 절감)
COPY --from=builder --chown=appuser:appuser /app/build/libs/*.jar app.jar

# 컨테이너 외부 공개 포트
EXPOSE 8080

# JVM 메모리 최적화 및 프로덕션 프로파일로 서버 기동
ENTRYPOINT ["java", "-Dspring.profiles.active=prod", "-Duser.timezone=Asia/Seoul", "-jar", "app.jar"]
