import { Client, type messageCallbackType, type StompHeaders, type StompSubscription } from '@stomp/stompjs';
import { tokenStorage } from '../lib/auth/tokenStorage';

const activeClients = new Set<Client>();
const activeSubscriptions = new Set<StompSubscription>();

export function registerStompSubscription(subscription: StompSubscription): StompSubscription {
  activeSubscriptions.add(subscription);

  const originalUnsubscribe = subscription.unsubscribe.bind(subscription);
  subscription.unsubscribe = (headers?: StompHeaders) => {
    activeSubscriptions.delete(subscription);
    originalUnsubscribe(headers);
  };

  return subscription;
}

function registerStompClient(client: Client): Client {
  activeClients.add(client);

  const originalSubscribe = client.subscribe.bind(client);
  client.subscribe = (
    destination: string,
    callback: messageCallbackType,
    headers?: StompHeaders,
  ): StompSubscription => registerStompSubscription(originalSubscribe(destination, callback, headers));

  const originalDeactivate = client.deactivate.bind(client);
  client.deactivate = async (options?: Parameters<Client['deactivate']>[0]) => {
    activeClients.delete(client);
    return originalDeactivate(options);
  };

  return client;
}

export async function deactivateActiveStompSessions(): Promise<void> {
  const subscriptions = [...activeSubscriptions];
  activeSubscriptions.clear();
  for (const subscription of subscriptions) {
    try {
      subscription.unsubscribe();
    } catch {
      // Best-effort session cleanup should continue even if one subscription is already closed.
    }
  }

  const clients = [...activeClients];
  activeClients.clear();
  await Promise.all(
    clients.map(async (client) => {
      try {
        await client.deactivate({ force: true });
      } catch {
        // Best-effort session cleanup should not block token removal or router notification.
      }
    }),
  );
}

export function createChatStompClient(): Client {
  const brokerURL = import.meta.env.VITE_WS_URL;
  if (!brokerURL) {
    throw new Error('VITE_WS_URL 환경변수가 설정되지 않았습니다.');
  }

  const token = tokenStorage.getAccessToken();
  if (!token) {
    throw new Error('WebSocket 연결을 위한 accessToken이 없습니다.');
  }

  return registerStompClient(
    new Client({
      brokerURL,
      connectHeaders: {
        Authorization: `Bearer ${token}`,
      },
      reconnectDelay: 5000,
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,
    }),
  );
}
