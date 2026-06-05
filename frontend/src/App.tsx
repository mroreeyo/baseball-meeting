import './styles/app.css';

const apiBaseUrl = import.meta.env.VITE_API_BASE_URL;
const wsUrl = import.meta.env.VITE_WS_URL;

export function App() {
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
      </section>
    </main>
  );
}
