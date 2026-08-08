import { useState } from 'react';

import { Card, Form, Button, Alert, Spinner } from 'react-bootstrap';
import { Link } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { authService } from '../login/Service';

const ForgotPasswordPage = () => {
  const [loading, setLoading] = useState(false);
  const [sent, setSent] = useState(false);
  const [serverError, setServerError] = useState('');
  const { register, handleSubmit, formState: { errors } } = useForm();

  const onSubmit = async (data) => {
    setLoading(true);
    setServerError('');
    try {
      await authService.forgotPassword({
        registeredEmail: data.registeredEmail,
        deliveryEmail: data.deliveryEmail,
      });
      setSent(true);
    } catch (err) {
      setServerError(err.response?.data?.message || 'Failed to send reset link.');
    } finally { setLoading(false); }
  };

  return (
    <div className="auth-wrapper">
      <div style={{ maxWidth: 460, width: '100%' }}>
        <div className="text-center mb-4">
          <h2 className="fw-bold text-white"><span style={{ color: '#e94560' }}>Hire</span>Flow</h2>
        </div>
        <Card className="auth-card shadow-lg">
          <Card.Body className="p-4">
            <h5 className="fw-bold mb-4">Forgot Password</h5>
            {sent ? (
              <Alert variant="success">✅ A password reset link has been sent. Check the inbox you provided.</Alert>
            ) : (
              <Form onSubmit={handleSubmit(onSubmit)}>
                {serverError && <Alert variant="danger" className="py-2">{serverError}</Alert>}
                <Form.Group className="mb-3">
                  <Form.Label>Registered Email</Form.Label>
                  <Form.Control
                    type="email"
                    placeholder="the email you signed up with"
                    {...register('registeredEmail', {
                      required: 'Required',
                      pattern: { value: /^\S+@\S+\.\S+$/, message: 'Invalid email' },
                    })}
                    isInvalid={!!errors.registeredEmail}
                  />
                  <Form.Control.Feedback type="invalid">{errors.registeredEmail?.message}</Form.Control.Feedback>
                </Form.Group>
                <Form.Group className="mb-4">
                  <Form.Label>Send Reset Link To</Form.Label>
                  <Form.Control
                    type="email"
                    placeholder="an email you can actually access"
                    {...register('deliveryEmail', {
                      required: 'Required',
                      pattern: { value: /^\S+@\S+\.\S+$/, message: 'Invalid email' },
                    })}
                    isInvalid={!!errors.deliveryEmail}
                  />
                  <Form.Control.Feedback type="invalid">{errors.deliveryEmail?.message}</Form.Control.Feedback>
                </Form.Group>
                <Button type="submit" variant="primary" className="w-100" disabled={loading}>
                  {loading && <Spinner size="sm" className="me-2" />}Send Reset Link
                </Button>
              </Form>
            )}
            <div className="text-center mt-3">
              <Link to="/login" className="small text-muted">← Back to Login</Link>
            </div>
          </Card.Body>
        </Card>
      </div>
    </div>
  );
};

export default ForgotPasswordPage;
