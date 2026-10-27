package com.flowcraft.mes.global.security.jwt;

/*
JwtProvider Impl을 실무에서 만들 필요가 없는 이유
그런데 실무 10년차는 왜 Impl 없이 JwtProvider 클래스 하나만 둘까요?
인터페이스는 "나중에 다른 구현체로 갈아끼울 가능성이 있을 때" 만듭니다.
(예: 결제 시스템 PaymentService ➔ KakaoPayService, TossPayService로 언제든 교체될 수 있을 때)
하지만 JwtProvider는 어떤가요? 토큰을 찍어내고 검사하는 기계인데, 내일이나 모레 다른 기계로 갈아끼울 일이 있을까요? 없습니다. 평생 이 하나의 코드만 씁니다.
교체할 일도 없는데 껍데기 인터페이스(JwtProvider)와 알맹이(JwtProviderImpl)를 둘 다 만들면:
파일 개수만 2배로 늘어나서 프로젝트가 복잡해집니다.
코드를 보려고 F3(정의로 이동)을 누르면 인터페이스 껍데기로 먼저 가서, 다시 구현체를 찾아 들어가야 하는 피로감이 생깁니다.
그래서 실무에서는 **"교체할 일 없는 유틸리티성 컴포넌트는 무의미한 인터페이스(Useless Interface)를 만들지 않고 깔끔하게 클래스 하나로 만든다"**가 현대적인 개발 표준

해당 파일이 왜 있는건지? 쉽게말하면 공장의 위조 방지 신분증(사원증)발급기 겸 검사기이다.
[1. 출근 / 로그인할 때]
사용자: "저 사번 EMP-001이고 비밀번호 맞췄어요, 들여보내 주세요!"
JwtProvider: "비밀번호 일치 확인! 여기 오늘 하루 쓸 수 있는 '암호화된 사원증(JWT 토큰)' 받으세요."
👉 generateToken() 호출
[2. 작업할 때 (주문 조회, 재고 등록 등)]
사용자: "저 재고 목록 좀 볼게요. 여기 제 사원증(JWT 토큰)입니다."
JwtProvider: (사원증을 돋보기로 보며)
  - "이거 우리 서버가 발급한 진짜 도장 맞아? 위조된 거 아냐?"
  - "어제 발급받은 거 아냐? 유효시간 안 지났어?"
  - "사원증 안에 적힌 사번이 누구지? 아, 박승희 연구원이 맞네 통과!"
👉 validateToken(), getWorkerId() 호출
즉, 백엔드에서 토큰을 만들고, 위조 여부를 검사하고, 토큰 안에서 사번을 꺼내는 모든 일을 도맡아 하는 전담 기계입니다.
 */

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Slf4j
@Component
public class JwtProvider {

    // @Value("${jwt.secret}")의 마법: 스프링 부트가 켜질 때 yml 파일의 jwt.secret: 뒤에 적힌 글자를 자동으로 읽어와서 자바 변수에 쏙 배달(주입)해 줍니다.
    @Value("${jwt.secret}")
    private String secretKeyString;

    @Value("${jwt.expiration}")
    private long tokenValidityInMilliseconds;

    private SecretKey secretKey;

    // 1. 서버가 뜰 때 딱 한번만 비밀키 객체를 생성해서 메모리에 캐싱(성능 최적화)
    /*
    Base64로 인코딩된 secretKeyString을 SecretKey 객체에 넣기 위해서 필요한 메서드.
    이미 설정파일에서 설정된 비밀키는 jwt 라이브러리가 사용할 수 있는 객체로 변환해서 준비하는 것. (디코딩)
    토큰을 발급할 때 마다. 이미 준비된 secretKey를 재사용하는 것이다.
    PostConstruct 어노테이션이 붙어있기 때문에 Spring Bean 초기화 과정에서 해당 메서드가 실행되는 것임.
    인코딩된 비밀키를 디코딩해서 바이트형식으로 만들어서 secretKey 객체에 넣어줌.
     */
    @PostConstruct
    public void init() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKeyString);
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    // 2. 신분증(JWT 토큰) 발급 : 최신 0.12.x 빌더 패턴 적용
    public String generateToken(String workerId, String role) {
        long now = System.currentTimeMillis();
        Date validity = new Date(now + tokenValidityInMilliseconds);

        return Jwts.builder()
                .subject(workerId)  // 사번 (식별자)
                .claim("role", role)  // 권한 (ROLE_ADMIN 등)
                .issuedAt(new Date(now))    // 발행 시간
                .expiration(validity)  // 만료 시간
                .signWith(secretKey)   // 0.12.x : 알고리즘 지정 없이 키만 넘기면 자동 매핑
                .compact();
    }

    // 3. 토큰에서 사번(workerId) 꺼내기
    public String getWorkerId(String token) {
        return parseClaims(token).getSubject();
    }

    // 4. 신분증 위조 및 만료 여부 검증 (실무 표준 꼼꼼한 예외 처리)
    public boolean validateToken(String token) {
        try{
            parseClaims(token);
            return true;
        } catch (SecurityException | MalformedJwtException e) {
            log.warn("잘못된 JWT 서명입니다.");
        } catch (ExpiredJwtException e) {
            log.warn("만료된 JWT 토큰입니다.");
        } catch (UnsupportedJwtException e){
            log.warn("지원되지 않는 JWT 토큰입니다.");
        }  catch (IllegalArgumentException e){
            log.warn("JWT 토큰이 비어있거나 잘못되었습니다.");
        }
        return false;
    }

    // 5. 토큰 파싱: 최신 0.12.x 표준 parser() 문법 적용
    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)    // 최신 문법: verifyWith
                .build()
                .parseSignedClaims(token)  // 최신 문법: parseSignedClaims
                .getPayload();             // 최신 문법: getPayload (getBody 대체)
    }


}















