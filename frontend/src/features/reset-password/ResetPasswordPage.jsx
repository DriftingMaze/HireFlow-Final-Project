import { useState } from 'react';

import { Card, Form, Button, Alert, Spinner, InputGroup } from 'react-bootstrap';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { authService } from '../login/Service';

const ResetPasswordPage = () => {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const token = searchParams.get('token') || '';
  const email = searchParams.get('email') || '';

  const [loading, setLoading] = useState(false);
  const [done, setDone] = useState(false);
  const [serverError, setServerError] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirm, setShowConfirm] = useState(false);

  const { register, handleSubmit, watch, formState: { errors } } = useForm();
  const password = watch('newPassword');

  const onSubmit = async (data) => {
    setLoading(true);
    setServerError('');
    try {
      await authService.resetPassword({
        token,
        email,
        newPassword: data.newPassword,
      });
      setDone(true);
    } catch (err) {
      setServerError(err.response?.data?.message || 'Failed to reset password. The link may have expired.');
    } finally { setLoading(false); }
  };

  const missingParams = !token || !email;

  return (
    <div className="auth-wrapper">
      <div style={{ maxWidth: 460, width: '100%' }}>
        <div className="text-center mb-4">
          <h2 className="fw-bold text-white"><span style={{ color: '#e94560' }}>Hire</span>Flow</h2>
        </div>
        <Card className="auth-card shadow-lg">
          <Card.Body className="p-4">
            <h5 className="fw-bold mb-2">Reset Password</h5>

            {missingParams ? (
              <Alert variant="danger">
                This reset link is invalid or incomplete. Please request a new one from the{' '}
                <Link to="/forgot-password">Forgot Password</Link> page.
              </Alert>
            ) : done ? (
              <>
                <Alert variant="success">✅ Your password has been reset successfully.</Alert>
                <Button variant="primary" className="w-100" onClick={() => navigate('/login')}>
                  Go to Login
                </Button>
              </>
            ) : (
              <Form onSubmit={handleSubmit(onSubmit)}>
                {serverError && <Alert variant="danger" className="py-2">{serverError}</Alert>}
                <p className="text-muted small mb-3">Resetting password for <strong>{email}</strong></p>
                <Form.Group className="mb-3">
                  <Form.Label>New Password</Form.Label>
                  <InputGroup>
                    <Form.Control
                      type={showPassword ? 'text' : 'password'}
                      placeholder="Min. 6 characters, 1 uppercase, 1 number, 1 special character"
                      {...register('newPassword', {
                        required: 'Required',
                        minLength: { value: 6, message: 'Min 6 characters' },
                        pattern: {
                          value: /^(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z0-9]).+$/,
                          message: 'Must include an uppercase letter, a number, and a special character',
                        },
                      })}
                      isInvalid={!!errors.newPassword}
                    />
                    <Button variant="outline-secondary" type="button" onClick={() => setShowPassword(v => !v)} tabIndex={-1}>
                      <i className={`bi ${showPassword ? 'bi-eye' : 'bi-eye-slash'}`} />
                    </Button>
                    <Form.Control.Feedback type="invalid">{errors.newPassword?.message}</Form.Control.Feedback>
                  </InputGroup>
                </Form.Group>
                <Form.Group className="mb-4">
                  <Form.Label>Confirm New Password</Form.Label>
                  <InputGroup>
                    <Form.Control
                      type={showConfirm ? 'text' : 'password'}
                      placeholder="Re-enter new password"
                      {...register('confirmPassword', {
                        required: 'Required',
                        validate: v => v === password || 'Passwords do not match',
                      })}
                      isInvalid={!!errors.confirmPassword}
                    />
                    <Button variant="outline-secondary" type="button" onClick={() => setShowConfirm(v => !v)} tabIndex={-1}>
                      <i className={`bi ${showConfirm ? 'bi-eye' : 'bi-eye-slash'}`} />
                    </Button>
                    <Form.Control.Feedback type="invalid">{errors.confirmPassword?.message}</Form.Control.Feedback>
                  </InputGroup>
                </Form.Group>
                <Button type="submit" variant="primary" className="w-100" disabled={loading}>
                  {loading && <Spinner size="sm" className="me-2" />}Reset Password
                </Button>
              </Form>
            )}
          </Card.Body>
        </Card>
      </div>
    </div>
  );
};

export default ResetPasswordPage;
