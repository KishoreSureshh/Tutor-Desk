import { useEffect, useState } from 'react';
import { apiRequest } from '../../api';

export default function TeacherSalaryPage() {
  const [month, setMonth] = useState(new Date().toISOString().slice(0, 7));
  const [salaries, setSalaries] = useState([]);
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  async function load() {
    try {
      setSalaries(await apiRequest('/api/salaries'));
    } catch (e) {
      setError(e.message);
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function handleGenerate(e) {
    e.preventDefault();
    setError('');
    setMsg('');
    try {
      await apiRequest('/api/salaries/generate', {
        method: 'POST',
        body: JSON.stringify({ month }),
      });
      setMsg(`Calculated salaries for ${month}.`);
      load();
    } catch (e) {
      setError(e.message);
    }
  }

  async function handlePay(id) {
    setError('');
    setMsg('');
    try {
      await apiRequest(`/api/salaries/${id}/pay`, { method: 'PATCH' });
      setMsg('Salary marked as paid.');
      load();
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">Teacher Salaries</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {msg && <div className="alert alert-success">{msg}</div>}

      <div className="card">
        <h2>Generate Monthly Payroll</h2>
        <form className="form-grid" onSubmit={handleGenerate}>
          <div className="form-group">
            <label>Salary Month</label>
            <input type="month" value={month} onChange={(e) => setMonth(e.target.value)} required />
          </div>
          <button className="btn btn-primary">Calculate Salaries</button>
        </form>
      </div>

      <div className="card">
        <h2>Salary Records</h2>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Month</th>
                <th>Teacher</th>
                <th>Type</th>
                <th>Days Present</th>
                <th>Net Amount</th>
                <th>Status</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {salaries.map((s) => (
                <tr key={s.id}>
                  <td>{s.salaryMonth}</td>
                  <td><strong>{s.teacherName}</strong></td>
                  <td>{s.salaryType}</td>
                  <td>{s.daysPresent}</td>
                  <td>₹{s.netAmount}</td>
                  <td>
                    <span className={`badge ${s.status === 'PAID' ? 'badge-green' : 'badge-yellow'}`}>{s.status}</span>
                  </td>
                  <td>
                    {s.status === 'PENDING' ? (
                      <button className="btn btn-success btn-sm" onClick={() => handlePay(s.id)}>Mark Paid</button>
                    ) : 'Paid'}
                  </td>
                </tr>
              ))}
              {salaries.length === 0 && <tr><td colSpan="7">No salary records yet.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
