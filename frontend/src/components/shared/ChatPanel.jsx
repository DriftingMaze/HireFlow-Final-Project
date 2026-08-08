import { useEffect, useRef, useState } from 'react';

import { Card, Form, Button, Spinner } from 'react-bootstrap';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { chatService } from '../../features/chat/Service';
import { useAuth } from '../../context/AuthContext';
import { API_BASE_URL } from '../../utils/constants';
import { toastError } from '../../utils/toast';

const ChatPanel = ({ projectId }) => {
  const { user, token } = useAuth();
  const [messages, setMessages] = useState([]);
  const [draft, setDraft] = useState('');
  const [loading, setLoading] = useState(true);
  const [connected, setConnected] = useState(false);
  const clientRef = useRef(null);
  const bottomRef = useRef(null);

  useEffect(() => {
    chatService.getHistory(projectId)
      .then(r => setMessages(r.data))
      .catch(() => toastError('Failed to load chat history'))
      .finally(() => setLoading(false));
  }, [projectId]);

  useEffect(() => {

    const wsBaseUrl = API_BASE_URL.replace(/\/api\/?$/, '');
    const stompClient = new Client({
      webSocketFactory: () => new SockJS(`${wsBaseUrl}/ws`),
      connectHeaders: { Authorization: `Bearer ${token}` },
      reconnectDelay: 5000,
      onConnect: () => {
        setConnected(true);
        stompClient.subscribe(`/topic/projects/${projectId}`, (frame) => {
          const body = JSON.parse(frame.body);
          setMessages(prev => (prev.some(m => m.id === body.id) ? prev : [...prev, body]));
        });
      },
      onStompError: () => setConnected(false),
      onWebSocketClose: () => setConnected(false),
    });
    stompClient.activate();
    clientRef.current = stompClient;

    return () => {
      stompClient.deactivate();
    };
  }, [projectId, token]);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  const handleSend = async (e) => {
    e.preventDefault();
    const content = draft.trim();
    if (!content) return;
    setDraft('');

    if (connected && clientRef.current?.connected) {
      clientRef.current.publish({
        destination: `/app/projects/${projectId}/send`,
        body: JSON.stringify({ content }),
      });
    } else {
      try {
        const res = await chatService.send(projectId, content);
        setMessages(prev => [...prev, res.data]);
      } catch {
        toastError('Failed to send message');
      }
    }
  };

  return (
    <Card className="border-0 shadow-sm">
      <Card.Body>
        <div className="d-flex justify-content-between align-items-center mb-3">
          <h6 className="fw-bold mb-0">Project Chat</h6>
          <small className={connected ? 'text-success' : 'text-muted'}>
            <i className="bi bi-circle-fill me-1" style={{ fontSize: 8 }} />
            {connected ? 'Live' : 'Offline (sending via REST)'}
          </small>
        </div>

        {loading ? (
          <div className="text-center py-4"><Spinner animation="border" size="sm" /></div>
        ) : (
          <div style={{ maxHeight: 340, overflowY: 'auto' }} className="mb-3 px-1">
            {messages.length === 0 && (
              <p className="text-muted small text-center py-4">No messages yet. Say hello!</p>
            )}
            {messages.map(m => (
              <div
                key={m.id}
                className={`d-flex mb-2 ${m.senderId === user?.id ? 'justify-content-end' : 'justify-content-start'}`}
              >
                <div
                  className={`p-2 px-3 rounded-3 ${m.senderId === user?.id ? 'bg-primary text-white' : 'bg-light'}`}
                  style={{ maxWidth: '75%' }}
                >
                  {m.senderId !== user?.id && (
                    <div className="small fw-bold mb-1">{m.senderName}</div>
                  )}
                  <div className="small">{m.content}</div>
                  <div className={`small mt-1 ${m.senderId === user?.id ? 'text-white-50' : 'text-muted'}`}>
                    {new Date(m.sentAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                  </div>
                </div>
              </div>
            ))}
            <div ref={bottomRef} />
          </div>
        )}

        <Form onSubmit={handleSend} className="d-flex gap-2">
          <Form.Control
            placeholder="Type a message..."
            value={draft}
            onChange={e => setDraft(e.target.value)}
          />
          <Button type="submit" variant="primary" disabled={!draft.trim()}>
            <i className="bi bi-send" />
          </Button>
        </Form>
      </Card.Body>
    </Card>
  );
};

export default ChatPanel;
