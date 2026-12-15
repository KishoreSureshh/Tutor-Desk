import { useEffect, useState } from 'react';
import { apiRequest } from '../../api';

export default function OwnerDashboardPage() {
  const [stats, setStats] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    apiRequest('/api/dashboard/owner').then(setStats).catch((e) => setError(e.message));
  }, []);

  if (error) return <div className="alert alert-error">{error}</div>;
  if (!stats) return <p>Loading dashboard...</p>;

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">Owner Dashboard</h1>
      </div>

      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-label">Active Branches</div>
          <div className="stat-value">{stats.activeBranches}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Active Managers</div>
          <div className="stat-value">{stats.activeManagers}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Total Students</div>
          <div className="stat-value">{stats.totalStudents}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Master Subjects</div>
          <div className="stat-value">{stats.totalSubjects}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Shares Pending Verification</div>
          <div className="stat-value">{stats.pendingVerificationShares}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Verified Share Revenue</div>
          <div className="stat-value">₹{Number(stats.verifiedSharesTotal || 0).toFixed(2)}</div>
        </div>
      </div>

      <div className="card">
        <h2>Quick Guide</h2>
        <p>
          Create tuition branches under <strong>Branches</strong>, provision branch heads in{' '}
          <strong>Managers</strong>, set up syllabus subjects in <strong>Subjects</strong>, and verify monthly
          branch payouts under <strong>Share Collection</strong>.
        </p>
      </div>
    </div>
  );
}
