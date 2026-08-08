import { useEffect, useState } from 'react';

import { Row, Col, Card, Spinner, Button, Badge, Table } from 'react-bootstrap';
import { Link } from 'react-router-dom';
import DashboardLayout from '../../components/layout/DashboardLayout';
import { adminService } from './Service';
import { toastError } from '../../utils/toast';

const AdminDashboard = () => {
  const [users, setUsers] = useState([]);
  const [projects, setProjects] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([adminService.getUsers(), adminService.getAllProjects()])
      .then(([uRes, pRes]) => { setUsers(uRes.data); setProjects(pRes.data); })
      .catch(() => toastError('Failed to load'))
      .finally(() => setLoading(false));
  }, []);

  const stats = {
    total: users.length,
    clients: users.filter(u => u.role === 'Client').length,
    freelancers: users.filter(u => u.role === 'Freelancer').length,
    blocked: users.filter(u => u.isBlocked).length,
    openProjects: projects.filter(p => p.status === 'Open').length,
    assignedProjects: projects.filter(p => p.status === 'Assigned').length,
    disputes: projects.flatMap(p => p.milestones || []).filter(m => m.status === 'Disputed').length,
  };

  return (
    <DashboardLayout>
      <div className="mb-4">
        <h4 className="fw-bold mb-0">Admin Dashboard</h4>
        <p className="text-muted">Platform overview and management</p>
      </div>

      <Row className="mb-4">
        {[
          { label: 'Total Users', value: stats.total, icon: 'bi-people', color: '#0d6efd' },
          { label: 'Clients', value: stats.clients, icon: 'bi-briefcase', color: '#198754' },
          { label: 'Freelancers', value: stats.freelancers, icon: 'bi-code-slash', color: '#ffc107' },
          { label: 'Blocked', value: stats.blocked, icon: 'bi-slash-circle', color: '#dc3545' },
          { label: 'Open Projects', value: stats.openProjects, icon: 'bi-folder', color: '#0dcaf0' },
          { label: 'In Progress', value: stats.assignedProjects, icon: 'bi-arrow-repeat', color: '#6610f2' },
          { label: 'Disputes', value: stats.disputes, icon: 'bi-exclamation-triangle', color: '#fd7e14' },
        ].map(s => (
          <Col key={s.label} xs={6} md={3} className="mb-3">
            <Card className="stat-card" style={{ borderLeftColor: s.color }}>
              <Card.Body className="d-flex align-items-center">
                <div className="rounded-circle d-flex align-items-center justify-content-center me-3" style={{ width: 44, height: 44, background: `${s.color}20` }}>
                  <i className={`bi ${s.icon}`} style={{ color: s.color, fontSize: 18 }} />
                </div>
                <div>
                  <div className="fw-bold fs-5">{s.value}</div>
                  <div className="text-muted small">{s.label}</div>
                </div>
              </Card.Body>
            </Card>
          </Col>
        ))}
      </Row>

      {loading ? <div className="text-center py-4"><Spinner /></div> : (
        <Row>
          <Col md={6}>
            <Card className="mb-4">
              <Card.Header className="bg-white d-flex justify-content-between align-items-center">
                <span className="fw-bold">Recent Users</span>
                <Button as={Link} to="/admin/users" size="sm" variant="outline-primary">View All</Button>
              </Card.Header>
              <div className="table-responsive">
                <Table hover className="mb-0 small">
                  <thead className="table-light"><tr><th>Name</th><th>Role</th><th>Status</th></tr></thead>
                  <tbody>
                    {users.slice(0, 6).map(u => (
                      <tr key={u.id}>
                        <td>{u.fullName}</td>
                        <td><Badge bg={u.role === 'Client' ? 'primary' : u.role === 'Freelancer' ? 'success' : 'danger'}>{u.role}</Badge></td>
                        <td><Badge bg={u.isBlocked ? 'danger' : 'success'}>{u.isBlocked ? 'Blocked' : 'Active'}</Badge></td>
                      </tr>
                    ))}
                  </tbody>
                </Table>
              </div>
            </Card>
          </Col>
          <Col md={6}>
            <Card>
              <Card.Header className="bg-white d-flex justify-content-between align-items-center">
                <span className="fw-bold">Recent Projects</span>
                <Button as={Link} to="/admin/projects" size="sm" variant="outline-primary">View All</Button>
              </Card.Header>
              <div className="table-responsive">
                <Table hover className="mb-0 small">
                  <thead className="table-light"><tr><th>Title</th><th>Budget</th><th>Status</th></tr></thead>
                  <tbody>
                    {projects.slice(0, 6).map(p => (
                      <tr key={p.id}>
                        <td>{p.title?.slice(0, 25)}...</td>
                        <td>₹{p.budget?.toLocaleString()}</td>
                        <td><Badge bg={p.status === 'Open' ? 'success' : p.status === 'Assigned' ? 'warning' : 'info'}>{p.status}</Badge></td>
                      </tr>
                    ))}
                  </tbody>
                </Table>
              </div>
            </Card>
          </Col>
        </Row>
      )}
    </DashboardLayout>
  );
};

export default AdminDashboard;
