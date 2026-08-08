import { useState } from 'react';

import { Card, Form, Button, Alert, Spinner, InputGroup } from 'react-bootstrap';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { useAuth } from '../../context/AuthContext';
import { ROLES } from '../../utils/constants';
import { toastSuccess } from '../../utils/toast';

const LoginPage = () => {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const { register, handleSubmit, formState: { errors } } = useForm();
  const from = location.state?.from?.pathname;

  const onSubmit = async (data) => {
    setLoading(true);
    setError('');
    try {
      const user = await login(data);
      toastSuccess(`Welcome back, ${user.fullName}!`);
      if (from) { navigate(from, { replace: true }); return; }
      if (user.role === ROLES.ADMIN) navigate('/admin/dashboard');
      else if (user.role === ROLES.CLIENT) navigate('/client/dashboard');
      else navigate('/freelancer/dashboard');
    } catch (err) {
      setError(err.response?.data?.message || 'Invalid email or password.');
    } finally { setLoading(false); }
  };

  return (
    <div className="auth-wrapper">
      <div style={{ maxWidth: 480, width: '100%' }}>
        <div className="text-center mb-4">
          <h2 className="fw-bold text-white">
            <span style={{ color: '#e94560' }}>Hire</span>Flow
          </h2>
          <p className="text-muted">Sign in to your account</p>
        </div>
        <Card className="auth-card shadow-lg">
          <Card.Body className="p-4">
            <h5 className="fw-bold mb-4">Login</h5>
            {error && <Alert variant="danger" className="py-2">{error}</Alert>}
            <Form onSubmit={handleSubmit(onSubmit)}>
              <Form.Group className="mb-3">
                <Form.Label>Email Address</Form.Label>
                <Form.Control
                  type="email"
                  placeholder="you@example.com"
                  {...register('email', {
                    required: 'Email is required',
                    pattern: { value: /^\S+@\S+\.\S+$/, message: 'Invalid email' },
                  })}
                  isInvalid={!!errors.email}
                />
                <Form.Control.Feedback type="invalid">{errors.email?.message}</Form.Control.Feedback>
              </Form.Group>
              <Form.Group className="mb-3">
                <div className="d-flex justify-content-between">
                  <Form.Label>Password</Form.Label>
                  <Link to="/forgot-password" className="small text-primary">Forgot password?</Link>
                </div>
                <InputGroup>
                  <Form.Control
                    type={showPassword ? 'text' : 'password'}
                    placeholder="••••••••"
                    {...register('password', { required: 'Password is required' })}
                    isInvalid={!!errors.password}
                  />
                  <Button variant="outline-secondary" type="button" onClick={() => setShowPassword(v => !v)} tabIndex={-1}>
                    <i className={`bi ${showPassword ? 'bi-eye' : 'bi-eye-slash'}`} />
                  </Button>
                  <Form.Control.Feedback type="invalid">{errors.password?.message}</Form.Control.Feedback>
                </InputGroup>
              </Form.Group>
              <Button type="submit" variant="primary" className="w-100 mb-3" disabled={loading}>
                {loading && <Spinner size="sm" className="me-2" />}Login
              </Button>
            </Form>
            <div className="text-center">
              <small className="text-muted">
                Don't have an account? <Link to="/register">Register here</Link>
              </small>
            </div>
          </Card.Body>
        </Card>
      </div>
    </div>
  );
};

export default LoginPage;
