# Baseball Meeting Monorepo

DugOut/Baseball Meeting 서비스를 단일 저장소에서 관리하는 monorepo입니다.

## 구조

```text
backend/      Spring Boot API, JPA/Flyway migration
frontend/     React + Vite 클라이언트
ai/           경기 전 예측(prevPred), 실시간 예측(realtimePred)
scripts/      공통 검증 스크립트
docs/         환경변수와 DB 계약 문서
.github/      CI, 한국어 커밋 검증, 시크릿 스캔
```

## 1차 배치 적용 범위

- COM-001~COM-004: 민감 파일 제외, `.env.example`, 한국어 커밋 검증, 시크릿 스캔
- BE-001~BE-006: profile 분리, prod `ddl-auto=update` 제거, Flyway, `live_win_predictions` 통일
- FE-001~FE-005: Vite env 키, API/WS URL env화, `accessToken` 저장 키 통일
- AI-001~AI-007: AI env 예시, DB env 설정, requirements 분리, `live_win_predictions` 저장 계약 통일

## 로컬 실행 개요

```bash
# Backend
cd backend
mvn test
mvn spring-boot:run

# Frontend
cd frontend
npm ci
npm run typecheck
npm run build

# AI
PYTHONPATH=. python -m unittest discover ai -s tests
```

실제 비밀값은 절대 커밋하지 말고 `.env` 또는 GitHub Secrets에만 저장합니다.
