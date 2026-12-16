import { useEffect, useState } from 'react';
import { apiRequest } from '../../api';
import { useHierarchy } from '../../context/HierarchyContext';

export default function ManagerDashboardPage() {
  const { config } = useHierarchy();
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
        <h1 className="page-title">{config.level2} Dashboard — {stats.branchName}</h1>
      </div>

      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-label">Active {config.memberPlural}</div>
          <div className="stat-value">{stats.activeStudents}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Active {config.level3}s</div>
          <div className="stat-value">{stats.activeTeachers}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Active {config.groupPlural}</div>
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
          <div className="stat-label">Pending {config.level3} Payroll</div>
          <div className="stat-value">{stats.pendingSalariesCount}</div>
        </div>
      </div>

      <div className="card">
        <h2>{config.unit} Operations & Verification</h2>
        <p>
          Complete your assigned tasks and verify {config.level3} submissions under <strong>Task Checklists</strong>,
          manage {config.memberPlural.toLowerCase()} and {config.level3.toLowerCase()}s, organize{' '}
          {config.groupPlural.toLowerCase()}, mark attendance, and submit your monthly {config.unit.toLowerCase()} share
          to the {config.level1}.
        </p>
      </div>
    </div>
  );
}
