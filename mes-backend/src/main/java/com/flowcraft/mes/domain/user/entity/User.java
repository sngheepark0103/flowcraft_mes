package com.flowcraft.mes.domain.user.entity;
// 사번(workerId)을 고유 로그인 아이디로 사용한다.

// BaseTimeEntity는 모든 테이블에 공통으로 필요한 생성일시(createdAt)와 수정일시(updatedAt)를
// 매번 컬럼으로 정의하지 않고, 상속받아 자동으로 관리해주는 공통 감사(Audit) 클래스입니다.
import com.flowcraft.mes.global.common.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
// 대부분의 데이터베이스에서 USER 은 DB 자체의 시스템 예약어이다. 테이블이름을 user 로 지으면 sql 파싱 에러가 발생하기 때문에
// 테이블 명은 복수형인 users로 짓는다.
@Table(name= "users")
@Getter
// access = AccessLevel.PROTECTED 는 외부에서 무분별한 빈 객체 생성을 막는다.
// JPA는 내부적으로 객체를 만들 때 '기본 생성자'가 반드시 필요합니다.
// 하지만 개발자가 실수로 new User() 처럼 필수 데이터(사번, 비밀번호 등)가 하나도 안 들어간 깡통 객체를 함부로 만들어서 DB에 넣으면
// 데이터 무결성이 깨집니다.
// 그래서 JPA는 쓸 수 있게 열어두되, 다른 개발자가 직접 호출하지 못하도록 PROTECTED로 안전장치를 거는 것입니다
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class User extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 사번 (로그인 ID로 사용 : EMP-9002 등)
    @Column(name="worker_id", nullable = false, unique = true, length = 50)
    private String workerId;

    // 단방향 BCrypt 암호화된 비밀번호
    @Column(nullable = false, length=200)
    private String password;

    // 작업자 이름
    @Column(nullable = false, length = 50)
    private String name;

    // 소속 부서
    @Column(length = 50)
    private String department;

    // BOLA 방어 : 소속 사업장/공장 코드 (예: PLANT-ULSAN, PLANT-CHANGWON)
    // 다른 사업장의 작업지시나 생산실적 데이터에 접근하는 것을 원천 차단하기 위한 필수 식별자
    @Column(name = "plant_code", nullable = false, length = 50)
    private String plantCode;

    // 권한 (ADMIN, MANAGER, WORKER)
    // @Enumerated는 필수이다. 권한 컬럼 위에 붙어있는 이 어노테이션은 자바의 enum을 db에 어떻게 저장할지 결정한다.
    // 만약에 string 을 안쓰면 기본값이 original로 동작해서 db에 0,1,2 같은 숫자로 들어간다.
    // 그래서 무조건 문자열 그대로 저장되도록 EnumType 을 String으로 강제한다.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

}



















