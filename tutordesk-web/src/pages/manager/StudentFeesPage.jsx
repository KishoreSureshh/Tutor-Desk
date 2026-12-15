import { useEffect, useState } from 'react';
import { apiRequest } from '../../api';

export default function StudentFeesPage() {
  const [fees, setFees] = useState([]);
  const [billingMonth, setBillingMonth] = useState(new Date().toISOString().slice(0, 7));
  const [amountDue, setAmountDue] = useState('2500');
  const [dueDate, setDueDate] = useState(new Date().toISOString().slice(0, 10));
  const [payAmounts, setPayAmounts] = useState({});
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  async function load() {
    try {
      setFees(await apiRequest('/api/fees'));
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
      const created = await apiRequest('/api/fees/generate', {
        method: 'POST',
        body: JSON.stringify({
          billingMonth,
          amountDue: Number(amountDue),
          dueDate,
        }),
      });
      setMsg(`Generated ${created.length} fee invoice(s) for ${billingMonth}.`);
      load();
    } catch (e) {
      setError(e.message);
    }
  }

  async function handlePay(fee) {
    setError('');
    setMsg('');
    const remaining = Number(fee.amountDue) - Number(fee.amountPaid);
    const amount = Number(payAmounts[fee.id] || remaining);
    try {
      await apiRequest(`/api/fees/${fee.id}/pay`, {
        method: 'POST',
        body: JSON.stringify({ amount }),
      });
      setMsg(`Recorded payment of ₹${amount} for ${fee.studentName}.`);
      load();
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">Student Fees</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {msg && <div className="alert alert-success">{msg}</div>}

      <div className="card">
        <h2>Generate Monthly Fees (All Active Students)</h2>
        <form className="form-grid" onSubmit={handleGenerate}>
          <div className="form-group">
            <label>Billing Month</label>
            <input type="month" value={billingMonth} onChange={(e) => setBillingMonth(e.target.value)} required />
          </div>
          <div className="form-group">
            <label>Fee Amount (₹)</label>
            <input type="number" step="0.01" min="1" value={amountDue} onChange={(e) => setAmountDue(e.target.value)} required />
          </div>
          <div className="form-group">
            <label>Due Date</label>
            <input type="date" value={dueDate} onChange={(e) => setDueDate(e.target.value)} required />
          </div>
          <button className="btn btn-primary">Generate Invoices</button>
        </form>
      </div>

      <div className="card">
        <h2>Fee Ledger</h2>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Month</th>
                <th>Student</th>
                <th>Class</th>
                <th>Due</th>
                <th>Paid</th>
                <th>Status</th>
                <th>Record Payment</th>
              </tr>
            </thead>
            <tbody>
              {fees.map((f) => {
                const remaining = (Number(f.amountDue) - Number(f.amountPaid)).toFixed(2);
                return (
                  <tr key={f.id}>
                    <td>{f.billingMonth}</td>
                    <td><strong>{f.studentName}</strong></td>
                    <td>Class {f.classLevel}</td>
                    <td>₹{f.amountDue}</td>
                    <td>₹{f.amountPaid}</td>
                    <td>
                      <span className={`badge ${f.status === 'PAID' ? 'badge-green' : f.status === 'PARTIAL' ? 'badge-yellow' : 'badge-red'}`}>
                        {f.status}
                      </span>
                    </td>
                    <td>
                      {f.status !== 'PAID' ? (
                        <div className="actions-row">
                          <input
                            type="number"
                            step="0.01"
                            min="0.01"
                            max={remaining}
                            style={{ width: '100px' }}
                            value={payAmounts[f.id] ?? remaining}
                            onChange={(e) => setPayAmounts({ ...payAmounts, [f.id]: e.target.value })}
                          />
                          <button className="btn btn-success btn-sm" onClick={() => handlePay(f)}>Pay</button>
                        </div>
                      ) : 'Paid'}
                    </td>
                  </tr>
                );
              })}
              {fees.length === 0 && <tr><td colSpan="7">No fee invoices yet.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
