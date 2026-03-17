import React, { useState, useEffect } from 'react';
import { Container, Row, Col, Card, Button, Table } from 'react-bootstrap';
import { useAuth } from '../../context/AuthContext';
import { useNavigate } from 'react-router-dom';
import './AdminDashboard.css';

interface DashboardStats {
  totalUsers: number;
  totalCustomers: number;
  totalAccounts: number;
  totalTransactions: number;
}

const AdminDashboard: React.FC = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [stats, setStats] = useState<DashboardStats>({
    totalUsers: 0,
    totalCustomers: 0,
    totalAccounts: 0,
    totalTransactions: 0
  });
  const [loading, setLoading] = useState(true);

  // Mock data since we don't have database connection
  useEffect(() => {
    // Simulate fetching stats with dummy data
    const mockStats: DashboardStats = {
      totalUsers: 25,
      totalCustomers: 20,
      totalAccounts: 35,
      totalTransactions: 150
    };

    setStats(mockStats);
    setLoading(false);
  }, []);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  if (loading) {
    return (
      <div className="d-flex justify-content-center align-items-center min-vh-100">
        <div className="spinner-border text-primary" role="status">
          <span className="visually-hidden">Loading...</span>
        </div>
      </div>
    );
  }

  return (
    <div className="admin-dashboard">
      {/* Header */}
      <nav className="navbar navbar-expand-lg navbar-dark bg-dark">
        <Container>
          <span className="navbar-brand">Banking Application - Admin</span>
          <div className="d-flex align-items-center">
            <span className="text-white me-3">Welcome, {user?.firstName} (Admin)!</span>
            <Button variant="outline-light" size="sm" onClick={handleLogout}>
              Logout
            </Button>
          </div>
        </Container>
      </nav>

      {/* Main Content */}
      <Container className="mt-4">
        <Row>
          <Col md={12}>
            <h2 className="mb-4">Admin Dashboard</h2>
          </Col>
        </Row>

        {/* Statistics Cards */}
        <Row className="mb-4">
          <Col md={3}>
            <Card className="shadow-sm text-center">
              <Card.Body>
                <Card.Title className="text-muted">Total Users</Card.Title>
                <h2 className="text-primary">{stats.totalUsers}</h2>
              </Card.Body>
            </Card>
          </Col>
          <Col md={3}>
            <Card className="shadow-sm text-center">
              <Card.Body>
                <Card.Title className="text-muted">Total Customers</Card.Title>
                <h2 className="text-success">{stats.totalCustomers}</h2>
              </Card.Body>
            </Card>
          </Col>
          <Col md={3}>
            <Card className="shadow-sm text-center">
              <Card.Body>
                <Card.Title className="text-muted">Total Accounts</Card.Title>
                <h2 className="text-info">{stats.totalAccounts}</h2>
              </Card.Body>
            </Card>
          </Col>
          <Col md={3}>
            <Card className="shadow-sm text-center">
              <Card.Body>
                <Card.Title className="text-muted">Total Transactions</Card.Title>
                <h2 className="text-warning">{stats.totalTransactions}</h2>
              </Card.Body>
            </Card>
          </Col>
        </Row>

        {/* Quick Actions */}
        <Row className="mb-4">
          <Col md={12}>
            <Card className="shadow-sm">
              <Card.Body>
                <Card.Title>Admin Actions</Card.Title>
                <div className="d-flex gap-2 flex-wrap">
                  <Button variant="primary" onClick={() => navigate('/admin/users')}>
                    Manage Users
                  </Button>
                  <Button variant="success" onClick={() => navigate('/admin/customers')}>
                    Manage Customers
                  </Button>
                  <Button variant="info" onClick={() => navigate('/admin/accounts')}>
                    View All Accounts
                  </Button>
                  <Button variant="warning" onClick={() => navigate('/admin/transactions')}>
                    View Transactions
                  </Button>
                  <Button variant="secondary" onClick={() => navigate('/admin/reports')}>
                    Generate Reports
                  </Button>
                </div>
              </Card.Body>
            </Card>
          </Col>
        </Row>

        {/* Recent Activities */}
        <Row>
          <Col md={12}>
            <Card className="shadow-sm">
              <Card.Body>
                <Card.Title>Recent Activities</Card.Title>
                <Table striped bordered hover responsive>
                  <thead>
                    <tr>
                      <th>#</th>
                      <th>Activity</th>
                      <th>User</th>
                      <th>Timestamp</th>
                      <th>Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr>
                      <td>1</td>
                      <td>New Customer Registration</td>
                      <td>jane.smith</td>
                      <td>2024-01-15 10:30:00</td>
                      <td><span className="badge bg-success">Completed</span></td>
                    </tr>
                    <tr>
                      <td>2</td>
                      <td>Account Created</td>
                      <td>john.doe</td>
                      <td>2024-01-15 09:15:00</td>
                      <td><span className="badge bg-success">Completed</span></td>
                    </tr>
                    <tr>
                      <td>3</td>
                      <td>Fund Transfer</td>
                      <td>john.doe</td>
                      <td>2024-01-15 08:45:00</td>
                      <td><span className="badge bg-success">Completed</span></td>
                    </tr>
                    <tr>
                      <td>4</td>
                      <td>Customer Verification</td>
                      <td>admin</td>
                      <td>2024-01-14 16:20:00</td>
                      <td><span className="badge bg-success">Verified</span></td>
                    </tr>
                    <tr>
                      <td>5</td>
                      <td>Account Status Update</td>
                      <td>admin</td>
                      <td>2024-01-14 14:10:00</td>
                      <td><span className="badge bg-info">Updated</span></td>
                    </tr>
                  </tbody>
                </Table>
              </Card.Body>
            </Card>
          </Col>
        </Row>
      </Container>
    </div>
  );
};

export default AdminDashboard;
