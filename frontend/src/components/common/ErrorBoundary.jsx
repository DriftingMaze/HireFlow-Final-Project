import React from 'react';

class ErrorBoundary extends React.Component {
  constructor(props) {
    super(props);
    this.state = { hasError: false, error: null };
  }

  static getDerivedStateFromError(error) {
    return { hasError: true, error };
  }

  componentDidCatch(error, errorInfo) {

    console.error('Uncaught error rendering the app:', error, errorInfo);
  }

  handleReload = () => {
    window.location.reload();
  };

  handleGoHome = () => {
    this.setState({ hasError: false, error: null });
    window.location.href = '/';
  };

  render() {
    if (this.state.hasError) {
      return (
        <div className="d-flex align-items-center justify-content-center" style={{ minHeight: '100vh' }}>
          <div className="text-center px-3" style={{ maxWidth: 480 }}>
            <h2 className="fw-bold mb-2">⚠️ Something went wrong</h2>
            <p className="text-muted mb-4">
              This page hit an unexpected error. It's not you — please try reloading,
              and if the problem keeps happening, let us know what you were doing when it occurred.
            </p>
            <div className="d-flex gap-2 justify-content-center">
              <button className="btn btn-primary" onClick={this.handleReload}>Reload Page</button>
              <button className="btn btn-outline-secondary" onClick={this.handleGoHome}>Go to Homepage</button>
            </div>
            {import.meta.env.DEV && this.state.error && (
              <pre className="text-danger small text-start mt-4 p-2 bg-light border rounded" style={{ overflow: 'auto' }}>
                {this.state.error.toString()}
              </pre>
            )}
          </div>
        </div>
      );
    }

    return this.props.children;
  }
}

export default ErrorBoundary;
