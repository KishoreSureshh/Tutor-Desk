import { useEffect, useState } from 'react';
import { apiRequest } from '../../api';

export default function TeacherDashboardPage() {
  const [stats, setStats] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    apiRequest('/api/dashboard/teacher').then(setStats).catch((e) => setError(e.message));
  }, []);

  if (error) return <div className="alert alert-error">{error}</div>;
  if (!stats) return <p>Loading dashboard...</p>;

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">Welcome, {stats.teacherName}</h1>
      </div>

      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-label">Branch</div>
          <div className="stat-value" style={{ fontSize: '20px' }}>{stats.branchName}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Assigned Batches</div>
          <div className="stat-value">{stats.assignedBatches}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Upcoming Tests</div>
          <div className="stat-value">{stats.totalUpcomingTests}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Today's Classes</div>
          <div className="stat-value">{(stats.todaySchedule || []).length}</div>
        </div>
      </div>

      <div className="card">
        <h2>Today's Schedule</h2>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Time</th>
                <th>Batch</th>
                <th>Subject</th>
                <th>Class</th>
              </tr>
            </thead>
            <tbody>
              {(stats.todaySchedule || []).map((slot) => (
                <tr key={slot.id}>
                  <td>{slot.startTime} - {slot.endTime}</td>
                  <td><strong>{slot.batchName}</strong></td>
                  <td>{slot.subjectName}</td>
                  <td>Class {slot.classLevel}</td>
                </tr>
              ))}
              {(stats.todaySchedule || []).length === 0 && (
                <tr><td colSpan="4">No classes scheduled for today.</td></tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
