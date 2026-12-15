import { useEffect, useState } from 'react';
import { apiRequest } from '../../api';

export default function ManagerDashboardPage() {
  const [stats, setStats] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    apiRequest('/api/dashboard/manager').then(setStats).catch((e) => setError(e.message));
  }, []);

  if (error) return <div className="alert alert-error">{error}</div>;
  if (!stats) return <p>Loading dashboard...</p>;

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">Manager Dashboard — {stats.branchName}</h1>
      </div>

      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-label">Active Students</div>
          <div className="stat-value">{stats.activeStudents}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Active Teachers</div>
          <div className="stat-value">{stats.activeTeachers}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Active Batches</div>
          <div className="stat-value">{stats.activeBatches}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Fees Collected (This Month)</div>
          <div className="stat-value">₹{Number(stats.currentMonthFeesCollected || 0).toFixed(2)}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Fees Pending (This Month)</div>
          <div className="stat-value">₹{Number(stats.currentMonthFeesPending || 0).toFixed(2)}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Pending Teacher Salaries</div>
          <div className="stat-value">{stats.pendingSalariesCount}</div>
        </div>
      </div>

      <div className="card">
        <h2>Branch Operations Checklist</h2>
        <p>
          Add students and teachers, organize batches with timetables, mark daily teacher attendance, collect
          student fees, pay teacher salaries, and submit your monthly branch revenue share to the Owner.
        </p>
      </div>
    </div>
  );
}
