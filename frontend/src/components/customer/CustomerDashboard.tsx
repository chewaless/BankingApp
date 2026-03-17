import React, { useState, useEffect } from 'react';
import { Container, Row, Col, Card, Button } from 'react-bootstrap';
import { useAuth } from '../../context/AuthContext';
import { useNavigate } from 'react-router-dom';
import accountService from '../../services/accountService';
import { Account } from '../../types/account.types';
import './CustomerDashboard.css';

const CustomerDashboard: React.FC = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [accounts, setAccounts] = useState<Account[]>([]);
  const [loading, setLoading] = useState(true);
  const [totalBalance, setTotalBalance] = useState(0);

  // Mock data since we don't have database connection
  useEffect(() => {
    // Simulate fetching accounts with dummy data
    const mockAccounts: Account[] = [
      {
        accountId: 1,
        customerId: 1,
        accountNumber: 'ACC1000000001',
        accountType: 'SAVINGS',
        balance: 5000.00,
        currency: 'USD',
        status: 'ACTIVE',
        minimumBalance: 500.00,
        interestRate: 2.5,
        openDate: '2024-01-01',
        createdAt: '2024-01-01T10:00:00',
        updatedAt: '2024-01-01T10:00:00'
      },
      {
        accountId: 2,
        customerId: 1,
        accountNumber: 'ACC1000000002',
        accountType: 'CHECKING',
        balance: 2500.00,
        currency: 'USD',
        status: 'ACTIVE',
        minimumBalance: 0.00,
        interestRate: 0.0,
        openDate: '2024-01-01',
        createdAt: '2024-01-01T10:00:00',
        updatedAt: '2024-01-01T10:00:00'
      }
    ];

    setAccounts(mockAccounts);
    const total = mockAccounts.reduce((sum, acc) => sum + acc.balance, 0);
    setTotalBalance(total);
    setLoading(false);
  }, []);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const formatCurrency = (amount: number): string => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD'
    }).format(amount);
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
    <div className="customer-dashboard">
      {/* Header */}
      <nav className="navbar navbar-expand-lg navbar-dark bg-primary">
        <Container>
          <span className="navbar-brand">Banking Application</span>
          <div className="d-flex align-items-center">
            <span className="text-white me-3">Welcome, {user?.firstName}!</span>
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
            <h2 className="mb-4">Customer Dashboard</h2>
          </Col>
        </Row>

        {/* Summary Cards */}
        <Row className="mb-4">
          <Col md={4}>
            <Card className="shadow-sm">
              <Card.Body>
                <Card.Title className="text-muted">Total Balance</Card.Title>
                <h3 className="text-primary">{formatCurrency(totalBalance)}</h3>
              </Card.Body>
            </Card>
          </Col>
          <Col md={4}>
            <Card className="shadow-sm">
              <Card.Body>
                <Card.Title className="text-muted">Active Accounts</Card.Title>
                <h3 className="text-success">{accounts.length}</h3>
              </Card.Body>
            </Card>
          </Col>
          <Col md={4}>
            <Card className="shadow-sm">
              <Card.Body>
                <Card.Title className="text-muted">Account Status</Card.Title>
                <h3 className="text-info">Verified</h3>
              </Card.Body>
            </Card>
          </Col>
        </Row>

        {/* Quick Actions */}
        <Row className="mb-4">
          <Col md={12}>
            <Card className="shadow-sm">
              <Card.Body>
                <Card.Title>Quick Actions</Card.Title>
                <div className="d-flex gap-2 flex-wrap">
                  <Button variant="primary" onClick={() => navigate('/customer/transfer')}>
                    Transfer Funds
                  </Button>
                  <Button variant="success" onClick={() => navigate('/customer/deposit')}>
                    Deposit
                  </Button>
                  <Button variant="warning" onClick={() => navigate('/customer/withdraw')}>
                    Withdraw
                  </Button>
                  <Button variant="info" onClick={() => navigate('/customer/transactions')}>
                    View Transactions
                  </Button>
                </div>
              </Card.Body>
            </Card>
          </Col>
        </Row>

        {/* Accounts List */}
        <Row>
          <Col md={12}>
            <Card className="shadow-sm">
              <Card.Body>
                <Card.Title>My Accounts</Card.Title>
                {accounts.length === 0 ? (
                  <p className="text-muted">No accounts found.</p>
                ) : (
                  <div className="table-responsive">
                    <table className="table table-hover">
                      <thead>
                        <tr>
                          <th>Account Number</th>
                          <th>Account Type</th>
                          <th>Balance</th>
                          <th>Status</th>
                          <th>Actions</th>
                        </tr>
                      </thead>
                      <tbody>
                        {accounts.map((account) => (
                          <tr key={account.accountId}>
                            <td>{account.accountNumber}</td>
                            <td>
                              <span className="badge bg-info">{account.accountType}</span>
                            </td>
                            <td className="fw-bold">{formatCurrency(account.balance)}</td>
                            <td>
                              <span className={`badge ${account.status === 'ACTIVE' ? 'bg-success' : 'bg-secondary'}`}>
                                {account.status}
                              </span>
                            </td>
                            <td>
                              <Button 
                                variant="outline-primary" 
                                size="sm"
                                onClick={() => navigate(`/customer/account/${account.accountId}`)}
                              >
                                View Details
                              </Button>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </Card.Body>
            </Card>
          </Col>
        </Row>
      </Container>
    </div>
  );
};

export default CustomerDashboard;
