import SockJS from 'sockjs-client';
import { Stomp } from '@stomp/stompjs';

class WebSocketService {
  constructor() {
    this.stompClient = null;
    this.connected = false;
    this.subscriptions = new Map();
  }

  connect(onConnected, onError) {
    if (this.connected) {
      if (onConnected) onConnected();
      return;
    }

    const socket = new SockJS('/ws'); // Proxy in vite.config.js should handle this, or use full URL
    this.stompClient = Stomp.over(socket);
    
    // Disable debug logs if needed
    // this.stompClient.debug = () => {};

    this.stompClient.connect({}, (frame) => {
      console.log('Connected: ' + frame);
      this.connected = true;
      if (onConnected) onConnected();
    }, (error) => {
      console.error('WebSocket connection error:', error);
      if (onError) onError(error);
    });
  }

  subscribe(topic, callback) {
    if (!this.connected || !this.stompClient) {
      console.warn('WebSocket not connected. Cannot subscribe to ' + topic);
      return null;
    }

    const subscription = this.stompClient.subscribe(topic, (message) => {
      const payload = JSON.parse(message.body);
      callback(payload);
    });

    this.subscriptions.set(topic, subscription);
    return subscription;
  }

  unsubscribe(topic) {
    const subscription = this.subscriptions.get(topic);
    if (subscription) {
      subscription.unsubscribe();
      this.subscriptions.delete(topic);
    }
  }

  disconnect() {
    if (this.stompClient) {
      this.stompClient.disconnect();
    }
    this.connected = false;
    this.subscriptions.clear();
  }
}

export default new WebSocketService();
