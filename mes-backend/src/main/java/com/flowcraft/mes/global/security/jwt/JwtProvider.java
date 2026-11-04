package com.flowcraft.mes.global.security.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SecurityException;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * JWT(JSON Web Token) 발급, 서명 검증 및 클레임 파싱을 전담하는 핵심 보안 컴포넌트.
 *
 * <p>주요 설계 원칙:</p>
 * <ul>
 *   <li><b>최신 표준 준수:</b> Spring Boot 3.x 환경에 맞추어 JJWT 0.12.x 표준 빌더 및 파서(verifyWith, parseSignedClaims) 적용</li>
 *   <li><b>단일 책임 원칙(SRP):</b> 교체 가능성이 희박한 유틸리티성 컴포넌트 특성을 고려하여 불필요한 인터페이스(Impl) 분리를 지양하고 단일 클래스로 유지</li>
 *   <li><b>성능 최적화:</b> 서버 기동 시 {@link #init()}에서 SecretKey 객체를 메모리에 1회 캐싱하여 매 요청 시의 암호화 키 생성 오버헤드 최소화</li>
 * </ul>
 */
@Slf4j
@Component
public class JwtProvider {

    // Base64 인코딩된 서명용 비밀키 (application.yml 또는 환경변수 주입)
    @Value("${jwt.secret}")
    private String secretKeyString;

    // Access Token 유효 시간 (밀리초 단위)
    @Value("${jwt.expiration}")
    private long tokenValidityInMilliseconds;

    private SecretKey secretKey;

    /**
     * Base64 인코딩된 비밀키를 디코딩하여 HMAC-SHA 대칭키 객체({@link SecretKey})로 초기화한다.
     * 빈(Bean) 생성 직후 1회 실행되어 메모리에 키를 캐싱한다.
     */
    @PostConstruct
    public void init() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKeyString);
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 인증된 사용자의 식별자(사번)와 권한 정보를 담은 JWT Access Token을 발급한다.
     *
     * @param workerId 작업자 사번 (토큰 식별자 Subject)
     * @param role     사용자 권한 (예: ROLE_ADMIN, ROLE_WORKER)
     * @param plantCode 소속 사업장 코드 (예: PLANT-ULSAN - BOLA 방어용)
     * @return         서명된 JWT 문자열
     */
    public String generateToken(String workerId, String role, String plantCode) {
        long now = System.currentTimeMillis();
        Date validity = new Date(now + tokenValidityInMilliseconds);

        return Jwts.builder()
                .subject(workerId)                  // 사번 식별자
                .claim("role", role)          // 인가용 권한 클레임
                .claim("plantCode", plantCode)      // BOLA 멀티 팩토리 격리용 공장 코드
                .issuedAt(new Date(now))            // 토큰 발행 일시
                .expiration(validity)               // 토큰 만료 일시
                .signWith(secretKey)                // JJWT 0.12.x 키 기반 자동 알고리즘 매핑 서명
                .compact();
    }

    /**
     * Access Token의 유효 시간을 초 단위로 반환한다.
     * <p>쿠키 Max-Age, 응답 expiresIn 등 JWT 만료와 동기화가 필요한 모든 곳은
     * 이 메서드를 단일 출처(Single Source of Truth)로 사용해야 한다.</p>
     *
     * @return 토큰 유효 시간(초)
     */
    public long getExpirationSeconds() {
        return tokenValidityInMilliseconds / 1000;
    }

    /**
     * JWT 토큰의 Subject 클레임에서 작업자 사번(workerId)을 추출한다.
     *
     * @param token JWT 토큰 문자열
     * @return 추출된 작업자 사번
     */
    public String getWorkerId(String token) {
        return parseClaims(token).getSubject();
    }

    /**
     * 토큰의 전자서명 일치 여부 및 만료 상태를 검증한다.
     *
     * @param token 검증 대상 JWT 토큰
     * @return 유효한 토큰인 경우 true, 위변조/만료/형식오류 발생 시 false
     */
    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (SecurityException | MalformedJwtException e) {
            log.warn("유효하지 않은 JWT 서명입니다.");
        } catch (ExpiredJwtException e) {
            log.warn("만료된 JWT 토큰입니다.");
        } catch (UnsupportedJwtException e) {
            log.warn("지원되지 않는 JWT 토큰 형식입니다.");
        } catch (IllegalArgumentException e) {
            log.warn("JWT 클레임이 비어있거나 잘못되었습니다.");
        }
        return false;
    }

    /**
     * 비밀키를 사용해 토큰의 서명을 검증하고 내부 클레임(Payload)을 파싱한다.
     *
     * @param token JWT 토큰
     * @return 파싱된 {@link Claims} 페이로드
     */
    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)              // 최신 파서 검증 키 지정
                .build()
                .parseSignedClaims(token)           // 서명 검증 및 파싱
                .getPayload();                      // 페이로드 추출
    }
}
