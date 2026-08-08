import { useState } from 'react';

import { Card, Form, Button, Alert, Spinner, InputGroup } from 'react-bootstrap';
import { Link, useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { useAuth } from '../../context/AuthContext';
import { ROLES } from '../../utils/constants';
import { toastSuccess } from '../../utils/toast';

const RegisterPage = () => {
  const { register: registerUser } = useAuth();
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirm, setShowConfirm] = useState(false);
  const { register, handleSubmit, watch, formState: { errors } } = useForm({ defaultValues: { role: 'Freelancer' } });
  const password = watch('password');

  const onSubmit = async (data) => {
    setLoading(true);
    setError('');
    try {
      const { confirmPassword, ...payload } = data;
      const user = await registerUser(payload);
      toastSuccess('Account created successfully!');
      if (user.role === ROLES.CLIENT) navigate('/client/dashboard');
      else navigate('/freelancer/dashboard');
    } catch (err) {
      setError(err.response?.data?.message || 'Registration failed. Please try again.');
    } finally { setLoading(false); }
  };

  return (
    <div className="auth-wrapper">
      <div style={{ maxWidth: 500, width: '100%' }}>
        <div className="text-center mb-4">
          <h2 className="fw-bold text-white">
            <span style={{ color: '#e94560' }}>Hire</span>Flow
          </h2>
          <p className="text-muted">Create your free account</p>
        </div>
        <Card className="auth-card shadow-lg">
          <Card.Body className="p-4">
            <h5 className="fw-bold mb-4">Register</h5>
            {error && <Alert variant="danger" className="py-2">{error}</Alert>}
            <Form onSubmit={handleSubmit(onSubmit)}>
              <Form.Group className="mb-3">
                <Form.Label>Full Name</Form.Label>
                <Form.Control
                  placeholder="John Doe"
                  {...register('fullName', { required: 'Full name is required', minLength: { value: 3, message: 'Min 3 characters' } })}
                  isInvalid={!!errors.fullName}
                />
                <Form.Control.Feedback type="invalid">{errors.fullName?.message}</Form.Control.Feedback>
              </Form.Group>
              <Form.Group className="mb-3">
                <Form.Label>Email Address</Form.Label>
                <Form.Control
                  type="email" placeholder="you@example.com"
                  {...register('email', { required: 'Required', pattern: { value: /^\S+@\S+\.\S+$/, message: 'Invalid email' } })}
                  isInvalid={!!errors.email}
                />
                <Form.Control.Feedback type="invalid">{errors.email?.message}</Form.Control.Feedback>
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
                <Form.Label>I want to...</Form.Label>
                <div className="d-flex gap-4">
                  <Form.Check type="radio" id="role-freelancer" label="🧑‍💻 Find Work (Freelancer)" value="Freelancer" {...register('role')} />
                  <Form.Check type="radio" id="role-client"     label="💼 Hire Talent (Client)"    value="Client"     {...register('role')} />
                </div>
              </Form.Group>
              <Form.Group className="mb-3">
                <Form.Label>Password</Form.Label>
                <InputGroup>
                  <Form.Control
                    type={showPassword ? 'text' : 'password'}
                    placeholder="Min. 6 characters, 1 uppercase, 1 number, 1 special character"
                    {...register('password', {
                      required: 'Required',
                      minLength: { value: 6, message: 'Min 6 characters' },
                      pattern: {
                        value: /^(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z0-9]).+$/,
                        message: 'Must include an uppercase letter, a number, and a special character',
                      },
                    })}
                    isInvalid={!!errors.password}
                  />
                  <Button variant="outline-secondary" type="button" onClick={() => setShowPassword(v => !v)} tabIndex={-1}>
                    <i className={`bi ${showPassword ? 'bi-eye' : 'bi-eye-slash'}`} />
                  </Button>
                  <Form.Control.Feedback type="invalid">{errors.password?.message}</Form.Control.Feedback>
                </InputGroup>
              </Form.Group>
              <Form.Group className="mb-4">
                <Form.Label>Confirm Password</Form.Label>
                <InputGroup>
                  <Form.Control
                    type={showConfirm ? 'text' : 'password'}
                    placeholder="Re-enter password"
                    {...register('confirmPassword', { required: 'Required', validate: v => v === password || 'Passwords do not match' })}
                    isInvalid={!!errors.confirmPassword}
                  />
                  <Button variant="outline-secondary" type="button" onClick={() => setShowConfirm(v => !v)} tabIndex={-1}>
                    <i className={`bi ${showConfirm ? 'bi-eye' : 'bi-eye-slash'}`} />
                  </Button>
                  <Form.Control.Feedback type="invalid">{errors.confirmPassword?.message}</Form.Control.Feedback>
                </InputGroup>
              </Form.Group>
              <Button type="submit" variant="primary" className="w-100 mb-3" disabled={loading}>
                {loading && <Spinner size="sm" className="me-2" />}Create Account
              </Button>
            </Form>
            <div className="text-center">
              <small className="text-muted">Already have an account? <Link to="/login">Login here</Link></small>
            </div>
          </Card.Body>
        </Card>
      </div>
    </div>
  );
};

export default RegisterPage;
