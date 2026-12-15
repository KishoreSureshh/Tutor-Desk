import { useEffect, useState } from 'react';
import { apiRequest } from '../../api';

export default function ShareCollectionPage() {
  const [shares, setShares] = useState([]);
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  async function load() {
    try {
      setShares(await apiRequest('/api/revenue-shares'));
    } catch (e) {
      setError(e.message);
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function handleVerify(id) {
    setError('');
    setMsg('');
    try {
      await apiRequest(`/api/revenue-shares/${id}/verify`, { method: 'PATCH' });
      setMsg('Revenue share verified!');
      load();
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">Branch Share Collection</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {msg && <div className="alert alert-success">{msg}</div>}

      <div className="card">
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Branch</th>
                <th>Month</th>
                <th>Expected</th>
                <th>Paid</th>
                <th>Reference</th>
                <th>Status</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {shares.map((rs) => (
                <tr key={rs.id}>
                  <td><strong>{rs.branchName}</strong></td>
                  <td>{rs.billingMonth}</td>
                  <td>₹{rs.expectedAmount}</td>
                  <td>₹{rs.paidAmount}</td>
                  <td>{rs.paymentRef || '-'}</td>
                  <td>
                    <span className={`badge ${rs.status === 'VERIFIED' ? 'badge-green' : rs.status === 'SUBMITTED' ? 'badge-yellow' : ''}`}>
                      {rs.status}
                    </span>
                  </td>
                  <td>
                    {rs.status === 'SUBMITTED' ? (
                      <button className="btn btn-success btn-sm" onClick={() => handleVerify(rs.id)}>
                        Verify Payment
                      </button>
                    ) : (
                      rs.verifiedByName ? `Verified by ${rs.verifiedByName}` : '-'
                    )}
                  </td>
                </tr>
              ))}
              {shares.length === 0 && <tr><td colSpan="7">No revenue share records yet.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
