/**
 * FlowCraft MES 사용자 권한 (Role) 상수 정의
 * Spring Security의 'ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_WORKER'와 1:1 매핑
 */
export const Role = {
  ADMIN: 'ROLE_ADMIN',       // 시스템 총괄 관리자 (전체 메뉴 접근 가능)
  MANAGER: 'ROLE_MANAGER',   // 생산/품질 관리 책임자 (기준정보, 수주, 생산지시)
  WORKER: 'ROLE_WORKER',     // 현장 작업자 (POP 현장단말기 조작)
};

export const RoleLabels = {
  [Role.ADMIN]: '시스템 관리자',
  [Role.MANAGER]: '생산 관리자',
  [Role.WORKER]: '현장 작업자',
};
