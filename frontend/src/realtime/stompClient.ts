import { Client, type IMessage, type StompSubscription } from '@stomp/stompjs';

export interface RealtimeConnectionOptions {
  getAccessToken: () => string | null;
  onConnect?: () => void;
  onDisconnect?: () => void;
  onStompError?: (message: string) => void;
}

export class RealtimeStompClient {
  private client: Client | null = null;
  private readonly options: RealtimeConnectionOptions;

  constructor(options: RealtimeConnectionOptions) {
    this.options = options;
  }

  connect(): void {
    if (this.client?.active) {
      return;
    }

    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    const brokerURL = `${protocol}//${window.location.host}/ws`;

    this.client = new Client({
      brokerURL,
      reconnectDelay: 5000,
      beforeConnect: () => {
        const token = this.options.getAccessToken();
        if (this.client && token) {
          this.client.connectHeaders = {
            Authorization: `Bearer ${token}`,
          };
        }
      },
      onConnect: () => {
        this.options.onConnect?.();
      },
      onDisconnect: () => {
        this.options.onDisconnect?.();
      },
      onStompError: (frame) => {
        this.options.onStompError?.(frame.headers['message'] ?? 'STOMP error');
      },
    });

    this.client.activate();
  }

  subscribe<T>(destination: string, handler: (payload: T) => void): StompSubscription | null {
    if (!this.client?.connected) {
      return null;
    }
    return this.client.subscribe(destination, (message: IMessage) => {
      try {
        handler(JSON.parse(message.body) as T);
      } catch {
        // Ignore malformed payloads on non-JSON frames
      }
    });
  }

  disconnect(): void {
    if (this.client) {
      void this.client.deactivate();
      this.client = null;
    }
  }
}

// TODO(notification): Wire kitchen/waiter/receptionist/customer STOMP subscriptions with 5s polling fallback (feature 6.8), xem docs/architecture.md
