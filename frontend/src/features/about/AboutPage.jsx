import { Container, Row, Col, Card } from 'react-bootstrap';

const AboutPage = () => (
  <>
    <div className="py-5 text-white text-center" style={{ background: 'linear-gradient(135deg,#1a1a2e,#0f3460)' }}>
      <Container>
        <h1 className="fw-bold mb-3">About <span style={{ color: '#e94560' }}>HireFlow</span></h1>
        <p className="lead text-muted">Built to simplify freelancing — for everyone.</p>
      </Container>
    </div>

    <Container className="py-5">
      <Row className="align-items-center mb-5">
        <Col md={6}>
          <h2 className="fw-bold mb-3">Our Mission</h2>
          <p className="text-muted">
            HireFlow was built to bridge the gap between talented freelancers and businesses that need their skills. We believe every freelancer deserves fair pay, and every client deserves reliable delivery — secured through transparent milestone-based payments.
          </p>
          <p className="text-muted">
            Our platform ensures that no payment is released until the client is satisfied, creating accountability and trust on both sides of every transaction.
          </p>
        </Col>
        <Col md={6} className="text-center">
          <div style={{ fontSize: 120 }}>🤝</div>
        </Col>
      </Row>

      <Row className="mb-5">
        {[
          { icon: '🔒', title: 'Secure Payments', desc: 'All payments go through Razorpay with server-side verification. Funds are released only when you approve.' },
          { icon: '🏆', title: 'Quality First', desc: 'Milestone-based delivery keeps freelancers and clients accountable at every stage of a project.' },
          { icon: '⚡', title: 'Fast Matching', desc: 'Post a project and start receiving proposals within hours from skilled professionals.' },
          { icon: '🛡️', title: 'Admin Oversight', desc: 'Our admin team monitors the platform and resolves disputes so you\'re never left in the dark.' },
        ].map((v) => (
          <Col key={v.title} md={3} className="mb-4">
            <Card className="h-100 text-center p-3">
              <div style={{ fontSize: 48 }}>{v.icon}</div>
              <h5 className="fw-bold mt-2">{v.title}</h5>
              <p className="text-muted small">{v.desc}</p>
            </Card>
          </Col>
        ))}
      </Row>

      <div className="text-center py-5 bg-light rounded-3">
        <h3 className="fw-bold mb-2">Our Numbers</h3>
        <Row className="mt-4 justify-content-center">
          {[['1,200+', 'Projects'], ['800+', 'Freelancers'], ['500+', 'Clients'], ['₹50L+', 'Paid Out']].map(([n, l]) => (
            <Col key={l} xs={6} md={3} className="mb-3">
              <div className="fw-bold fs-2 text-primary">{n}</div>
              <div className="text-muted">{l}</div>
            </Col>
          ))}
        </Row>
      </div>
    </Container>
  </>
);

export default AboutPage;
