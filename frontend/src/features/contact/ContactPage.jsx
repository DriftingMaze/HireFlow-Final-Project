import { useState } from 'react';

import { Container, Row, Col, Card, Form, Button, Alert, Spinner } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { contactService } from './Service';
import { toastError } from '../../utils/toast';

const ContactPage = () => {
  const { register, handleSubmit, reset, formState: { errors } } = useForm();
  const [submitted, setSubmitted] = useState(false);
  const [sending, setSending] = useState(false);

  const onSubmit = async (data) => {
    setSending(true);
    try {
      await contactService.send(data);
      setSubmitted(true);
      reset();
      setTimeout(() => setSubmitted(false), 5000);
    } catch (err) {
      toastError(err.response?.data?.message || 'Failed to send your message. Please try again.');
    } finally {
      setSending(false);
    }
  };

  return (
    <>
      <div className="py-5 text-white text-center" style={{ background: 'linear-gradient(135deg,#1a1a2e,#0f3460)' }}>
        <Container>
          <h1 className="fw-bold">Contact <span style={{ color: '#e94560' }}>Us</span></h1>
          <p className="lead text-muted">We'd love to hear from you. Reach out anytime.</p>
        </Container>
      </div>

      <Container className="py-5">
        <Row>
          <Col md={5} className="mb-4">
            <h4 className="fw-bold mb-4">Get in Touch</h4>
            {[
              { icon: 'bi-envelope-fill', label: 'Email', val: 'hireflow.project@gmail.com', color: '#0d6efd' },
              { icon: 'bi-telephone-fill', label: 'Phone', val: '+91 98765 43210', color: '#198754' },
              { icon: 'bi-geo-alt-fill', label: 'Address', val: 'Mumbai, Maharashtra, India', color: '#e94560' },
              { icon: 'bi-clock-fill', label: 'Support Hours', val: 'Mon–Fri, 9am–6pm IST', color: '#ffc107' },
            ].map((c) => (
              <div key={c.label} className="d-flex align-items-start mb-4">
                <div
                  className="rounded-circle d-flex align-items-center justify-content-center me-3 flex-shrink-0"
                  style={{ width: 44, height: 44, background: `${c.color}20` }}
                >
                  <i className={`bi ${c.icon}`} style={{ color: c.color }} />
                </div>
                <div>
                  <div className="fw-bold small text-muted">{c.label}</div>
                  <div>{c.val}</div>
                </div>
              </div>
            ))}
          </Col>

          <Col md={7}>
            <Card className="p-4">
              <h5 className="fw-bold mb-4">Send a Message</h5>
              {submitted && <Alert variant="success">Thank you! We'll get back to you shortly.</Alert>}
              <Form onSubmit={handleSubmit(onSubmit)}>
                <Form.Group className="mb-3">
                  <Form.Label>Full Name</Form.Label>
                  <Form.Control
                    {...register('fullName', { required: 'Required', minLength: { value: 3, message: 'Min 3 characters' } })}
                    isInvalid={!!errors.fullName}
                    placeholder="John Doe"
                  />
                  <Form.Control.Feedback type="invalid">{errors.fullName?.message}</Form.Control.Feedback>
                </Form.Group>
                <Form.Group className="mb-3">
                  <Form.Label>Email</Form.Label>
                  <Form.Control
                    type="email"
                    {...register('email', {
                      required: 'Required',
                      pattern: { value: /^\S+@\S+\.\S+$/, message: 'Invalid email' },
                    })}
                    isInvalid={!!errors.email}
                    placeholder="john@example.com"
                  />
                  <Form.Control.Feedback type="invalid">{errors.email?.message}</Form.Control.Feedback>
                </Form.Group>
                <Form.Group className="mb-3">
                  <Form.Label>Subject</Form.Label>
                  <Form.Control
                    {...register('subject', { required: 'Required', minLength: { value: 5, message: 'Min 5 characters' } })}
                    isInvalid={!!errors.subject}
                    placeholder="How can we help?"
                  />
                  <Form.Control.Feedback type="invalid">{errors.subject?.message}</Form.Control.Feedback>
                </Form.Group>
                <Form.Group className="mb-4">
                  <Form.Label>Message</Form.Label>
                  <Form.Control
                    as="textarea"
                    rows={5}
                    {...register('message', { required: 'Required', minLength: { value: 20, message: 'At least 20 characters' } })}
                    isInvalid={!!errors.message}
                    placeholder="Describe your query..."
                  />
                  <Form.Control.Feedback type="invalid">{errors.message?.message}</Form.Control.Feedback>
                </Form.Group>
                <Button type="submit" variant="primary" className="w-100" disabled={sending}>
                  {sending ? <Spinner size="sm" className="me-2" /> : <i className="bi bi-send me-2" />}
                  Send Message
                </Button>
              </Form>
            </Card>
          </Col>
        </Row>
      </Container>
    </>
  );
};

export default ContactPage;
