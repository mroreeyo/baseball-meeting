# 환경변수 명세

## Backend

| 이름 | 설명 |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `local`, `dev`, `prod` |
| `SERVER_PORT` | API 서버 포트 |
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` | MySQL 연결 정보 |
| `JWT_SECRET` | JWT 서명 키. 운영에서는 필수 |
| `JWT_ACCESS_TOKEN_EXPIRATION_MS`, `JWT_REFRESH_TOKEN_EXPIRATION_MS` | 토큰 만료 시간 |
| `KAKAO_REST_API_KEY`, `KAKAO_CLIENT_SECRET` | 카카오 연동 설정 |
| `CORS_ALLOWED_ORIGINS`, `WS_ALLOWED_ORIGINS` | 허용 origin 목록. 운영에서는 wildcard 금지 |
| `AI_PREV_BASE_URL`, `AI_REALTIME_BASE_URL` | AI 서비스 기본 주소 |

## Frontend

| 이름 | 설명 |
|---|---|
| `VITE_APP_ENV` | `local`, `dev`, `prod` |
| `VITE_API_BASE_URL` | 백엔드 API 기본 주소 |
| `VITE_WS_URL` | `/ws-chat` WebSocket 주소 |
| `VITE_KAKAO_REST_API_KEY` | 브라우저에 노출 가능한 카카오 공개 키 |
| `VITE_KAKAO_REDIRECT_URI` | 카카오 redirect URI |

주의: `VITE_` 값은 번들에 포함되므로 비밀키를 넣지 않습니다.

## AI

| 이름 | 설명 |
|---|---|
| `APP_ENV` | `local`, `dev`, `prod`, `test` |
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | DB 연결 정보 |
| `DB_SSL_MODE`, `DB_CHARSET` | DB 연결 옵션 |
| `REGISTER_SECRET_TOKEN` | 실시간 경기 등록 API 보호 토큰 |
| `PREV_MODEL_VERSION`, `REALTIME_MODEL_VERSION` | 저장 결과에 기록할 모델 버전 |
| `REALTIME_MODEL_PATH` | 실시간 모델 파일 경로 |
