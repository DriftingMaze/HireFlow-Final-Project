import { useEffect, useState } from 'react';

import { Row, Col, Card, Button, Badge, Spinner } from 'react-bootstrap';
import { Link } from 'react-router-dom';
import DashboardLayout from '../../components/layout/DashboardLayout';
import { projectService } from '../projects/Service';
import { applicationService } from '../freelancer-applications/Service';
import { useAuth } from '../../context/AuthContext';
import { toastError } from '../../utils/toast';

const dueDateInfo = (dueDateStr, status) => {
  if (['Released','Approved','Disputed'].includes(status)) return null;
  const due = new Date(dueDateStr);
  const today = new Date();
  today.setHours(0,0,0,0); due.setHours(0,0,0,0);
  const diff = Math.round((due - today) / (1000*60*60*24));
  if (diff < 0) return { type: 'overdue', days: Math.abs(diff) };
  if (diff <= 5) return { type: 'upcoming', days: diff };
  return null;
};

const FreelancerDashboard = () => {
  const { user } = useAuth();
  const [applications, setApplications] = useState([]);
  const [assigned, setAssigned] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      applicationService.getMyApplications(),
      projectService.getAssigned(),
    ]).then(([aRes, pRes]) => {
      setApplications(aRes.data);
      setAssigned(pRes.data);
    }).catch(() => toastError('Failed to load'))
      .finally(() => setLoading(false));
  }, []);

  const allMilestones = assigned.flatMap(p =>
    (p.milestones || []).map(m => ({ ...m, projectTitle: p.title, projectId: p.id }))
  );
  const upcomingOrOverdue = allMilestones
    .map(m => ({ ...m, info: dueDateInfo(m.dueDate, m.status) }))
    .filter(m => m.info !== null)
    .sort((a, b) => new Date(a.dueDate) - new Date(b.dueDate));

  const stats = {
    applications: applications.length,
    assigned: assigned.length,
    funded: allMilestones.filter(m => m.status === 'Funded').length,
    released: allMilestones.filter(m => m.status === 'Released').length,
  };

  return (
    <DashboardLayout>
      <div className="mb-4">
        <h4 className="fw-bold mb-0">Welcome, {user?.fullName}! 👋</h4>
        <p className="text-muted mb-0">Here's your freelance overview</p>
      </div>

      <Row className="mb-4">
        {[
          { label: 'Applications',      value: stats.applications, icon: 'bi-send',          color: '#0d6efd' },
          { label: 'Assigned Projects', value: stats.assigned,     icon: 'bi-briefcase',     color: '#198754' },
          { label: 'Funded Milestones', value: stats.funded,       icon: 'bi-currency-rupee',color: '#ffc107' },
          { label: 'Completed',         value: stats.released,     icon: 'bi-check-circle',  color: '#0dcaf0' },
        ].map(stat => (
          <Col key={stat.label} xs={6} md={3} className="mb-3">
            <Card className="stat-card" style={{ borderLeftColor: stat.color }}>
              <Card.Body className="d-flex align-items-center">
                <div className="rounded-circle d-flex align-items-center justify-content-center me-3"
                  style={{ width: 48, height: 48, background: `${stat.color}20` }}>
                  <i className={`bi ${stat.icon}`} style={{ color: stat.color, fontSize: 20 }} />
                </div>
                <div>
                  <div className="fw-bold fs-4">{stat.value}</div>
                  <div className="text-muted small">{stat.label}</div>
                </div>
              </Card.Body>
            </Card>
          </Col>
        ))}
      </Row>

      {loading ? <div className="text-center py-5"><Spinner animation="border" variant="primary" /></div> : (
        <Row>
          <Col md={6} className="mb-4">
            <Card>
              <Card.Header className="bg-white fw-bold d-flex align-items-center gap-2">
                <i className="bi bi-clock text-warning" />Deadline Alerts
              </Card.Header>
              <Card.Body className="p-0">
                {upcomingOrOverdue.length === 0 ? (
                  <div className="text-center py-4 text-muted">
                    <i className="bi bi-check-circle text-success fs-3 d-block mb-2" />
                    No upcoming deadlines!
                  </div>
                ) : upcomingOrOverdue.map(m => (
                  <div key={m.id} className="d-flex justify-content-between align-items-center p-3 border-bottom">
                    <div>
                      <div className="fw-semibold small">{m.title}</div>
                      <div className="text-muted" style={{ fontSize: 12 }}>{m.projectTitle}</div>
                      <div className="text-muted" style={{ fontSize: 12 }}>
                        Due: {new Date(m.dueDate).toLocaleDateString()}
                      </div>
                    </div>
                    <div>
                      {m.info.type === 'overdue' ? (
                        <Badge bg="danger">{m.info.days}d overdue</Badge>
                      ) : (
                        <Badge bg={m.info.days === 0 ? 'danger' : 'warning'} text={m.info.days === 0 ? undefined : 'dark'}>
                          {m.info.days === 0 ? 'Due today' : `${m.info.days}d left`}
                        </Badge>
                      )}
                    </div>
                  </div>
                ))}
              </Card.Body>
            </Card>
          </Col>

          <Col md={6} className="mb-4">
            <Card>
              <Card.Header className="bg-white fw-bold">Assigned Projects</Card.Header>
              <Card.Body className="p-0">
                {assigned.length === 0 ? (
                  <div className="text-center py-4 text-muted">
                    <p className="mb-2">No assigned projects yet.</p>
                    <Button as={Link} to="/projects" size="sm" variant="outline-primary">Browse Projects</Button>
                  </div>
                ) : assigned.map(p => (
                  <div key={p.id} className="d-flex justify-content-between align-items-center p-3 border-bottom">
                    <div>
                      <div className="fw-semibold">{p.title}</div>
                      <small className="text-muted">{p.milestones?.length || 0} milestones</small>
                    </div>
                    <Button as={Link} to={`/freelancer/projects/${p.id}`} size="sm" variant="outline-primary">View</Button>
                  </div>
                ))}
              </Card.Body>
            </Card>
          </Col>

          <Col md={12}>
            <Card>
              <Card.Header className="bg-white d-flex justify-content-between align-items-center">
                <span className="fw-bold">Recent Applications</span>
                <Button as={Link} to="/freelancer/applications" size="sm" variant="outline-primary">View All</Button>
              </Card.Header>
              <Card.Body className="p-0">
                {applications.length === 0 ? (
                  <div className="text-center py-4 text-muted">No applications yet.</div>
                ) : applications.slice(0, 4).map(a => (
                  <div key={a.id} className="d-flex justify-content-between align-items-center p-3 border-bottom">
                    <div>
                      <div className="fw-semibold">{a.projectTitle}</div>
                      <small className="text-muted">{new Date(a.appliedAt).toLocaleDateString()}</small>
                    </div>
                    <Badge bg={a.status === 'Selected' ? 'success' : a.status === 'Rejected' ? 'danger' : 'secondary'}>
                      {a.status || 'Pending'}
                    </Badge>
                  </div>
                ))}
              </Card.Body>
            </Card>
          </Col>
        </Row>
      )}
    </DashboardLayout>
  );
};

export default FreelancerDashboard;
