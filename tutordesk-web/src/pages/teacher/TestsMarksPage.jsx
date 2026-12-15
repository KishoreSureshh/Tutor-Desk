import { useEffect, useState } from 'react';
import { apiRequest } from '../../api';

export default function TestsMarksPage() {
  const [batches, setBatches] = useState([]);
  const [masterTests, setMasterTests] = useState([]);
  const [batchTests, setBatchTests] = useState([]);

  // Create test form
  const [batchId, setBatchId] = useState('');
  const [masterTestId, setMasterTestId] = useState('');
  const [title, setTitle] = useState('');
  const [testDate, setTestDate] = useState(new Date().toISOString().slice(0, 10));
  const [totalMarks, setTotalMarks] = useState('100');

  // Marks entry
  const [activeTest, setActiveTest] = useState(null);
  const [students, setStudents] = useState([]);
  const [marksMap, setMarksMap] = useState({});

  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  async function load() {
    try {
      const [bList, mtList, btList] = await Promise.all([
        apiRequest('/api/batches'),
        apiRequest('/api/master-tests'),
        apiRequest('/api/batch-tests'),
      ]);
      setBatches(bList);
      setMasterTests(mtList);
      setBatchTests(btList);
      if (!batchId && bList.length > 0) setBatchId(String(bList[0].id));
    } catch (e) {
      setError(e.message);
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function handleCreateTest(e) {
    e.preventDefault();
    setError('');
    setMsg('');
    try {
      await apiRequest('/api/batch-tests', {
        method: 'POST',
        body: JSON.stringify({
          batchId: Number(batchId),
          masterTestId: masterTestId ? Number(masterTestId) : null,
          title,
          testDate,
          totalMarks: Number(totalMarks),
        }),
      });
      setTitle('');
      setMsg('Batch test scheduled.');
      load();
    } catch (e) {
      setError(e.message);
    }
  }

  async function openMarks(test) {
    setActiveTest(test);
    setError('');
    try {
      const [stList, existingMarks] = await Promise.all([
        apiRequest(`/api/batches/${test.batchId}/students`),
        apiRequest(`/api/batch-tests/${test.id}/marks`),
      ]);
      setStudents(stList);
      const map = {};
      stList.forEach((s) => { map[s.id] = { marksObtained: '', remarks: '' }; });
      existingMarks.forEach((m) => {
        map[m.studentId] = { marksObtained: String(m.marksObtained), remarks: m.remarks || '' };
      });
      setMarksMap(map);
    } catch (e) {
      setError(e.message);
    }
  }

  async function handleSaveMarks(e) {
    e.preventDefault();
    setError('');
    setMsg('');
    try {
      const items = students
        .filter((s) => marksMap[s.id]?.marksObtained !== '')
        .map((s) => ({
          studentId: s.id,
          marksObtained: Number(marksMap[s.id].marksObtained),
          remarks: marksMap[s.id].remarks || null,
        }));
      await apiRequest(`/api/batch-tests/${activeTest.id}/marks`, {
        method: 'POST',
        body: JSON.stringify({ items }),
      });
      setMsg(`Marks saved for ${activeTest.title}.`);
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">Tests & Student Marks</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {msg && <div className="alert alert-success">{msg}</div>}

      <div className="card">
        <h2>Schedule Batch Test</h2>
        <form className="form-grid" onSubmit={handleCreateTest}>
          <div className="form-group">
            <label>Batch</label>
            <select value={batchId} onChange={(e) => setBatchId(e.target.value)} required>
              {batches.map((b) => <option key={b.id} value={b.id}>{b.name}</option>)}
            </select>
          </div>
          <div className="form-group">
            <label>Master Template (Optional)</label>
            <select
              value={masterTestId}
              onChange={(e) => {
                setMasterTestId(e.target.value);
                const mt = masterTests.find((item) => String(item.id) === e.target.value);
                if (mt) {
                  setTitle(mt.title);
                  setTotalMarks(String(mt.totalMarks));
                }
              }}
            >
              <option value="">-- Custom Test --</option>
              {masterTests.map((mt) => (
                <option key={mt.id} value={mt.id}>{mt.title} ({mt.subjectCode})</option>
              ))}
            </select>
          </div>
          <div className="form-group">
            <label>Title</label>
            <input value={title} onChange={(e) => setTitle(e.target.value)} required placeholder="Unit Test 1" />
          </div>
          <div className="form-group">
            <label>Test Date</label>
            <input type="date" value={testDate} onChange={(e) => setTestDate(e.target.value)} required />
          </div>
          <div className="form-group">
            <label>Total Marks</label>
            <input type="number" min="1" value={totalMarks} onChange={(e) => setTotalMarks(e.target.value)} required />
          </div>
          <button className="btn btn-primary">Schedule Test</button>
        </form>
      </div>

      <div className="card">
        <h2>Scheduled Tests</h2>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Date</th>
                <th>Title</th>
                <th>Batch</th>
                <th>Total Marks</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {batchTests.map((bt) => (
                <tr key={bt.id}>
                  <td>{bt.testDate}</td>
                  <td><strong>{bt.title}</strong></td>
                  <td>{bt.batchName}</td>
                  <td>{bt.totalMarks}</td>
                  <td>
                    <button className="btn btn-secondary btn-sm" onClick={() => openMarks(bt)}>
                      Enter / View Marks
                    </button>
                  </td>
                </tr>
              ))}
              {batchTests.length === 0 && <tr><td colSpan="5">No tests scheduled yet.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>

      {activeTest && (
        <div className="card">
          <h2>Marks — {activeTest.title} (Out of {activeTest.totalMarks})</h2>
          <form onSubmit={handleSaveMarks}>
            <div className="table-wrap" style={{ marginBottom: '14px' }}>
              <table>
                <thead>
                  <tr>
                    <th>Student</th>
                    <th>Marks Obtained</th>
                    <th>Remarks</th>
                  </tr>
                </thead>
                <tbody>
                  {students.map((s) => (
                    <tr key={s.id}>
                      <td><strong>{s.fullName}</strong></td>
                      <td>
                        <input
                          type="number"
                          step="0.01"
                          min="0"
                          max={activeTest.totalMarks}
                          value={marksMap[s.id]?.marksObtained ?? ''}
                          onChange={(e) =>
                            setMarksMap({
                              ...marksMap,
                              [s.id]: { ...marksMap[s.id], marksObtained: e.target.value },
                            })
                          }
                        />
                      </td>
                      <td>
                        <input
                          placeholder="Optional remarks"
                          value={marksMap[s.id]?.remarks ?? ''}
                          onChange={(e) =>
                            setMarksMap({
                              ...marksMap,
                              [s.id]: { ...marksMap[s.id], remarks: e.target.value },
                            })
                          }
                        />
                      </td>
                    </tr>
                  ))}
                  {students.length === 0 && <tr><td colSpan="3">No students enrolled in this batch.</td></tr>}
                </tbody>
              </table>
            </div>
            {students.length > 0 && <button className="btn btn-success">Save Marks</button>}
          </form>
        </div>
      )}
    </div>
  );
}
