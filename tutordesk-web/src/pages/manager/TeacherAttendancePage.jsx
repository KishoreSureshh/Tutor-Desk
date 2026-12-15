import { useEffect, useState } from 'react';
import { apiRequest } from '../../api';

export default function TeacherAttendancePage() {
  const [date, setDate] = useState(new Date().toISOString().slice(0, 10));
  const [teachers, setTeachers] = useState([]);
  const [statuses, setStatuses] = useState({});
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  async function load(selectedDate) {
    setError('');
    try {
      const [tList, attList] = await Promise.all([
        apiRequest('/api/teachers'),
        apiRequest(`/api/attendance/teachers?date=${selectedDate}`),
      ]);
      const activeTeachers = tList.filter((t) => t.active);
      setTeachers(activeTeachers);
      const map = {};
      activeTeachers.forEach((t) => { map[t.id] = 'PRESENT'; });
      attList.forEach((a) => { map[a.teacherId] = a.status; });
      setStatuses(map);
    } catch (e) {
      setError(e.message);
    }
  }

  useEffect(() => {
    load(date);
  }, [date]);

  async function handleSave(e) {
    e.preventDefault();
    setError('');
    setMsg('');
    try {
      const items = teachers.map((t) => ({
        teacherId: t.id,
        status: statuses[t.id] || 'PRESENT',
      }));
      await apiRequest('/api/attendance/teachers', {
        method: 'POST',
        body: JSON.stringify({ attendanceDate: date, items }),
      });
      setMsg(`Teacher attendance saved for ${date}.`);
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">Teacher Attendance</h1>
        <input type="date" value={date} onChange={(e) => setDate(e.target.value)} />
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {msg && <div className="alert alert-success">{msg}</div>}

      <div className="card">
        <form onSubmit={handleSave}>
          <div className="table-wrap" style={{ marginBottom: '16px' }}>
            <table>
              <thead>
                <tr>
                  <th>Teacher</th>
                  <th>Phone</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {teachers.map((t) => (
                  <tr key={t.id}>
                    <td><strong>{t.fullName}</strong></td>
                    <td>{t.phone}</td>
                    <td>
                      <select
                        value={statuses[t.id] || 'PRESENT'}
                        onChange={(e) => setStatuses({ ...statuses, [t.id]: e.target.value })}
                      >
                        <option value="PRESENT">PRESENT</option>
                        <option value="HALF_DAY">HALF_DAY</option>
                        <option value="ABSENT">ABSENT</option>
                      </select>
                    </td>
                  </tr>
                ))}
                {teachers.length === 0 && <tr><td colSpan="3">No active teachers found.</td></tr>}
              </tbody>
            </table>
          </div>
          {teachers.length > 0 && <button className="btn btn-success">Save Attendance</button>}
        </form>
      </div>
    </div>
  );
}
