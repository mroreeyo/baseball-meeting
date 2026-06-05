import { Client } from '@stomp/stompjs';
import { tokenStorage } from '../lib/auth/tokenStorage';

export function createChatStompClient(): Client {
  const brokerURL = import.meta.env.VITE_WS_URL;
  if (!brokerURL) {
    throw new Error('VITE_WS_URL 환경변수가 설정되지 않았습니다.');
  }

  const token = tokenStorage.getAccessToken();
  if (!token) {
    throw new Error('WebSocket 연결을 위한 accessToken이 없습니다.');
  }

  return new Client({
    brokerURL,
    connectHeaders: {
      Authorization: `Bearer ${token}`,
    },
    reconnectDelay: 5000,
    heartbeatIncoming: 10000,
    heartbeatOutgoing: 10000,
  });
}
