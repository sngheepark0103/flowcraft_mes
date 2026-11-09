package com.flowcraft.mes.global.security;

import com.flowcraft.mes.domain.user.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * Spring Security 인증(Authentication) 및 인가(Authorization) 처리를 위한 사용자 Principal 객체.
 *
 * <p>보안 및 아키텍처 설계 원칙:</p>
 * <ul>
 *   <li><b>표준 규격 준수:</b> {@link UserDetails} 인터페이스를 구현하여 스프링 시큐리티의 필터 체인 및 인가 검증과 완전 통합</li>
 *   <li><b>엔티티 비오염 및 불변성(Immutability):</b> DB 엔티티({@code User}) 원본을 보안 컨텍스트에 직접 노출하지 않고,
 *       필수 식별 정보만 {@code final} 필드로 캡슐화하여 영속성 분리 및 데이터 변조 위험 차단</li>
 *   <li><b>BOLA(Broken Object Level Authorization) 방어:</b> 소속 사업장 식별자({@code plantCode})를 기본 탑재하여
 *       컨트롤러 및 서비스 계층에서 공장 단위의 엄격한 데이터 접근 제어를 즉각 수행할 수 있도록 지원</li>
 * </ul>
 */
@Getter
@Builder
@AllArgsConstructor
public class UserPrincipal implements UserDetails {

    // 사용자 고유 식별자 (DB Primary Key)
    private final Long id;

    // 작업자 사번 (로그인 ID)
    private final String workerId;

    // 단방향 BCrypt 해시 암호화된 비밀번호
    private final String password;

    // 작업자 이름
    private final String name;

    // 소속 사업장/공장 코드 (BOLA 인가 격리용)
    private final String plantCode;

    // 보유 권한 목록 (ROLE_ADMIN, ROLE_WORKER 등)
    private final Collection<? extends GrantedAuthority> authorities;

    /**
     * {@link User} 엔티티를 스프링 시큐리티 전용 {@link UserPrincipal} 객체로 변환하는 정적 팩토리 메서드.
     *
     * @param user DB에서 조회한 사용자 엔티티
     * @return 불변 상태의 인증 신분증 객체
     */
    public static UserPrincipal create(User user) {
        GrantedAuthority authority = new SimpleGrantedAuthority(user.getRole().name());

        return UserPrincipal.builder()
                .id(user.getId())
                .workerId(user.getWorkerId())
                .password(user.getPassword())
                .name(user.getName())
                .plantCode(user.getPlantCode())
                .authorities(Collections.singletonList(authority))   // 반환결과 : List<GrantedAuthority> [SimpleGrantedAuthority("Role_ADMIN")]
                .build();
    }

    // --- Spring Security UserDetails 표준 규격 구현 ---

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return workerId; // 스프링 시큐리티의 식별자(username)로 작업자 사번을 매핑
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // 계정 만료 여부 (기본 true: 만료되지 않음)
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // 계정 잠금 여부 (기본 true: 잠기지 않음)
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // 비밀번호 만료 여부 (기본 true: 만료되지 않음)
    }

    @Override
    public boolean isEnabled() {
        return true; // 계정 활성화 여부 (기본 true: 활성 계정)
    }

    /**
     * 보유 권한 목록에서 단일 역할(Role) 이름을 추출하는 편의 메서드 (예: ROLE_ADMIN)
     * 권한 목록이 비어 있는 경우 임의의 권한을 부여하지 않고 null을 반환하여 인가 실패(Default-Deny)를 유도한다.
     */
    public String getRole() {
        if (authorities == null || authorities.isEmpty()) {
            return null;
        }
        return authorities.stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .orElse(null);
    }
}
