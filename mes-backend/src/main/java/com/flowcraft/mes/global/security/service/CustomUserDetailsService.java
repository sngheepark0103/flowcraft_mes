package com.flowcraft.mes.global.security.service;

import com.flowcraft.mes.domain.user.entity.User;
import com.flowcraft.mes.domain.user.repository.UserRepository;
import com.flowcraft.mes.global.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Spring Security 인증 과정에서 DB로부터 사용자 정보를 조회하여 UserDetails 객체를 생성하는 서비스.
 *
 * <p>보안 및 아키텍처 설계 원칙:</p>
 * <ul>
 *   <li><b>단일 식별자 매핑:</b> MES 시스템 특성에 맞추어 사번(workerId)을 표준 식별자(username)로 사용하여 사용자 조회</li>
 *   <li><b>읽기 전용 트랜잭션:</b> {@code @Transactional(readOnly = true)}를 적용하여 영속성 컨텍스트 오버헤드를 줄이고 데이터 변조 방지</li>
 *   <li><b>계정 열거(User Enumeration) 방어:</b> 사용자가 존재하지 않을 경우 시스템 세부 정보 노출을 방지하기 위해 표준 예외 메시지 처리</li>
 *   <li><b>도메인 엔티티 캡슐화:</b> DB 엔티티 원본 대신 불변 DTO 성격의 {@link UserPrincipal}로 즉시 변환하여 보안 계층으로 전달</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * 작업자 사번(workerId)을 기반으로 사용자 계정 및 권한 정보를 조회한다.
     *
     * @param workerId 작업자 사번 (Spring Security의 username에 해당)
     * @return 스프링 시큐리티에서 인증에 사용할 {@link UserDetails} (UserPrincipal)
     * @throws UsernameNotFoundException 해당 사번의 사용자가 존재하지 않을 경우 발생
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String workerId) throws UsernameNotFoundException {
        User user = userRepository.findByWorkerId(workerId)
                .orElseThrow(() -> {
                    log.warn("인증 실패 - 존재하지 않는 작업자 사번: {}", workerId);
                    return new UsernameNotFoundException("해당 사번의 사용자를 찾을 수 없습니다: " + workerId);
                });

        return UserPrincipal.create(user);
    }
}
