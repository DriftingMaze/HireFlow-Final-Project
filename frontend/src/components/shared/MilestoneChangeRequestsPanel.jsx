import { useEffect, useState } from 'react';

import { Card, Badge, Button, Spinner, Modal } from 'react-bootstrap';
import { milestoneChangeRequestService } from '../../features/client-project-detail/Service';
import { toastSuccess, toastError } from '../../utils/toast';

const STATUS_VARIANT = { Pending: 'warning', Accepted: 'success', Rejected: 'danger', Cancelled: 'secondary' };

const MilestoneChangeRequestsPanel = ({ projectId, role, onChanged }) => {
  const [requests, setRequests] = useState([]);
  const [loading, setLoading] = useState(true);
  const [rejectTarget, setRejectTarget] = useState(null);
  const [rejectNote, setRejectNote] = useState('');
  const [busyId, setBusyId] = useState(null);

  const load = () => {
    milestoneChangeRequestService.getForProject(projectId)
      .then(r => setRequests(r.data))
      .catch(() => {})
      .finally(() => setLoading(false));
  };

  useEffect(() => { load();  }, [projectId]);

  const handleAccept = async (id) => {
    setBusyId(id);
    try {
      await milestoneChangeRequestService.accept(id);
      toastSuccess('Change accepted.');
      load();
      onChanged?.();
    } catch (err) { toastError(err.response?.data?.message || 'Failed to accept'); }
    finally { setBusyId(null); }
  };

  const handleRejectSubmit = async (e) => {
    e.preventDefault();
    setBusyId(rejectTarget.id);
    try {
      await milestoneChangeRequestService.reject(rejectTarget.id, rejectNote.trim());
      toastSuccess('Change request rejected.');
      setRejectTarget(null);
      setRejectNote('');
      load();
    } catch (err) { toastError(err.response?.data?.message || 'Failed to reject'); }
    finally { setBusyId(null); }
  };

  const handleCancel = async (id) => {
    if (!window.confirm('Cancel this change request?')) return;
    setBusyId(id);
    try {
      await milestoneChangeRequestService.cancel(id);
      toastSuccess('Change request cancelled.');
      load();
    } catch (err) { toastError(err.response?.data?.message || 'Failed to cancel'); }
    finally { setBusyId(null); }
  };

  if (loading) return null;

  const pending = requests.filter(r => r.status === 'Pending');
  const resolved = requests.filter(r => r.status !== 'Pending');

  if (requests.length === 0) return null;

  return (
    <Card className="border-0 shadow-sm mb-4">
      <Card.Body>
        <h6 className="fw-bold mb-3">
          <i className="bi bi-arrow-left-right me-2 text-primary" />
          Milestone Change Requests
        </h6>

        {[...pending, ...resolved].map(r => (
          <div key={r.id} className="border rounded p-3 mb-2">
            <div className="d-flex justify-content-between align-items-start flex-wrap gap-2">
              <div style={{ minWidth: 0, flex: '1 1 320px' }}>
                <div className="d-flex align-items-center gap-2 mb-1">
                  <Badge bg={STATUS_VARIANT[r.status] || 'secondary'}>{r.status}</Badge>
                  <Badge bg="light" text="dark" className="border">
                    {r.type === 'CREATE' ? 'New milestone' : `Edit: ${r.targetMilestoneTitle}`}
                  </Badge>
                  {r.refundRequired && r.status === 'Pending' && role === 'client' && (
                    <Badge bg="info" text="dark">Refund will be issued if accepted</Badge>
                  )}
                </div>
                <div className="fw-semibold" style={{ overflowWrap: 'anywhere', wordBreak: 'break-word' }}>{r.proposedTitle}</div>
                {r.proposedDescription && (
                  <div className="text-muted small mt-1" style={{ whiteSpace: 'pre-wrap', overflowWrap: 'anywhere', wordBreak: 'break-word' }}>
                    {r.proposedDescription}
                  </div>
                )}
                <div className="text-muted small mt-1">
                  ₹{r.proposedAmount?.toLocaleString()}
                  {r.proposedDueDate && <> &middot; Due {new Date(r.proposedDueDate).toLocaleDateString()}</>}
                  {' '}&middot; Proposed by {r.requestedByName}
                </div>
                {r.responseNote && (
                  <div className="text-muted small mt-1 fst-italic" style={{ overflowWrap: 'anywhere', wordBreak: 'break-word' }}>
                    Note: {r.responseNote}
                  </div>
                )}
              </div>

              {r.status === 'Pending' && role === 'freelancer' && (
                <div className="d-flex gap-2">
                  <Button size="sm" variant="success" disabled={busyId === r.id} onClick={() => handleAccept(r.id)}>
                    {busyId === r.id ? <Spinner size="sm" /> : 'Accept'}
                  </Button>
                  <Button size="sm" variant="outline-danger" disabled={busyId === r.id}
                    onClick={() => { setRejectNote(''); setRejectTarget(r); }}>
                    Reject
                  </Button>
                </div>
              )}
              {r.status === 'Pending' && role === 'client' && (
                <Button size="sm" variant="outline-secondary" disabled={busyId === r.id} onClick={() => handleCancel(r.id)}>
                  Cancel Request
                </Button>
              )}
            </div>
          </div>
        ))}
      </Card.Body>

      <Modal show={!!rejectTarget} onHide={() => setRejectTarget(null)}>
        <Modal.Header closeButton>
          <Modal.Title className="fw-bold">Reject Change Request</Modal.Title>
        </Modal.Header>
        <form onSubmit={handleRejectSubmit}>
          <Modal.Body>
            <p className="text-muted small">Proposed: <strong>{rejectTarget?.proposedTitle}</strong></p>
            <label className="form-label small fw-semibold">Reason (optional)</label>
            <textarea
              className="form-control" rows={3} maxLength={500}
              placeholder="Let the client know why..."
              value={rejectNote}
              onChange={e => setRejectNote(e.target.value)}
            />
          </Modal.Body>
          <Modal.Footer>
            <Button type="submit" variant="danger" disabled={busyId === rejectTarget?.id}>
              {busyId === rejectTarget?.id && <Spinner size="sm" className="me-2" />}Reject
            </Button>
            <Button variant="outline-secondary" onClick={() => setRejectTarget(null)}>Cancel</Button>
          </Modal.Footer>
        </form>
      </Modal>
    </Card>
  );
};

export default MilestoneChangeRequestsPanel;
