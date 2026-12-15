import { useEffect, useState } from 'react';
import { apiRequest } from '../../api';

export default function TeachersPage() {
  const [teachers, setTeachers] = useState([]);
  const [subjects, setSubjects] = useState([]);
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [phone, setPhone] = useState('');
  const [tempPassword, setTempPassword] = useState('Welcome@123');
  const [salaryType, setSalaryType] = useState('FIXED_MONTHLY');
  const [baseSalary, setBaseSalary] = useState('15000');
  const [joinedDate, setJoinedDate] = useState(new Date().toISOString().slice(0, 10));
  const [selectedSubjectIds, setSelectedSubjectIds] = useState([]);
  const [editingId, setEditingId] = useState(null);
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  async function load() {
    try {
      const [tList, sList] = await Promise.all([apiRequest('/api/teachers'), apiRequest('/api/subjects')]);
      setTeachers(tList);
      setSubjects(sList);
    } catch (e) {
      setError(e.message);
    }
  }

  useEffect(() => {
    load();
  }, []);

  function toggleSubject(id) {
    setSelectedSubjectIds((prev) =>
      prev.includes(id) ? prev.filter((item) => item !== id) : [...prev, id]
    );
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setMsg('');
    try {
      if (editingId) {
        await apiRequest(`/api/teachers/${editingId}`, {
          method: 'PUT',
          body: JSON.stringify({
            fullName,
            email,
            phone,
            salaryType,
            baseSalary: Number(baseSalary),
            joinedDate,
            subjectIds: selectedSubjectIds,
          }),
        });
        setMsg('Teacher updated.');
      } else {
        await apiRequest('/api/teachers', {
          method: 'POST',
          body: JSON.stringify({
            fullName,
            email,
            phone,
            tempPassword,
            salaryType,
            baseSalary: Number(baseSalary),
            joinedDate,
            subjectIds: selectedSubjectIds,
          }),
        });
        setMsg('Teacher provisioned! Share temp password for first login.');
      }
      resetForm();
      load();
    } catch (e) {
      setError(e.message);
    }
  }

  function startEdit(t) {
    setEditingId(t.id);
    setFullName(t.fullName);
    setEmail(t.email || '');
    setPhone(t.phone);
    setSalaryType(t.salaryType);
    setBaseSalary(String(t.baseSalary));
    setJoinedDate(t.joinedDate);
    setSelectedSubjectIds((t.subjects || []).map((s) => s.id));
  }

  function resetForm() {
    setEditingId(null);
    setFullName('');
    setEmail('');
    setPhone('');
    setTempPassword('Welcome@123');
    setSalaryType('FIXED_MONTHLY');
    setBaseSalary('15000');
    setJoinedDate(new Date().toISOString().slice(0, 10));
    setSelectedSubjectIds([]);
  }

  async function handleDeactivate(id) {
    if (!confirm('Deactivate this teacher?')) return;
    try {
      await apiRequest(`/api/teachers/${id}`, { method: 'DELETE' });
      setMsg('Teacher deactivated.');
      load();
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">Teachers</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {msg && <div className="alert alert-success">{msg}</div>}

      <div className="card">
        <h2>{editingId ? 'Edit Teacher' : 'Provision New Teacher'}</h2>
        <form onSubmit={handleSubmit}>
          <div className="form-grid" style={{ marginBottom: '12px' }}>
            <div className="form-group">
              <label>Full Name</label>
              <input value={fullName} onChange={(e) => setFullName(e.target.value)} required />
            </div>
            <div className="form-group">
              <label>Email</label>
              <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} />
            </div>
            <div className="form-group">
              <label>Phone</label>
              <input value={phone} onChange={(e) => setPhone(e.target.value)} required />
            </div>
            {!editingId && (
              <div className="form-group">
                <label>Temp Password</label>
                <input value={tempPassword} onChange={(e) => setTempPassword(e.target.value)} required minLength={6} />
              </div>
            )}
            <div className="form-group">
              <label>Salary Type</label>
              <select value={salaryType} onChange={(e) => setSalaryType(e.target.value)}>
                <option value="FIXED_MONTHLY">FIXED_MONTHLY</option>
                <option value="ATTENDANCE_PRORATED">ATTENDANCE_PRORATED</option>
                <option value="PER_SESSION">PER_SESSION</option>
              </select>
            </div>
            <div className="form-group">
              <label>Base Salary (₹)</label>
              <input type="number" step="0.01" min="0" value={baseSalary} onChange={(e) => setBaseSalary(e.target.value)} required />
            </div>
            <div className="form-group">
              <label>Joined Date</label>
              <input type="date" value={joinedDate} onChange={(e) => setJoinedDate(e.target.value)} required />
            </div>
          </div>

          <div className="form-group" style={{ marginBottom: '14px' }}>
            <label>Assigned Subjects</label>
            <div className="checkbox-list">
              {subjects.map((s) => (
                <label key={s.id} className="checkbox-item">
                  <input
                    type="checkbox"
                    checked={selectedSubjectIds.includes(s.id)}
                    onChange={() => toggleSubject(s.id)}
                  />
                  {s.code} - {s.name} (Cls {s.classLevel})
                </label>
              ))}
              {subjects.length === 0 && <span>No subjects available yet (ask Owner to add subjects).</span>}
            </div>
          </div>

          <div className="actions-row">
            <button className="btn btn-primary">{editingId ? 'Update Teacher' : 'Create Teacher'}</button>
            {editingId && <button type="button" className="btn btn-secondary" onClick={resetForm}>Cancel</button>}
          </div>
        </form>
      </div>

      <div className="card">
        <h2>Branch Teachers</h2>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Name</th>
                <th>Phone</th>
                <th>Subjects</th>
                <th>Salary</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {teachers.map((t) => (
                <tr key={t.id}>
                  <td><strong>{t.fullName}</strong></td>
                  <td>{t.phone}</td>
                  <td>{(t.subjects || []).map((s) => s.code).join(', ') || '-'}</td>
                  <td>{t.salaryType} (₹{t.baseSalary})</td>
                  <td>
                    <span className={`badge ${t.active ? 'badge-green' : 'badge-red'}`}>
                      {t.active ? 'Active' : 'Inactive'}
                    </span>
                  </td>
                  <td className="actions-row">
                    <button className="btn btn-secondary btn-sm" onClick={() => startEdit(t)}>Edit</button>
                    {t.active && (
                      <button className="btn btn-danger btn-sm" onClick={() => handleDeactivate(t.id)}>Deactivate</button>
                    )}
                  </td>
                </tr>
              ))}
              {teachers.length === 0 && <tr><td colSpan="6">No teachers yet.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
