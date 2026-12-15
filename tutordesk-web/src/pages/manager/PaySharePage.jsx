import { useEffect, useState } from 'react';
import { apiRequest } from '../../api';

export default function PaySharePage() {
  const [month, setMonth] = useState(new Date().toISOString().slice(0, 7));
  const [shares, setShares] = useState([]);
  const [payInputs, setPayInputs] = useState({});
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

  async function handleGenerate(e) {
    e.preventDefault();
    setError('');
    setMsg('');
    try {
      await apiRequest('/api/revenue-shares/generate', {
        method: 'POST',
        body: JSON.stringify({ month }),
      });
      setMsg(`Calculated expected owner share for ${month}.`);
      load();
    } catch (e) {
      setError(e.message);
    }
  }

  async function handleSubmitShare(share) {
    setError('');
    setMsg('');
    const input = payInputs[share.id] || {};
    const paidAmount = Number(input.paidAmount ?? share.expectedAmount);
    const paymentRef = input.paymentRef || '';
    try {
      await apiRequest(`/api/revenue-shares/${share.id}/submit`, {
        method: 'PATCH',
        body: JSON.stringify({ paidAmount, paymentRef }),
      });
      setMsg('Share payment submitted to Owner for verification.');
      load();
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">Pay Share to Owner</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {msg && <div className="alert alert-success">{msg}</div>}

      <div className="card">
        <h2>Calculate Monthly Owner Share</h2>
        <form className="form-grid" onSubmit={handleGenerate}>
          <div className="form-group">
            <label>Billing Month</label>
            <input type="month" value={month} onChange={(e) => setMonth(e.target.value)} required />
          </div>
          <button className="btn btn-primary">Calculate Share</button>
        </form>
      </div>

      <div className="card">
        <h2>Branch Revenue Shares</h2>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Month</th>
                <th>Expected Amount</th>
                <th>Paid Amount</th>
                <th>Payment Ref</th>
                <th>Status</th>
                <th>Submit Payment</th>
              </tr>
            </thead>
            <tbody>
              {shares.map((rs) => {
                const input = payInputs[rs.id] || {};
                return (
                  <tr key={rs.id}>
                    <td><strong>{rs.billingMonth}</strong></td>
                    <td>₹{rs.expectedAmount}</td>
                    <td>₹{rs.paidAmount}</td>
                    <td>{rs.paymentRef || '-'}</td>
                    <td>
                      <span className={`badge ${rs.status === 'VERIFIED' ? 'badge-green' : rs.status === 'SUBMITTED' ? 'badge-yellow' : ''}`}>
                        {rs.status}
                      </span>
                    </td>
                    <td>
                      {rs.status !== 'VERIFIED' ? (
                        <div className="actions-row">
                          <input
                            type="number"
                            step="0.01"
                            style={{ width: '95px' }}
                            value={input.paidAmount ?? rs.expectedAmount}
                            onChange={(e) =>
                              setPayInputs({
                                ...payInputs,
                                [rs.id]: { ...input, paidAmount: e.target.value },
                              })
                            }
                          />
                          <input
                            placeholder="UPI / Bank Ref"
                            style={{ width: '135px' }}
                            value={input.paymentRef ?? ''}
                            onChange={(e) =>
                              setPayInputs({
                                ...payInputs,
                                [rs.id]: { ...input, paymentRef: e.target.value },
                              })
                            }
                          />
                          <button className="btn btn-success btn-sm" onClick={() => handleSubmitShare(rs)}>
                            Submit
                          </button>
                        </div>
                      ) : 'Verified'}
                    </td>
                  </tr>
                );
              })}
              {shares.length === 0 && <tr><td colSpan="6">No revenue shares calculated yet.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
