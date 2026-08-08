import { useEffect, useState } from 'react';

import { Card, Button, Form, Spinner, Badge } from 'react-bootstrap';
import { ratingService } from '../../features/ratings/Service';
import { toastError, toastSuccess } from '../../utils/toast';

const StarInput = ({ value, onChange }) => (
  <div className="mb-3">
    {[1, 2, 3, 4, 5].map(n => (
      <i
        key={n}
        className={`bi ${n <= value ? 'bi-star-fill text-warning' : 'bi-star text-muted'} me-1`}
        style={{ fontSize: 24, cursor: 'pointer' }}
        onClick={() => onChange(n)}
      />
    ))}
  </div>
);

const RatingPanel = ({ projectId, otherPartyName }) => {
  const [loading, setLoading] = useState(true);
  const [canRate, setCanRate] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [submitted, setSubmitted] = useState(false);
  const [score, setScore] = useState(0);
  const [comment, setComment] = useState('');

  useEffect(() => {
    ratingService.canRate(projectId)
      .then(r => setCanRate(r.data.canRate))
      .catch(() => setCanRate(false))
      .finally(() => setLoading(false));
  }, [projectId]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!score) {
      toastError('Please select a star rating');
      return;
    }
    setSubmitting(true);
    try {
      await ratingService.rate(projectId, { score, comment });
      toastSuccess('Rating submitted');
      setSubmitted(true);
      setCanRate(false);
    } catch (err) {
      toastError(err.response?.data?.message || 'Failed to submit rating');
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) {
    return <div className="text-center py-3"><Spinner animation="border" size="sm" /></div>;
  }

  if (submitted) {
    return (
      <Card className="border-0 shadow-sm">
        <Card.Body className="text-center py-4">
          <i className="bi bi-check-circle-fill text-success fs-3 d-block mb-2" />
          <p className="mb-0">Thanks — your rating was submitted.</p>
        </Card.Body>
      </Card>
    );
  }

  if (!canRate) {
    return (
      <Card className="border-0 shadow-sm">
        <Card.Body className="text-center py-4 text-muted">
          <Badge bg="secondary" className="mb-2">Not available</Badge>
          <p className="mb-0 small">
            Ratings open once the project reaches Completed status, and each side can only rate once.
          </p>
        </Card.Body>
      </Card>
    );
  }

  return (
    <Card className="border-0 shadow-sm">
      <Card.Body>
        <h6 className="fw-bold mb-3">Rate {otherPartyName || 'the other party'}</h6>
        <Form onSubmit={handleSubmit}>
          <StarInput value={score} onChange={setScore} />
          <Form.Group className="mb-3">
            <Form.Control
              as="textarea"
              rows={3}
              placeholder="Optional comment..."
              value={comment}
              onChange={e => setComment(e.target.value)}
              maxLength={1000}
            />
          </Form.Group>
          <Button type="submit" variant="primary" disabled={submitting}>
            {submitting ? <Spinner animation="border" size="sm" /> : 'Submit Rating'}
          </Button>
        </Form>
      </Card.Body>
    </Card>
  );
};

export default RatingPanel;
