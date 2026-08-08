import { useEffect, useState } from 'react';

import { Container, Row, Col, Button, Card, Badge } from 'react-bootstrap';
import { Link, useNavigate } from 'react-router-dom';
import { projectService } from '../projects/Service';
import { useAuth } from '../../context/AuthContext';

const HomePage = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [projects, setProjects] = useState([]);

  useEffect(() => {
    projectService.getAll({ status: 'Open' })
      .then(r => setProjects(r.data.slice(0, 6)))
      .catch(() => {});
  }, []);

  const handleCTA = () => {
    if (user) navigate('/profile');
    else navigate('/register');
  };

  return (
    <>
      <section className="hero-section text-center">
        <Container>
          <h1 className="display-4 fw-bold mb-3">
            Find the Perfect <span className="accent">Freelancer</span><br />or Land Your Next Gig
          </h1>
          <p className="lead mb-5" style={{ color: '#adb5bd', maxWidth: 600, margin: '0 auto 2rem' }}>
            HireFlow connects talented professionals with clients who need work done. Post a project, apply to gigs, and get paid — all in one place.
          </p>
          <div className="d-flex justify-content-center gap-3 flex-wrap">
            <Button variant="danger" size="lg" className="px-5" onClick={handleCTA}>
              {user ? 'View My Profile' : 'Get Started Free'}
            </Button>
            <Button as={Link} to="/projects" variant="outline-light" size="lg" className="px-5">
              Browse Projects
            </Button>
          </div>
          <Row className="mt-5 text-center">
            {[['1,200+','Projects Posted'],['800+','Freelancers'],['₹50L+','Paid Out'],['500+','Clients']].map(([n,l]) => (
              <Col key={l} xs={6} md={3} className="mb-3">
                <div className="fw-bold fs-3 text-white">{n}</div>
                <div style={{ color: '#adb5bd', fontSize: 14 }}>{l}</div>
              </Col>
            ))}
          </Row>
        </Container>
      </section>

      <section className="py-5 bg-white">
        <Container>
          <h2 className="text-center fw-bold mb-5">How HireFlow Works</h2>
          <Row>
            {[
              { icon: 'bi-file-earmark-plus', title: 'Post a Project',   desc: 'Clients post projects with a budget and milestones. It takes just 2 minutes.', color: '#0d6efd' },
              { icon: 'bi-people',            title: 'Get Proposals',    desc: 'Freelancers browse and apply with custom proposals. Review and choose the best.', color: '#198754' },
              { icon: 'bi-shield-check',      title: 'Secure Payment',   desc: 'Fund milestones via Razorpay. Money releases only when you approve the work.', color: '#e94560' },
              { icon: 'bi-list-check',        title: 'Track Progress',   desc: 'Follow each milestone from funded to delivered to released, right through to project completion.', color: '#ffc107' },
            ].map(s => (
              <Col key={s.title} md={3} className="text-center mb-4">
                <div className="rounded-circle d-inline-flex align-items-center justify-content-center mb-3"
                  style={{ width: 70, height: 70, background: `${s.color}20` }}>
                  <i className={`bi ${s.icon}`} style={{ fontSize: 28, color: s.color }} />
                </div>
                <h5 className="fw-bold">{s.title}</h5>
                <p className="text-muted small">{s.desc}</p>
              </Col>
            ))}
          </Row>
        </Container>
      </section>

      <section className="py-5 bg-light">
        <Container>
          <div className="d-flex justify-content-between align-items-center mb-4">
            <h2 className="fw-bold mb-0">Latest Open Projects</h2>
            <Button as={Link} to="/projects" variant="outline-primary">View All</Button>
          </div>
          <Row>
            {projects.length === 0 ? (
              <Col className="text-center text-muted py-5">
                <i className="bi bi-folder2-open fs-1 mb-3 d-block" />No projects yet.
              </Col>
            ) : projects.map(p => (
              <Col key={p.id} md={4} className="mb-4">
                <Card className="h-100 project-card">
                  <Card.Body>
                    <Badge bg="success" className="mb-2">Open</Badge>
                    <Card.Title className="fw-bold">{p.title}</Card.Title>
                    <Card.Text className="text-muted small">{p.description?.slice(0, 100)}...</Card.Text>
                    <div className="d-flex justify-content-between align-items-center mt-3">
                      <span className="fw-bold text-primary">₹{p.budget?.toLocaleString()}</span>
                      <Button as={Link} to={`/projects/${p.id}`} size="sm" variant="outline-primary">View Details</Button>
                    </div>
                  </Card.Body>
                </Card>
              </Col>
            ))}
          </Row>
        </Container>
      </section>

      <section className="py-5 text-center" style={{ background: 'linear-gradient(135deg,#1a1a2e,#0f3460)', color: 'white' }}>
        <Container>
          <h2 className="fw-bold mb-3">Ready to Get Started?</h2>
          <p className="text-muted mb-4">Join hundreds of clients and freelancers already using HireFlow.</p>
          <Button variant="danger" size="lg" className="px-5" onClick={handleCTA}>
            {user ? 'Go to My Profile' : 'Create Free Account'}
          </Button>
        </Container>
      </section>
    </>
  );
};

export default HomePage;
