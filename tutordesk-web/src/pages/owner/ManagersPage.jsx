import { useEffect, useState } from 'react';
import { apiRequest } from '../../api';

export default function ManagersPage() {
  const [managers, setManagers] = useState([]);
  const [branches, setBranches] = useState([]);
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [phone, setPhone] = useState('');
  const [tempPassword, setTempPassword] = useState('Welcome@123');
  const [branchId, setBranchId] = useState('');
  const [editingId, setEditingId] = useState(null);
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  async function load() {
    try {
      const [mList, bList] = await Promise.all([apiRequest('/api/managers'), apiRequest('/api/branches')]);
      setManagers(mList);
      setBranches(bList);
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
      if (editingId) {
        await apiRequest(`/api/managers/${editingId}`, {
          method: 'PUT',
          body: JSON.stringify({ fullName, email, phone, branchId: branchId ? Number(branchId) : null }),
        });
        setMsg('Manager updated.');
      } else {
        await apiRequest('/api/managers', {
          method: 'POST',
          body: JSON.stringify({ fullName, email, phone, tempPassword, branchId: branchId ? Number(branchId) : null }),
        });
        setMsg('Manager created. Share temporary password with them for first login.');
      }
      resetForm();
      load();
    } catch (e) {
      setError(e.message);
    }
  }

  function startEdit(m) {
    setEditingId(m.id);
    setFullName(m.fullName);
    setEmail(m.email || '');
    setPhone(m.phone);
    setBranchId(m.branchId ? String(m.branchId) : '');
  }

  function resetForm() {
    setEditingId(null);
    setFullName('');
    setEmail('');
    setPhone('');
    setTempPassword('Welcome@123');
    setBranchId('');
  }

  async function handleDeactivate(id) {
    if (!confirm('Deactivate this manager?')) return;
    try {
      await apiRequest(`/api/managers/${id}`, { method: 'DELETE' });
      setMsg('Manager deactivated.');
      load();
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">Branch Managers</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {msg && <div className="alert alert-success">{msg}</div>}

      <div className="card">
        <h2>{editingId ? 'Edit Manager' : 'Provision New Manager'}</h2>
        <form className="form-grid" onSubmit={handleSubmit}>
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
            <input value={phone} onChange={(e) => setPhone(e.target.value)} required placeholder="9876543210" />
          </div>
          {!editingId && (
            <div className="form-group">
              <label>Temporary Password</label>
              <input value={tempPassword} onChange={(e) => setTempPassword(e.target.value)} required minLength={6} />
            </div>
          )}
          <div className="form-group">
            <label>Assign Branch</label>
            <select value={branchId} onChange={(e) => setBranchId(e.target.value)}>
              <option value="">-- Unassigned --</option>
              {branches.map((b) => (
                <option key={b.id} value={b.id}>{b.name}</option>
              ))}
            </select>
          </div>
          <div className="actions-row">
            <button className="btn btn-primary">{editingId ? 'Update' : 'Create Manager'}</button>
            {editingId && <button type="button" className="btn btn-secondary" onClick={resetForm}>Cancel</button>}
          </div>
        </form>
      </div>

      <div className="card">
        <h2>All Managers</h2>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Name</th>
                <th>Phone</th>
                <th>Email</th>
                <th>Branch</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {managers.map((m) => (
                <tr key={m.id}>
                  <td><strong>{m.fullName}</strong></td>
                  <td>{m.phone}</td>
                  <td>{m.email || '-'}</td>
                  <td>{m.branchName || '-'}</td>
                  <td>
                    <span className={`badge ${m.active ? 'badge-green' : 'badge-red'}`}>
                      {m.active ? 'Active' : 'Inactive'}
                    </span>
                  </td>
                  <td className="actions-row">
                    <button className="btn btn-secondary btn-sm" onClick={() => startEdit(m)}>Edit</button>
                    {m.active && (
                      <button className="btn btn-danger btn-sm" onClick={() => handleDeactivate(m.id)}>Deactivate</button>
                    )}
                  </td>
                </tr>
              ))}
              {managers.length === 0 && <tr><td colSpan="6">No managers yet.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
