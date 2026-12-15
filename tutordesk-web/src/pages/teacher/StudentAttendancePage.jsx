import { useEffect, useState } from 'react';
import { apiRequest } from '../../api';

export default function StudentAttendancePage() {
  const [batches, setBatches] = useState([]);
  const [batchId, setBatchId] = useState('');
  const [date, setDate] = useState(new Date().toISOString().slice(0, 10));
  const [students, setStudents] = useState([]);
  const [statuses, setStatuses] = useState({});
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    apiRequest('/api/batches')
      .then((list) => {
        setBatches(list);
        if (list.length > 0) setBatchId(String(list[0].id));
      })
      .catch((e) => setError(e.message));
  }, []);

  useEffect(() => {
    if (!batchId) return;
    setError('');
    Promise.all([
      apiRequest(`/api/batches/${batchId}/students`),
      apiRequest(`/api/attendance/students?batchId=${batchId}&date=${date}`),
    ])
      .then(([stList, attList]) => {
        setStudents(stList);
        const map = {};
        stList.forEach((s) => { map[s.id] = 'PRESENT'; });
        attList.forEach((a) => { map[a.studentId] = a.status; });
        setStatuses(map);
      })
      .catch((e) => setError(e.message));
  }, [batchId, date]);

  async function handleSave(e) {
    e.preventDefault();
    setError('');
    setMsg('');
    try {
      const items = students.map((s) => ({
        studentId: s.id,
        status: statuses[s.id] || 'PRESENT',
      }));
      await apiRequest('/api/attendance/students', {
        method: 'POST',
        body: JSON.stringify({ batchId: Number(batchId), attendanceDate: date, items }),
      });
      setMsg(`Saved student attendance for ${date}.`);
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">Student Attendance</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {msg && <div className="alert alert-success">{msg}</div>}

      <div className="card">
        <div className="form-grid" style={{ marginBottom: '16px' }}>
          <div className="form-group">
            <label>Select Batch</label>
            <select value={batchId} onChange={(e) => setBatchId(e.target.value)}>
              {batches.map((b) => (
                <option key={b.id} value={b.id}>{b.name}</option>
              ))}
            </select>
          </div>
          <div className="form-group">
            <label>Date (Today or Yesterday)</label>
            <input type="date" value={date} onChange={(e) => setDate(e.target.value)} />
          </div>
        </div>

        <form onSubmit={handleSave}>
          <div className="table-wrap" style={{ marginBottom: '16px' }}>
            <table>
              <thead>
                <tr>
                  <th>Student</th>
                  <th>Class</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {students.map((s) => (
                  <tr key={s.id}>
                    <td><strong>{s.fullName}</strong></td>
                    <td>Class {s.classLevel}</td>
                    <td>
                      <select
                        value={statuses[s.id] || 'PRESENT'}
                        onChange={(e) => setStatuses({ ...statuses, [s.id]: e.target.value })}
                      >
                        <option value="PRESENT">PRESENT</option>
                        <option value="LATE">LATE</option>
                        <option value="ABSENT">ABSENT</option>
                      </select>
                    </td>
                  </tr>
                ))}
                {students.length === 0 && <tr><td colSpan="3">No students enrolled in this batch.</td></tr>}
              </tbody>
            </table>
          </div>
          {students.length > 0 && <button className="btn btn-success">Save Attendance</button>}
        </form>
      </div>
    </div>
  );
}
