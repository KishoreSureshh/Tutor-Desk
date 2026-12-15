import { useEffect, useState } from 'react';
import { apiRequest } from '../../api';

export default function MyTimetablePage() {
  const [slots, setSlots] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    apiRequest('/api/timetables/my').then(setSlots).catch((e) => setError(e.message));
  }, []);

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">My Weekly Timetable</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <div className="card">
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Day</th>
                <th>Time</th>
                <th>Batch</th>
                <th>Subject</th>
                <th>Class</th>
              </tr>
            </thead>
            <tbody>
              {slots.map((s) => (
                <tr key={s.id}>
                  <td><span className="badge badge-blue">{s.dayOfWeek}</span></td>
                  <td>{s.startTime} - {s.endTime}</td>
                  <td><strong>{s.batchName}</strong></td>
                  <td>{s.subjectName}</td>
                  <td>Class {s.classLevel}</td>
                </tr>
              ))}
              {slots.length === 0 && <tr><td colSpan="5">No timetable slots assigned yet.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
