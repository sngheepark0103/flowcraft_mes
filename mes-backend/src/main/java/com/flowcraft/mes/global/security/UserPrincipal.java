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
 * Spring Security가 인증(Authentication) 및 인가(Authorization) 처리에 사용하는 사용자 신분증 객체 (UserDetails 구현체)
 */
@Getter
@Builder
@AllArgsConstructor
public class UserPrincipal implements UserDetails {

    private final Long id;              // DB PK
    private final String workerId;      // 사번 (로그인 ID)
    private final String password;      // 단방향 BCrypt 암호화된 비밀번호
    private final String name;          // 작업자 이름
    private final String plantCode;     // 🔒 [BOLA 방어]: 소속 사업장/공장 코드 (울산, 창원 등)
    private final Collection<? extends GrantedAuthority> authorities; // 권한 목록 (ROLE_ADMIN 등)

    // User 엔티티를 받아서 스프링 시큐리티용 UserPrincipal로 안전하게 변환해 주는 정적 팩토리 메서드
    public static UserPrincipal create(User user) {
        GrantedAuthority authority = new SimpleGrantedAuthority(user.getRole().name());

        return UserPrincipal.builder()
                .id(user.getId())
                .workerId(user.getWorkerId())
                .password(user.getPassword())
                .name(user.getName())
                .plantCode(user.getPlantCode())
                .authorities(Collections.singletonList(authority))
                .build();
    }

    // --- Spring Security UserDetails 필수 규격 메서드들 ---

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
        return workerId; // 스프링 시큐리티의 username(식별자)으로 우리의 '사번'을 사용!
    }

    // 계정 만료 여부 (true: 만료 안 됨)
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    // 계정 잠금 여부 (true: 잠기지 않음)
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    // 비밀번호 만료 여부 (true: 만료 안 됨)
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    // 계정 활성화 여부 (true: 활성화됨)
    @Override
    public boolean isEnabled() {
        return true;
    }
}
