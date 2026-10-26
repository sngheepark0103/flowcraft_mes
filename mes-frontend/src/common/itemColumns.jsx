import React from 'react';

/**
 * 품목 마스터(Item) 테이블 컬럼 정의
 테이블 UI 수정 없이 Columns 설정 파일만 고치면 자동으로 테이블에 반영이된다. 
 어떤 데이터를 어떤 제목으로, 어떤 포멧(ex. $45000, 1,000EA, 단위)으로 보여줄 것인가를 정의한
 메타데이터 명세서이다.

 1. 유지보수 극대화 -> 예를들어 단가 컬럼을 숨기고 재고 수량을 앞당겨라는 요구사항이 오면, 테이블 화면 html 코드를
 한줄도 건들이지 말고 itemColumns.jsx 파일만 수정하면 된다.

 2. 무한 재사용 -> itemColums 하나만 있으면 품목 마스터 화면, 품목 검색 팝업 모달, 엑셀 다운로드 컬럼 목록 등에서
 똑같은 정의를 10번이고 재사용할 수 있다. 유지보수 비용 90% 절감.
 
 결과는 객체(Object)가 담긴 순수 자바스크립트 배열(Array)이다.
 json은 {"name","값"} 처럼 오직 문자열, 숫자, 불리언 같은 순수 데이터만 들어갈 수 있다(함수 못넣음)
 근데 itemsColumns 안을 보면 render 같이 자바스크립트함수와 HTML 태그(JSX)가 들어가있다. 
 즉, itemsColumns는 'JSON이 아니다' '자바스크립트 객체배열(Array)' 이다.
 이 차이가 성능과 유연성에서 차이를 만든다.
 테이블을 어떻게 그릴지 지시하는 테이블 렌더링 설계도(설정 배열)이다.
 */
export const itemColumns = [
  { key: 'itemCode', label: '품목코드', width: '180px', isMono: true },
  {
    key: 'itemType',
    label: '품목구분',
    width: '110px',
    render: (row) => (
      row.itemType === 'PRODUCT' ? (
        <span className="badge badge-running">완제품</span>
      ) : (
        <span className="badge badge-ready">원자재</span>
      )
    )
  },
  { key: 'itemName', label: '품명', isBold: true },
  { key: 'spec', label: '규격 및 사양' },
  { key: 'unit', label: '단위', width: '80px' },
  {
    key: 'safetyStock',
    label: '안전재고',
    width: '110px',
    isMono: true,
    render: (row) => Number(row.safetyStock || 0).toLocaleString()
  },
  {
    key: 'unitCost',
    label: '표준단가',
    width: '130px',
    isMono: true,
    render: (row) => `₩ ${Number(row.unitCost || 0).toLocaleString()}`
  },
];
