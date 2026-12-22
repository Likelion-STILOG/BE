# 소셜 로그인 연동

서버 환경변수에 제공자별로 다음 세 값을 설정한다. 비밀키는 프론트에 전달하지 않는다.

| 제공자 | ID | 비밀 값 | 프론트 콜백 URL |
|---|---|---|---|
| KAKAO | KAKAO_CLIENT_ID (REST API 키) | KAKAO_CLIENT_SECRET | KAKAO_REDIRECT_URI |
| NAVER | NAVER_CLIENT_ID | NAVER_CLIENT_SECRET | NAVER_REDIRECT_URI |
| APPLE | APPLE_CLIENT_ID (Services ID) | APPLE_CLIENT_SECRET (서명한 JWT, 만료 전 교체) | APPLE_REDIRECT_URI |

제공자 콘솔과 환경변수에 동일한 HTTPS 프론트 주소를 등록한다. 제공자마다 경로를 구분한다.
예시로 /auth/callback/kakao, /auth/callback/naver, /auth/callback/apple 을 사용한다.
프론트 출처는 서버 CORS_ALLOWED_ORIGINS에도 포함한다.

1. GET /api/auth/social/providers 에서 설정값 3개가 존재하는 제공자를 확인한다. 자격 증명 유효성은 실제 로그인으로 확인한다.
2. POST /api/auth/social/{provider}/start 를 호출한다. provider는 위 표의 대문자 값이다. verifier와 provider를 같은 탭 sessionStorage에 보관하고 authorizationUrl로 이동한다. verifier를 URL에 넣지 않는다.
3. 콜백 경로의 제공자가 저장값과 일치할 때만 POST /api/auth/social/{provider}/callback 에 JSON { "code": "...", "state": "...", "verifier": "..." }을 보낸다. code와 state는 콜백 쿼리에서 읽는다. 취소·오류 시 로그인 화면으로 돌아간다. 처리 후 쿼리와 임시 저장값을 제거한다.
4. signupRequired가 false면 tokens의 accessToken, refreshToken, onboarded를 기존 로그인과 같이 처리한다.
5. true면 name과 email을 미리 채우고 누락된 값은 입력받는다. Apple은 별도 scope 없이 code만 요청해 이름이 비어 있다. POST /api/auth/social/signup 에 아래 JSON을 전송한다. 응답은 기존 가입과 동일하다.

```json
{"signupToken":"...","name":"김스틸","email":"user@example.org","consents":{"terms":true,"privacy":true}}
```

인증 상태와 가입 토큰은 각각 10분간 한 번 사용 가능하다. 만료 시 처음부터 진행한다.
기존 이메일 중복은 409로 거절한다. 직접 입력한 이메일은 인증되지 않으므로 계정 연결이나 복구의 근거로 사용하지 않는다.
탈퇴는 서비스 내부 계정 삭제까지만 처리한다. 외부 제공자 연결 해제는 미정이다.
