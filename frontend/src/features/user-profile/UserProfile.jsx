import React, { useEffect, useState } from 'react';
import { Container, Card, Row, Col, Button, Form, Spinner, Badge } from 'react-bootstrap';
import { useParams } from 'react-router-dom';
import { Link } from 'react-router-dom';
import { userService } from './Service';
import { ratingService } from '../ratings/Service';
import { useAuth } from '../../context/AuthContext';
import { useForm } from 'react-hook-form';
import { toastSuccess, toastError } from '../../utils/toast';

const Stars = ({ score }) => (
  <span className="text-warning" aria-label={`${score} out of 5 stars`}>
    {'★'.repeat(score)}{'☆'.repeat(5 - score)}
  </span>
);

const ReviewCard = ({ review, direction }) => (
  <div className="border-bottom pb-3 mb-3">
    <div className="d-flex justify-content-between align-items-start flex-wrap gap-1">
      <div>
        <Stars score={review.score} />
        <span className="fw-semibold ms-2">
          {direction === 'received' ? (
            <>From <Link to={`/users/${review.raterId}`} className="text-decoration-none">{review.raterName}</Link></>
          ) : (
            <>To <Link to={`/users/${review.rateeId}`} className="text-decoration-none">{review.rateeName}</Link></>
          )}
        </span>
      </div>
      <small className="text-muted">{new Date(review.createdAt).toLocaleDateString()}</small>
    </div>
    {review.projectTitle && <div className="small text-muted">Project: {review.projectTitle}</div>}
    {review.comment && <p className="mb-0 mt-1">{review.comment}</p>}
  </div>
);

const UserProfile = () => {
  const { id } = useParams();
  const { user: authUser, updateUser } = useAuth();
  const isOwnProfile = !id || id === String(authUser?.id);

  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [editing, setEditing] = useState(false);
  const [saving, setSaving] = useState(false);

  const [ratingSummary, setRatingSummary] = useState(null);
  const [reviewsReceived, setReviewsReceived] = useState([]);
  const [reviewsGiven, setReviewsGiven] = useState([]);
  const [ratingsLoading, setRatingsLoading] = useState(true);

  const { register, handleSubmit, reset, formState: { errors } } = useForm();

  const loadProfile = () => {
    const req = isOwnProfile ? userService.getProfile() : userService.getUserById(id);
    req.then(r => {
      setProfile(r.data);
      reset({ fullName: r.data.fullName, phone: r.data.phone, bio: r.data.bio, skills: r.data.skills });
    }).catch(() => toastError('Failed to load profile'))
      .finally(() => setLoading(false));
  };

  const loadRatings = (userId) => {
    setRatingsLoading(true);
    Promise.all([
      ratingService.getSummaryForUser(userId),
      ratingService.getForUser(userId),
      ratingService.getGivenByUser(userId),
    ]).then(([summaryRes, receivedRes, givenRes]) => {
      setRatingSummary(summaryRes.data);
      setReviewsReceived(receivedRes.data);
      setReviewsGiven(givenRes.data);
    }).catch(() => {})
      .finally(() => setRatingsLoading(false));
  };

  useEffect(() => { loadProfile(); }, [id]);
  useEffect(() => {
    const userId = isOwnProfile ? authUser?.id : id;
    if (userId) loadRatings(userId);
  }, [id, authUser?.id]);

  const onSave = async (data) => {
    setSaving(true);
    try {
      const res = await userService.updateProfile(data);
      updateUser(res.data);
      setProfile(res.data);
      setEditing(false);
      toastSuccess('Profile updated!');
    } catch { toastError('Failed to update'); }
    finally { setSaving(false); }
  };

  const roleColor = (role) => role === 'Client' ? 'primary' : role === 'Freelancer' ? 'success' : 'danger';

  if (loading) return <div className="text-center py-5"><Spinner animation="border" variant="primary" /></div>;

  return (
    <Container className="py-5">
      <Row>
        <Col md={4} className="mb-4">
          <Card className="text-center p-4">
            <div className="profile-avatar mx-auto mb-3">
              {profile?.fullName?.[0]?.toUpperCase()}
            </div>
            <h5 className="fw-bold">{profile?.fullName}</h5>
            <div className="mb-2">
              <Badge bg={roleColor(profile?.role)} className="role-badge">{profile?.role}</Badge>
            </div>
            {profile?.isBlocked && (
              <div className="mb-2">
                <Badge bg="danger" className="role-badge">Blocked</Badge>
              </div>
            )}
            <p className="text-muted small mb-1 mt-2">{profile?.email}</p>
            {profile?.phone && <p className="text-muted small">{profile?.phone}</p>}
            {!ratingsLoading && ratingSummary?.totalRatings > 0 && (
              <div className="mt-2">
                <span className="text-warning fs-5">★</span>{' '}
                <span className="fw-bold">{ratingSummary.averageScore?.toFixed(1)}</span>{' '}
                <span className="text-muted small">({ratingSummary.totalRatings} review{ratingSummary.totalRatings !== 1 ? 's' : ''})</span>
              </div>
            )}
            {!ratingsLoading && (!ratingSummary || ratingSummary.totalRatings === 0) && (
              <p className="text-muted small mt-2 mb-0 fst-italic">No reviews yet</p>
            )}
            <p className="text-muted small mt-3 mb-0">
              Member since {new Date(profile?.createdAt).toLocaleDateString()}
            </p>
            {isOwnProfile && !editing && (
              <Button variant="outline-primary" size="sm" className="mt-3" onClick={() => setEditing(true)}>
                <i className="bi bi-pencil me-1" />Edit Profile
              </Button>
            )}
          </Card>
        </Col>

        <Col md={8}>
          {editing ? (
            <Card className="mb-4">
              <Card.Header className="bg-white fw-bold">Edit Profile</Card.Header>
              <Card.Body>
                <Form onSubmit={handleSubmit(onSave)}>
                  <Form.Group className="mb-3">
                    <Form.Label>Full Name</Form.Label>
                    <Form.Control
                      {...register('fullName', { required: 'Required', minLength: { value: 3, message: 'Min 3 characters' } })}
                      isInvalid={!!errors.fullName}
                    />
                    <Form.Control.Feedback type="invalid">{errors.fullName?.message}</Form.Control.Feedback>
                  </Form.Group>
                  <Form.Group className="mb-3">
                    <Form.Label>Phone *</Form.Label>
                    <Form.Control
                      placeholder="9876543210"
                      maxLength={10}
                      inputMode="numeric"
                      {...register('phone', {
                        required: 'Phone number is required',
                        pattern: { value: /^\d{10}$/, message: 'Phone number must be exactly 10 digits' },
                      })}
                      isInvalid={!!errors.phone}
                    />
                    <Form.Control.Feedback type="invalid">{errors.phone?.message}</Form.Control.Feedback>
                  </Form.Group>
                  <Form.Group className="mb-3">
                    <Form.Label>Bio</Form.Label>
                    <Form.Control
                      as="textarea" rows={3}
                      {...register('bio', { maxLength: { value: 500, message: 'Max 500 characters' } })}
                      isInvalid={!!errors.bio}
                      placeholder="Tell us about yourself..."
                    />
                    <Form.Control.Feedback type="invalid">{errors.bio?.message}</Form.Control.Feedback>
                  </Form.Group>
                  {profile?.role === 'Freelancer' && (
                    <Form.Group className="mb-3">
                      <Form.Label>Skills <small className="text-muted">(comma-separated)</small></Form.Label>
                      <Form.Control {...register('skills')} placeholder="React, Node.js, UI Design..." />
                    </Form.Group>
                  )}
                  <div className="d-flex gap-2">
                    <Button type="submit" variant="primary" disabled={saving}>
                      {saving && <Spinner size="sm" className="me-2" />}Save Changes
                    </Button>
                    <Button variant="outline-secondary" onClick={() => setEditing(false)}>Cancel</Button>
                  </div>
                </Form>
              </Card.Body>
            </Card>
          ) : (
            <>
              <Card className="mb-4">
                <Card.Header className="bg-white fw-bold">About</Card.Header>
                <Card.Body>
                  {profile?.bio
                    ? <p className="text-muted">{profile.bio}</p>
                    : <p className="text-muted fst-italic">No bio added yet.</p>}
                  {profile?.role === 'Freelancer' && profile?.skills && (
                    <div className="mt-3">
                      <h6 className="fw-bold">Skills</h6>
                      <div className="d-flex flex-wrap gap-2">
                        {profile.skills.split(',').map(s => (
                          <Badge key={s} bg="light" text="dark" className="border">{s.trim()}</Badge>
                        ))}
                      </div>
                    </div>
                  )}
                </Card.Body>
              </Card>

              <Card className="mb-4">
                <Card.Header className="bg-white fw-bold d-flex justify-content-between align-items-center">
                  <span>Reviews Received</span>
                  {ratingSummary?.totalRatings > 0 && (
                    <span className="small fw-normal text-muted">
                      <span className="text-warning">★</span> {ratingSummary.averageScore?.toFixed(1)} average · {ratingSummary.totalRatings} review{ratingSummary.totalRatings !== 1 ? 's' : ''}
                    </span>
                  )}
                </Card.Header>
                <Card.Body>
                  {ratingsLoading ? (
                    <div className="text-center py-3"><Spinner size="sm" /></div>
                  ) : reviewsReceived.length === 0 ? (
                    <p className="text-muted fst-italic mb-0">No reviews received yet.</p>
                  ) : (
                    reviewsReceived.map(r => <ReviewCard key={r.id} review={r} direction="received" />)
                  )}
                </Card.Body>
              </Card>

              {isOwnProfile && (
                <Card className="mb-4">
                  <Card.Header className="bg-white fw-bold">Reviews You've Given</Card.Header>
                  <Card.Body>
                    {ratingsLoading ? (
                      <div className="text-center py-3"><Spinner size="sm" /></div>
                    ) : reviewsGiven.length === 0 ? (
                      <p className="text-muted fst-italic mb-0">You haven't left any reviews yet.</p>
                    ) : (
                      reviewsGiven.map(r => <ReviewCard key={r.id} review={r} direction="given" />)
                    )}
                  </Card.Body>
                </Card>
              )}
            </>
          )}
        </Col>
      </Row>
    </Container>
  );
};

export default UserProfile;
