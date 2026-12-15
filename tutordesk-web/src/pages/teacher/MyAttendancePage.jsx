import { useEffect, useState } from 'react';
import { apiRequest } from '../../api';

export default function MyAttendancePage() {
  const [attendance, setAttendance] = useState([]);
  const [salaries, setSalaries] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([apiRequest('/api/attendance/teachers/my'), apiRequest('/api/salaries/my')])
      .then(([attList, salList]) => {
        setAttendance(attList);
        setSalaries(salList);
      })
      .catch((e) => setError(e.message));
  }, []);

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">My Attendance & Salary History</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <div className="card">
        <h2>My Attendance (Read-Only)</h2>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Date</th>
                <th>Status</th>
                <th>Marked By</th>
              </tr>
            </thead>
            <tbody>
              {attendance.map((a) => (
                <tr key={a.id}>
                  <td>{a.attendanceDate}</td>
                  <td>
                    <span className={`badge ${a.status === 'PRESENT' ? 'badge-green' : a.status === 'HALF_DAY' ? 'badge-yellow' : 'badge-red'}`}>
                      {a.status}
                    </span>
                  </td>
                  <td>{a.markedByName}</td>
                </tr>
              ))}
              {attendance.length === 0 && <tr><td colSpan="3">No attendance records yet.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>

      <div className="card">
        <h2>My Salary Slips</h2>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Month</th>
                <th>Days Present</th>
                <th>Net Amount</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {salaries.map((s) => (
                <tr key={s.id}>
                  <td>{s.salaryMonth}</td>
                  <td>{s.daysPresent}</td>
                  <td>₹{s.netAmount}</td>
                  <td>
                    <span className={`badge ${s.status === 'PAID' ? 'badge-green' : 'badge-yellow'}`}>{s.status}</span>
                  </td>
                </tr>
              ))}
              {salaries.length === 0 && <tr><td colSpan="4">No salary slips generated yet.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
