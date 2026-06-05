import { Link, Route, Routes } from 'react-router-dom';
import { ProtectedRoute } from './routes/ProtectedRoute';
import './styles/app.css';

const apiBaseUrl = import.meta.env.VITE_API_BASE_URL;
const wsUrl = import.meta.env.VITE_WS_URL;

function Hero() {
  return (
    <main className="app-shell">
      <section className="hero-card">
        <p className="eyebrow">Baseball Meeting</p>
        <h1>단일 monorepo 기반 서비스</h1>
        <p>
          백엔드, 프론트엔드, AI 예측 서비스를 한 저장소에서 관리합니다.
          API와 WebSocket 주소는 Vite 환경변수로만 주입됩니다.
        </p>
        <dl>
          <div>
            <dt>API</dt>
            <dd>{apiBaseUrl}</dd>
          </div>
          <div>
            <dt>WebSocket</dt>
            <dd>{wsUrl}</dd>
          </div>
        </dl>
        <Link to="/app">보호된 앱으로 이동</Link>
      </section>
    </main>
  );
}

function LoginPlaceholder() {
  return (
    <main className="app-shell">
      <section className="hero-card">
        <p className="eyebrow">Login required</p>
        <h1>로그인이 필요합니다</h1>
        <Link to="/">홈으로 돌아가기</Link>
      </section>
    </main>
  );
}

function ProtectedHome() {
  return (
    <main className="app-shell">
      <section className="hero-card">
        <p className="eyebrow">Protected</p>
        <h1>인증된 사용자 영역</h1>
      </section>
    </main>
  );
}

export function App() {
  return (
    <Routes>
      <Route path="/" element={<Hero />} />
      <Route path="/login" element={<LoginPlaceholder />} />
      <Route element={<ProtectedRoute />}>
        <Route path="/app" element={<ProtectedHome />} />
      </Route>
    </Routes>
  );
}
