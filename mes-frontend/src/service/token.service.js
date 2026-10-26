// 저장된 토큰을 가져와 HTTP 헤더 생성
import axios from "axios";

import userStore from "../store/userStore"

const authHeader = () => {
    // user state를 꺼내서 currentUser 변수에 담는다.
    // user state 안에는 서버(백엔드)에서 응답한 js 형태의 로그인한 사용자 User 객체가 들어가있다
    const currentUser = userStore.getState().user;
    return {
        'Content-Type': 'application/json',
        authorization: 'Bearer ' + currentUser?.token,
    };
};
export { authHeader };