import { useState, useEffect, useRef, useCallback } from 'react';

export const useWebSocket = (url = '/ws') => {
  const [prices, setPrices] = useState({});
  const [connected, setConnected] = useState(false);
  const stompClientRef = useRef(null);
  const reconnectTimeoutRef = useRef(null);
  const connectRef = useRef(null);

  const connect = useCallback(async () => {
    try {
      const { Client } = await import('@stomp/stompjs');
      const SockJS = (await import('sockjs-client')).default;

      const client = new Client({
        webSocketFactory: () => new SockJS(`http://localhost:8080${url}`),
        reconnectDelay: 5000,
        heartbeatIncoming: 4000,
        heartbeatOutgoing: 4000,
        onConnect: () => {
          setConnected(true);
          client.subscribe('/topic/prices', (message) => {
            try {
              const data = JSON.parse(message.body);
              if (data.updates) {
                const priceMap = {};
                data.updates.forEach((update) => {
                  priceMap[update.symbol] = update;
                });
                setPrices((prev) => ({ ...prev, ...priceMap }));
              }
            } catch (e) {
              console.error('Error parsing price update:', e);
            }
          });
        },
        onDisconnect: () => {
          setConnected(false);
        },
        onStompError: (frame) => {
          console.error('STOMP error:', frame.headers['message']);
          setConnected(false);
        },
      });

      client.activate();
      stompClientRef.current = client;
    } catch (error) {
      console.error('WebSocket connection error:', error);
      setConnected(false);
      // Retry after 5 seconds
      reconnectTimeoutRef.current = setTimeout(() => connectRef.current?.(), 5000);
    }
  }, [url]);

  useEffect(() => {
    connectRef.current = connect;
    const initialConnectTimeout = setTimeout(connect, 0);
    return () => {
      clearTimeout(initialConnectTimeout);
      if (stompClientRef.current) {
        stompClientRef.current.deactivate();
      }
      if (reconnectTimeoutRef.current) {
        clearTimeout(reconnectTimeoutRef.current);
      }
    };
  }, [connect]);

  const getPrice = useCallback(
    (symbol) => prices[symbol] || null,
    [prices]
  );

  return { prices, connected, getPrice };
};
