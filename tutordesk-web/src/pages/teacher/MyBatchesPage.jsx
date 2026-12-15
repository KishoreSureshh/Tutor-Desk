import { useEffect, useState } from 'react';
import { apiRequest } from '../../api';

export default function MyBatchesPage() {
  const [batches, setBatches] = useState([]);
  const [materials, setMaterials] = useState([]);
  const [selectedBatchId, setSelectedBatchId] = useState(null);
  const [students, setStudents] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([apiRequest('/api/batches'), apiRequest('/api/materials')])
      .then(([bList, mList]) => {
        setBatches(bList);
        setMaterials(mList);
      })
      .catch((e) => setError(e.message));
  }, []);

  async function viewStudents(batchId) {
    setSelectedBatchId(batchId);
    try {
      setStudents(await apiRequest(`/api/batches/${batchId}/students`));
    } catch (e) {
      setError(e.message);
    }
  }

  async function downloadMaterial(id) {
    try {
      const res = await apiRequest(`/api/materials/${id}/download-url`);
      window.open(res.url, '_blank');
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">Batches & Study Materials</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <div className="card">
        <h2>My Assigned Batches</h2>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Batch</th>
                <th>Subject</th>
                <th>Class</th>
                <th>Year</th>
                <th>Students</th>
                <th>Roster</th>
              </tr>
            </thead>
            <tbody>
              {batches.map((b) => (
                <tr key={b.id}>
                  <td><strong>{b.name}</strong></td>
                  <td>{b.subjectCode} - {b.subjectName}</td>
                  <td>Class {b.classLevel}</td>
                  <td>{b.academicYear}</td>
                  <td>{b.studentCount}</td>
                  <td>
                    <button className="btn btn-secondary btn-sm" onClick={() => viewStudents(b.id)}>
                      View Students
                    </button>
                  </td>
                </tr>
              ))}
              {batches.length === 0 && <tr><td colSpan="6">No batches assigned yet.</td></tr>}
            </tbody>
          </table>
        </div>

        {selectedBatchId && (
          <div style={{ marginTop: '14px', borderTop: '1px solid #e2e8f0', paddingTop: '12px' }}>
            <h3>Students in Batch #{selectedBatchId}</h3>
            <div className="actions-row" style={{ marginTop: '8px' }}>
              {students.map((s) => (
                <span key={s.id} className="badge badge-blue">
                  {s.fullName} (Class {s.classLevel})
                </span>
              ))}
              {students.length === 0 && <p>No enrolled students.</p>}
            </div>
          </div>
        )}
      </div>

      <div className="card">
        <h2>Course Study Materials</h2>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Title</th>
                <th>Subject</th>
                <th>Class</th>
                <th>Download</th>
              </tr>
            </thead>
            <tbody>
              {materials.map((m) => (
                <tr key={m.id}>
                  <td><strong>{m.title}</strong></td>
                  <td>{m.subjectCode} - {m.subjectName}</td>
                  <td>Class {m.classLevel}</td>
                  <td>
                    <button className="btn btn-secondary btn-sm" onClick={() => downloadMaterial(m.id)}>
                      Download
                    </button>
                  </td>
                </tr>
              ))}
              {materials.length === 0 && <tr><td colSpan="4">No study materials uploaded yet.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
