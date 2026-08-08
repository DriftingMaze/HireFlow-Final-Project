import React, { useEffect, useState, useCallback } from 'react';
import {
  Container, Row, Col, Card, Badge, Button, Form, InputGroup, Spinner, Collapse
} from 'react-bootstrap';
import { useNavigate } from 'react-router-dom';
import { projectService } from './Service';
import { useAuth } from '../../context/AuthContext';
import { toastError, toastInfo } from '../../utils/toast';

const EMPTY_FILTERS = { keyword: '', skill: '', minBudget: '', maxBudget: '' };

const ProjectsPage = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [projects, setProjects] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showFilters, setShowFilters] = useState(false);
  const [filters, setFilters] = useState(EMPTY_FILTERS);

  const runSearch = useCallback((activeFilters) => {
    setLoading(true);
    const params = { status: 'Open' };
    if (activeFilters.keyword) params.keyword = activeFilters.keyword;
    if (activeFilters.skill) params.skill = activeFilters.skill;
    if (activeFilters.minBudget) params.minBudget = activeFilters.minBudget;
    if (activeFilters.maxBudget) params.maxBudget = activeFilters.maxBudget;

    projectService.search(params)
      .then(r => setProjects(r.data))
      .catch(() => toastError('Failed to load projects'))
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    runSearch(EMPTY_FILTERS);

  }, []);

  const handleFilterChange = (field, value) => {
    setFilters(prev => ({ ...prev, [field]: value }));
  };

  const handleApplyFilters = (e) => {
    e.preventDefault();
    runSearch(filters);
  };

  const handleClearFilters = () => {
    setFilters(EMPTY_FILTERS);
    runSearch(EMPTY_FILTERS);
  };

  const handleViewDetails = (id) => {
    if (!user) {
      toastInfo('Please login to view full project details');
      navigate('/login');
      return;
    }
    navigate(`/projects/${id}`);
  };

  return (
    <Container className="py-5">
      <div className="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-3">
        <div>
          <h2 className="fw-bold mb-1">Browse Projects</h2>
          <p className="text-muted mb-0">{projects.length} opportunities</p>
        </div>
        <div className="d-flex gap-2">
          <InputGroup style={{ maxWidth: 320 }}>
            <InputGroup.Text><i className="bi bi-search" /></InputGroup.Text>
            <Form.Control
              placeholder="Search projects..."
              value={filters.keyword}
              onChange={e => handleFilterChange('keyword', e.target.value)}
              onKeyDown={e => e.key === 'Enter' && runSearch(filters)}
            />
          </InputGroup>
          <Button variant="outline-secondary" onClick={() => setShowFilters(v => !v)}>
            <i className="bi bi-sliders me-1" /> Filters
          </Button>
        </div>
      </div>

      <Collapse in={showFilters}>
        <div>
          <Card className="mb-4 border-0 shadow-sm">
            <Card.Body>
              <Form onSubmit={handleApplyFilters}>
                <Row className="g-3 align-items-end">
                  <Col md={4}>
                    <Form.Label className="small text-muted">Skill / keyword</Form.Label>
                    <Form.Control
                      placeholder="e.g. React, copywriting"
                      value={filters.skill}
                      onChange={e => handleFilterChange('skill', e.target.value)}
                    />
                  </Col>
                  <Col md={2}>
                    <Form.Label className="small text-muted">Min budget (₹)</Form.Label>
                    <Form.Control
                      type="number" min="0"
                      value={filters.minBudget}
                      onChange={e => handleFilterChange('minBudget', e.target.value)}
                    />
                  </Col>
                  <Col md={2}>
                    <Form.Label className="small text-muted">Max budget (₹)</Form.Label>
                    <Form.Control
                      type="number" min="0"
                      value={filters.maxBudget}
                      onChange={e => handleFilterChange('maxBudget', e.target.value)}
                    />
                  </Col>
                  <Col md={4} className="d-flex gap-2">
                    <Button type="submit" variant="primary" className="flex-grow-1">Apply</Button>
                    <Button type="button" variant="outline-secondary" onClick={handleClearFilters}>Clear</Button>
                  </Col>
                </Row>
              </Form>
            </Card.Body>
          </Card>
        </div>
      </Collapse>

      {loading ? (
        <div className="text-center py-5"><Spinner animation="border" variant="primary" /></div>
      ) : projects.length === 0 ? (
        <div className="text-center py-5 text-muted">
          <i className="bi bi-folder2-open fs-1 d-block mb-3" />
          No projects found. Try adjusting your filters.
        </div>
      ) : (
        <Row>
          {projects.map(p => (
            <Col key={p.id} md={4} lg={4} className="mb-4">
              <Card className="h-100 project-card">
                <Card.Body className="d-flex flex-column">
                  <div className="d-flex justify-content-between mb-2">
                    <Badge bg={p.status === 'Open' ? 'success' : p.status === 'Completed' ? 'secondary' : 'info'}>
                      {p.status}
                    </Badge>
                    <small className="text-muted">{new Date(p.createdAt).toLocaleDateString()}</small>
                  </div>
                  <Card.Title className="fw-bold">{p.title}</Card.Title>
                  <Card.Text className="text-muted small flex-grow-1" style={{ overflowWrap: 'anywhere', wordBreak: 'break-word' }}>
                    {p.description?.length > 120 ? `${p.description.slice(0, 120)}...` : p.description}
                  </Card.Text>
                  <div className="mt-3">
                    {p.milestones?.length > 0 && (
                      <small className="text-muted d-block mb-2">
                        <i className="bi bi-list-check me-1" />
                        {p.milestones.length} milestone{p.milestones.length > 1 ? 's' : ''}
                      </small>
                    )}
                    <div className="d-flex justify-content-between align-items-center">
                      <span className="fw-bold text-primary fs-5">₹{p.budget?.toLocaleString()}</span>
                      <Button
                        size="sm"
                        variant="outline-primary"
                        onClick={() => handleViewDetails(p.id)}
                      >
                        View Details
                      </Button>
                    </div>
                    <small className="text-muted d-block mt-2">
                      <i className="bi bi-person me-1" />
                      Posted by {p.clientName}
                    </small>
                  </div>
                </Card.Body>
              </Card>
            </Col>
          ))}
        </Row>
      )}
    </Container>
  );
};

export default ProjectsPage;
