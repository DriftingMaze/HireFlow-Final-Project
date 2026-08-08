import { useEffect, useRef, useState } from 'react';

import { Card, Badge, Spinner, Alert } from 'react-bootstrap';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { scopeAlertService } from '../../features/scope-alerts/Service';
import { useAuth } from '../../context/AuthContext';
import { API_BASE_URL } from '../../utils/constants';

const TIER_VARIANT = { Minor: 'info', Medium: 'warning', Major: 'danger' };

const ScopeAlertsPanel = ({ projectId }) => {
  const { token } = useAuth();
  const [alerts, setAlerts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [dismissingId, setDismissingId] = useState(null);
  const clientRef = useRef(null);

  const handleDismiss = async (alertId) => {
    setDismissingId(alertId);
    try {
      await scopeAlertService.dismiss(alertId);
      setAlerts(prev => prev.filter(a => a.id !== alertId));
    } catch {

    } finally {
      setDismissingId(null);
    }
  };

  useEffect(() => {
    scopeAlertService.getForProject(projectId)
      .then(r => setAlerts(r.data))
      .catch(() => setAlerts([]))
      .finally(() => setLoading(false));
  }, [projectId]);

  useEffect(() => {
    const wsBaseUrl = API_BASE_URL.replace(/\/api\/?$/, '');
    const stompClient = new Client({
      webSocketFactory: () => new SockJS(`${wsBaseUrl}/ws`),
      connectHeaders: { Authorization: `Bearer ${token}` },
      reconnectDelay: 5000,
      onConnect: () => {
        stompClient.subscribe(`/topic/projects/${projectId}/scope-alerts`, (frame) => {
          const alert = JSON.parse(frame.body);
          setAlerts(prev => (prev.some(a => a.id === alert.id) ? prev : [alert, ...prev]));
        });
      },
    });
    stompClient.activate();
    clientRef.current = stompClient;

    return () => {
      stompClient.deactivate();
    };
  }, [projectId, token]);

  if (loading) return <div className="text-center py-2"><Spinner animation="border" size="sm" /></div>;
  if (alerts.length === 0) return null;

  return (
    <Card className="border-0 shadow-sm mb-4">
      <Card.Body>
        <h6 className="fw-bold mb-3">
          <i className="bi bi-exclamation-triangle me-2 text-warning" />
          Scope Change Alerts
        </h6>
        {alerts.map(a => (
          <Alert key={a.id} variant={TIER_VARIANT[a.tier] || 'secondary'} className="mb-2 position-relative">
            <div className="d-flex justify-content-between align-items-start gap-2">
              <div style={{ paddingRight: '1.5rem', minWidth: 0, flex: '1 1 auto' }}>
                <Badge bg={TIER_VARIANT[a.tier] || 'secondary'} className="me-2">{a.tier}</Badge>
                <span className="small" style={{ overflowWrap: 'anywhere', wordBreak: 'break-word' }}>{a.reason}</span>
                {a.messageSnippet && (
                  <div className="small fst-italic text-muted mt-1" style={{ overflowWrap: 'anywhere', wordBreak: 'break-word' }}>
                    "{a.messageSnippet}" {a.senderName && <>&mdash; {a.senderName}</>}
                  </div>
                )}
                <div className="small text-muted mt-1">
                  {new Date(a.createdAt).toLocaleString()}
                  {' '}&middot; classified by {a.classifiedBy === 'groq' ? 'AI review' : 'keyword check'}
                </div>
              </div>
              <button
                type="button"
                aria-label="Dismiss alert"
                onClick={() => handleDismiss(a.id)}
                disabled={dismissingId === a.id}
                className="btn-close position-absolute top-0 end-0 m-2"
                style={{ fontSize: '0.7rem' }}
              />
            </div>
          </Alert>
        ))}
      </Card.Body>
    </Card>
  );
};

export default ScopeAlertsPanel;
