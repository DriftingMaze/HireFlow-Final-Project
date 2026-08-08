import { useEffect, useState } from 'react';

import { Row, Col, Card, Button, Badge, Spinner } from 'react-bootstrap';
import { Link } from 'react-router-dom';
import DashboardLayout from '../../components/layout/DashboardLayout';
import { projectService } from '../projects/Service';
import { useAuth } from '../../context/AuthContext';
import { toastError } from '../../utils/toast';

const ClientDashboard = () => {
  const { user } = useAuth();
  const [projects, setProjects] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    projectService.getMyProjects()
      .then(r => setProjects(r.data))
      .catch(() => toastError('Failed to load projects'))
      .finally(() => setLoading(false));
  }, []);

  const stats = {
    total:     projects.length,
    open:      projects.filter(p => p.status === 'Open').length,
    assigned:  projects.filter(p => p.status === 'Assigned').length,
    completed: projects.filter(p => p.status === 'Completed').length,
  };

  return (
    <DashboardLayout>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <div>
          <h4 className="fw-bold mb-0">Welcome back, {user?.fullName}! 👋</h4>
          <p className="text-muted mb-0">Here's your project overview</p>
        </div>
        <Button as={Link} to="/client/projects/create" variant="primary">
          <i className="bi bi-plus-circle me-2" />Post a Project
        </Button>
      </div>

      <Row className="mb-4">
        {[
          { label: 'Total Projects', value: stats.total,     icon: 'bi-folder',      color: '#0d6efd' },
          { label: 'Open',           value: stats.open,      icon: 'bi-circle',       color: '#198754' },
          { label: 'In Progress',    value: stats.assigned,  icon: 'bi-arrow-repeat', color: '#ffc107' },
          { label: 'Completed',      value: stats.completed, icon: 'bi-check-circle', color: '#0dcaf0' },
        ].map(s => (
          <Col key={s.label} xs={6} md={3} className="mb-3">
            <Card className="stat-card" style={{ borderLeftColor: s.color }}>
              <Card.Body className="d-flex align-items-center">
                <div className="rounded-circle d-flex align-items-center justify-content-center me-3"
                  style={{ width: 48, height: 48, background: `${s.color}20` }}>
                  <i className={`bi ${s.icon}`} style={{ color: s.color, fontSize: 20 }} />
                </div>
                <div>
                  <div className="fw-bold fs-4">{s.value}</div>
                  <div className="text-muted small">{s.label}</div>
                </div>
              </Card.Body>
            </Card>
          </Col>
        ))}
      </Row>

      <Card>
        <Card.Header className="bg-white fw-bold">My Projects</Card.Header>
        <Card.Body className="p-0">
          {loading ? (
            <div className="text-center py-4"><Spinner animation="border" variant="primary" /></div>
          ) : projects.length === 0 ? (
            <div className="text-center py-5 text-muted">
              <i className="bi bi-folder-plus fs-1 d-block mb-2" />
              No projects yet. <Link to="/client/projects/create">Post your first project!</Link>
            </div>
          ) : (
            <div className="table-responsive">
              <table className="table table-hover mb-0">
                <thead className="table-light">
                  <tr><th>Title</th><th>Budget</th><th>Status</th><th>Milestones</th><th>Created</th><th>Actions</th></tr>
                </thead>
                <tbody>
                  {projects.slice(0, 8).map(p => (
                    <tr key={p.id}>
                      <td className="fw-semibold">{p.title}</td>
                      <td>₹{p.budget?.toLocaleString()}</td>
                      <td>
                        <Badge bg={p.status === 'Open' ? 'success' : p.status === 'Assigned' ? 'warning' : p.status === 'Completed' ? 'info' : 'secondary'}>
                          {p.status}
                        </Badge>
                      </td>
                      <td>{p.milestones?.length || 0}</td>
                      <td>{new Date(p.createdAt).toLocaleDateString()}</td>
                      <td><Button as={Link} to={`/client/projects/${p.id}`} size="sm" variant="outline-primary">Manage</Button></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </Card.Body>
      </Card>
    </DashboardLayout>
  );
};

export default ClientDashboard;
