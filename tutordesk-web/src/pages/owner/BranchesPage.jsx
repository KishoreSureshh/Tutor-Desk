import { useEffect, useState } from 'react';
import { apiRequest } from '../../api';

export default function BranchesPage() {
  const [branches, setBranches] = useState([]);
  const [name, setName] = useState('');
  const [address, setAddress] = useState('');
  const [shareType, setShareType] = useState('PERCENTAGE');
  const [shareValue, setShareValue] = useState('10');
  const [editingId, setEditingId] = useState(null);
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  async function load() {
    try {
      setBranches(await apiRequest('/api/branches'));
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
      const payload = { name, address, shareType, shareValue: Number(shareValue) };
      if (editingId) {
        await apiRequest(`/api/branches/${editingId}`, { method: 'PUT', body: JSON.stringify(payload) });
        setMsg('Branch updated.');
      } else {
        await apiRequest('/api/branches', { method: 'POST', body: JSON.stringify(payload) });
        setMsg('Branch created.');
      }
      resetForm();
      load();
    } catch (e) {
      setError(e.message);
    }
  }

  function startEdit(b) {
    setEditingId(b.id);
    setName(b.name);
    setAddress(b.address || '');
    setShareType(b.shareType);
    setShareValue(String(b.shareValue));
  }

  function resetForm() {
    setEditingId(null);
    setName('');
    setAddress('');
    setShareType('PERCENTAGE');
    setShareValue('10');
  }

  async function handleDelete(id) {
    if (!confirm('Deactivate this branch?')) return;
    try {
      await apiRequest(`/api/branches/${id}`, { method: 'DELETE' });
      setMsg('Branch deactivated.');
      load();
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">Branches</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {msg && <div className="alert alert-success">{msg}</div>}

      <div className="card">
        <h2>{editingId ? 'Edit Branch' : 'Add New Branch'}</h2>
        <form className="form-grid" onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Branch Name</label>
            <input value={name} onChange={(e) => setName(e.target.value)} required placeholder="Main City Branch" />
          </div>
          <div className="form-group">
            <label>Address</label>
            <input value={address} onChange={(e) => setAddress(e.target.value)} placeholder="MG Road, Suite 4" />
          </div>
          <div className="form-group">
            <label>Share Type</label>
            <select value={shareType} onChange={(e) => setShareType(e.target.value)}>
              <option value="PERCENTAGE">PERCENTAGE (%)</option>
              <option value="FIXED">FIXED (₹)</option>
            </select>
          </div>
          <div className="form-group">
            <label>Share Value</label>
            <input type="number" step="0.01" min="0" value={shareValue} onChange={(e) => setShareValue(e.target.value)} required />
          </div>
          <div className="actions-row">
            <button className="btn btn-primary">{editingId ? 'Update' : 'Create Branch'}</button>
            {editingId && (
              <button type="button" className="btn btn-secondary" onClick={resetForm}>
                Cancel
              </button>
            )}
          </div>
        </form>
      </div>

      <div className="card">
        <h2>Active Branches</h2>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Name</th>
                <th>Address</th>
                <th>Manager</th>
                <th>Owner Share</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {branches.map((b) => (
                <tr key={b.id}>
                  <td><strong>{b.name}</strong></td>
                  <td>{b.address || '-'}</td>
                  <td>{b.managerName ? `${b.managerName} (${b.managerPhone})` : <span className="badge badge-yellow">Unassigned</span>}</td>
                  <td>{b.shareType === 'PERCENTAGE' ? `${b.shareValue}%` : `₹${b.shareValue}`}</td>
                  <td className="actions-row">
                    <button className="btn btn-secondary btn-sm" onClick={() => startEdit(b)}>Edit</button>
                    <button className="btn btn-danger btn-sm" onClick={() => handleDelete(b.id)}>Delete</button>
                  </td>
                </tr>
              ))}
              {branches.length === 0 && (
                <tr><td colSpan="5">No branches yet.</td></tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
