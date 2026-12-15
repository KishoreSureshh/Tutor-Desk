import { useEffect, useState } from 'react';
import { apiRequest } from '../../api';

export default function SubjectsPage() {
  const [subjects, setSubjects] = useState([]);
  const [code, setCode] = useState('');
  const [name, setName] = useState('');
  const [classLevel, setClassLevel] = useState('10');
  const [editingId, setEditingId] = useState(null);
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  async function load() {
    try {
      setSubjects(await apiRequest('/api/subjects'));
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
      const payload = { code, name, classLevel: Number(classLevel) };
      if (editingId) {
        await apiRequest(`/api/subjects/${editingId}`, { method: 'PUT', body: JSON.stringify(payload) });
        setMsg('Subject updated.');
      } else {
        await apiRequest('/api/subjects', { method: 'POST', body: JSON.stringify(payload) });
        setMsg('Subject created.');
      }
      setEditingId(null);
      setCode('');
      setName('');
      setClassLevel('10');
      load();
    } catch (e) {
      setError(e.message);
    }
  }

  async function handleDelete(id) {
    if (!confirm('Delete this subject?')) return;
    try {
      await apiRequest(`/api/subjects/${id}`, { method: 'DELETE' });
      setMsg('Subject deleted.');
      load();
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">Master Subjects</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {msg && <div className="alert alert-success">{msg}</div>}

      <div className="card">
        <h2>{editingId ? 'Edit Subject' : 'Add Subject'}</h2>
        <form className="form-grid" onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Code (max 10 chars)</label>
            <input value={code} onChange={(e) => setCode(e.target.value)} required maxLength={10} placeholder="MATH10" />
          </div>
          <div className="form-group">
            <label>Subject Name</label>
            <input value={name} onChange={(e) => setName(e.target.value)} required placeholder="Mathematics" />
          </div>
          <div className="form-group">
            <label>Class Level (1 - 12)</label>
            <input type="number" min="1" max="12" value={classLevel} onChange={(e) => setClassLevel(e.target.value)} required />
          </div>
          <div className="actions-row">
            <button className="btn btn-primary">{editingId ? 'Update' : 'Add Subject'}</button>
            {editingId && (
              <button type="button" className="btn btn-secondary" onClick={() => { setEditingId(null); setCode(''); setName(''); }}>
                Cancel
              </button>
            )}
          </div>
        </form>
      </div>

      <div className="card">
        <h2>Subjects Catalog</h2>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Code</th>
                <th>Name</th>
                <th>Class</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {subjects.map((s) => (
                <tr key={s.id}>
                  <td><span className="badge badge-blue">{s.code}</span></td>
                  <td>{s.name}</td>
                  <td>Class {s.classLevel}</td>
                  <td className="actions-row">
                    <button
                      className="btn btn-secondary btn-sm"
                      onClick={() => { setEditingId(s.id); setCode(s.code); setName(s.name); setClassLevel(String(s.classLevel)); }}
                    >
                      Edit
                    </button>
                    <button className="btn btn-danger btn-sm" onClick={() => handleDelete(s.id)}>Delete</button>
                  </td>
                </tr>
              ))}
              {subjects.length === 0 && <tr><td colSpan="4">No subjects added yet.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
