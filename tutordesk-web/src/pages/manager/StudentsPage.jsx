import { useEffect, useState } from 'react';
import { apiRequest } from '../../api';

export default function StudentsPage() {
  const [students, setStudents] = useState([]);
  const [fullName, setFullName] = useState('');
  const [classLevel, setClassLevel] = useState('10');
  const [guardianPhone, setGuardianPhone] = useState('');
  const [editingId, setEditingId] = useState(null);
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  async function load() {
    try {
      setStudents(await apiRequest('/api/students'));
    } catch (e) {
      setError(e.message);
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setMsg('');
    try {
      const payload = { fullName, classLevel: Number(classLevel), guardianPhone };
      if (editingId) {
        await apiRequest(`/api/students/${editingId}`, { method: 'PUT', body: JSON.stringify(payload) });
        setMsg('Student updated.');
      } else {
        await apiRequest('/api/students', { method: 'POST', body: JSON.stringify(payload) });
        setMsg('Student added.');
      }
      setEditingId(null);
      setFullName('');
      setClassLevel('10');
      setGuardianPhone('');
      load();
    } catch (e) {
      setError(e.message);
    }
  }

  async function handleDelete(id) {
    if (!confirm('Deactivate this student?')) return;
    try {
      await apiRequest(`/api/students/${id}`, { method: 'DELETE' });
      setMsg('Student deactivated.');
      load();
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">Students</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {msg && <div className="alert alert-success">{msg}</div>}

      <div className="card">
        <h2>{editingId ? 'Edit Student' : 'Add Student'}</h2>
        <form className="form-grid" onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Full Name</label>
            <input value={fullName} onChange={(e) => setFullName(e.target.value)} required />
          </div>
          <div className="form-group">
            <label>Class Level (1 - 12)</label>
            <input type="number" min="1" max="12" value={classLevel} onChange={(e) => setClassLevel(e.target.value)} required />
          </div>
          <div className="form-group">
            <label>Guardian Phone</label>
            <input value={guardianPhone} onChange={(e) => setGuardianPhone(e.target.value)} required placeholder="9876543210" />
          </div>
          <div className="actions-row">
            <button className="btn btn-primary">{editingId ? 'Update' : 'Add Student'}</button>
            {editingId && (
              <button type="button" className="btn btn-secondary" onClick={() => { setEditingId(null); setFullName(''); setGuardianPhone(''); }}>
                Cancel
              </button>
            )}
          </div>
        </form>
      </div>

      <div className="card">
        <h2>Branch Students</h2>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Name</th>
                <th>Class</th>
                <th>Guardian Phone</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {students.map((s) => (
                <tr key={s.id}>
                  <td><strong>{s.fullName}</strong></td>
                  <td>Class {s.classLevel}</td>
                  <td>{s.guardianPhone}</td>
                  <td className="actions-row">
                    <button
                      className="btn btn-secondary btn-sm"
                      onClick={() => { setEditingId(s.id); setFullName(s.fullName); setClassLevel(String(s.classLevel)); setGuardianPhone(s.guardianPhone); }}
                    >
                      Edit
                    </button>
                    <button className="btn btn-danger btn-sm" onClick={() => handleDelete(s.id)}>Remove</button>
                  </td>
                </tr>
              ))}
              {students.length === 0 && <tr><td colSpan="4">No students yet.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
