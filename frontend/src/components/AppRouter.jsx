import { Routes, Route } from 'react-router-dom';
import ProtectedRoute from './common/ProtectedRoute';
import AppNavbar from './layout/Navbar';
import Footer from './layout/Footer';

import HomePage from '../features/home/HomePage';
import AboutPage from '../features/about/AboutPage';
import ContactPage from '../features/contact/ContactPage';
import ProjectsPage from '../features/projects/ProjectsPage';
import ProjectDetail from '../features/project-detail/ProjectDetail';
import UserProfile from '../features/user-profile/UserProfile';

import LoginPage from '../features/login/LoginPage';
import RegisterPage from '../features/register/RegisterPage';
import ForgotPasswordPage from '../features/forgot-password/ForgotPasswordPage';
import ResetPasswordPage from '../features/reset-password/ResetPasswordPage';

import ClientDashboard from '../features/client-dashboard/ClientDashboard';
import ClientProjects from '../features/client-projects/ClientProjects';
import CreateProject from '../features/create-project/CreateProject';
import ClientProjectDetail from '../features/client-project-detail/ClientProjectDetail';

import FreelancerDashboard from '../features/freelancer-dashboard/FreelancerDashboard';
import FreelancerApplications from '../features/freelancer-applications/FreelancerApplications';
import FreelancerProjectDetail from '../features/freelancer-project-detail/FreelancerProjectDetail';

import AdminDashboard from '../features/admin-dashboard/AdminDashboard';
import AdminUsers from '../features/admin-users/AdminUsers';
import AdminProjects from '../features/admin-projects/AdminProjects';
import AdminDisputes from '../features/admin-disputes/AdminDisputes';

const PageLayout = ({ children }) => (
  <div className="page-wrapper">
    <AppNavbar />
    <div className="page-content">{children}</div>
    <Footer />
  </div>
);

const BareLayout = ({ children }) => (
  <div className="page-wrapper">
    <AppNavbar />
    {children}
    <Footer />
  </div>
);

export const AppRouter = () => (
  <Routes>
    <Route path="/"         element={<PageLayout><HomePage /></PageLayout>} />
    <Route path="/about"    element={<PageLayout><AboutPage /></PageLayout>} />
    <Route path="/contact"  element={<PageLayout><ContactPage /></PageLayout>} />
    <Route path="/projects" element={<PageLayout><ProjectsPage /></PageLayout>} />
    <Route path="/projects/:id" element={<PageLayout><ProjectDetail /></PageLayout>} />
    <Route path="/users/:id"    element={<PageLayout><UserProfile /></PageLayout>} />

    <Route path="/login"           element={<BareLayout><LoginPage /></BareLayout>} />
    <Route path="/register"        element={<BareLayout><RegisterPage /></BareLayout>} />
    <Route path="/forgot-password" element={<BareLayout><ForgotPasswordPage /></BareLayout>} />
    <Route path="/reset-password" element={<BareLayout><ResetPasswordPage /></BareLayout>} />

    <Route path="/profile" element={
      <ProtectedRoute>
        <PageLayout><UserProfile /></PageLayout>
      </ProtectedRoute>
    } />

    <Route path="/client/dashboard" element={
      <ProtectedRoute roles={['Client']}>
        <BareLayout><ClientDashboard /></BareLayout>
      </ProtectedRoute>
    } />
    <Route path="/client/projects" element={
      <ProtectedRoute roles={['Client']}>
        <BareLayout><ClientProjects /></BareLayout>
      </ProtectedRoute>
    } />
    <Route path="/client/projects/create" element={
      <ProtectedRoute roles={['Client']}>
        <BareLayout><CreateProject /></BareLayout>
      </ProtectedRoute>
    } />
    <Route path="/client/projects/:id" element={
      <ProtectedRoute roles={['Client']}>
        <BareLayout><ClientProjectDetail /></BareLayout>
      </ProtectedRoute>
    } />
    <Route path="/client/projects/:id/edit" element={
      <ProtectedRoute roles={['Client']}>
        <BareLayout><CreateProject /></BareLayout>
      </ProtectedRoute>
    } />

    <Route path="/freelancer/dashboard" element={
      <ProtectedRoute roles={['Freelancer']}>
        <BareLayout><FreelancerDashboard /></BareLayout>
      </ProtectedRoute>
    } />
    <Route path="/freelancer/applications" element={
      <ProtectedRoute roles={['Freelancer']}>
        <BareLayout><FreelancerApplications /></BareLayout>
      </ProtectedRoute>
    } />
    <Route path="/freelancer/projects/:id" element={
      <ProtectedRoute roles={['Freelancer']}>
        <BareLayout><FreelancerProjectDetail /></BareLayout>
      </ProtectedRoute>
    } />

    <Route path="/admin/dashboard" element={
      <ProtectedRoute roles={['Admin']}>
        <BareLayout><AdminDashboard /></BareLayout>
      </ProtectedRoute>
    } />
    <Route path="/admin/users" element={
      <ProtectedRoute roles={['Admin']}>
        <BareLayout><AdminUsers /></BareLayout>
      </ProtectedRoute>
    } />
    <Route path="/admin/projects" element={
      <ProtectedRoute roles={['Admin']}>
        <BareLayout><AdminProjects /></BareLayout>
      </ProtectedRoute>
    } />
    <Route path="/admin/disputes" element={
      <ProtectedRoute roles={['Admin']}>
        <BareLayout><AdminDisputes /></BareLayout>
      </ProtectedRoute>
    } />

    <Route path="/unauthorized" element={
      <PageLayout>
        <div className="text-center py-5">
          <h2>🚫 Unauthorized</h2>
          <p className="text-muted">You don't have permission to view this page.</p>
        </div>
      </PageLayout>
    } />
    <Route path="*" element={
      <PageLayout>
        <div className="text-center py-5">
          <h2>404 — Page Not Found</h2>
          <p className="text-muted">The page you're looking for doesn't exist.</p>
        </div>
      </PageLayout>
    } />
  </Routes>
);
