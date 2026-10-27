package com.flowcraft.mes.domain.user.repository;


import com.flowcraft.mes.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

// 사번으로 사용자를 조회하는 쿼리 메서드가 필요하다.
// 직접 sql 쿼리를 짜지 않아도 스프링 부트가 실행될 때 이 인터페이스를 보고 실제 db와 통신하는 구현체 클래스를
// 백그라운드(프록시 기술)에서 자동으로 만들어 주입해준다.
// <User,Long> 의 의미는 이 레파지토리는 User 엔티티를 다루고, Primary Key(@Id) 타입은 Long 이다는 선언이다.
public interface UserRepository extends JpaRepository<User, Long> {

    // 사번으로 사용자 조회(로그인 시 사용)
    /*
    스프링 데이터 JPA에는 쿼리 메서드(Query Method) 규칙이 있다. 메서드 이름을 findBy + WorkerId 로 지으면,
    스프링이 이름을 알아서 읽어서 내부적으로 아래의 sql을 자동으로 번역해서 실행한다.
    SELECT * FROM users WHERE worker_id = ?;
    반환타입이 User 가 아니라 Optional<User>인 이유는 Optional은 결과가 있을 수도 있고 없을 수도 있다는 것을
    타입차원에서 알려줘서 나중에 서비스 코드에서
    userRepository.findByWokerId(id).orElseThrow() -> new CustomException("존재하지
    않는 사번입니다") 처럼
    안전하게 예외처리를 하도록 강제한다.
     */
    Optional<User> findByWorkerId(String workerId);

    // 사번 중복 체크용
    boolean existsByWorkerId(String workerId);
}
