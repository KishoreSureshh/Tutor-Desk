import { useEffect, useState } from 'react';
import { apiRequest, apiUpload } from '../../api';

export default function MasterTestsPage() {
  const [tests, setTests] = useState([]);
  const [subjects, setSubjects] = useState([]);
  const [subjectId, setSubjectId] = useState('');
  const [classLevel, setClassLevel] = useState('10');
  const [title, setTitle] = useState('');
  const [totalMarks, setTotalMarks] = useState('100');
  const [file, setFile] = useState(null);
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  async function load() {
    try {
      const [tList, sList] = await Promise.all([apiRequest('/api/master-tests'), apiRequest('/api/subjects')]);
      setTests(tList);
      setSubjects(sList);
      if (!subjectId && sList.length > 0) setSubjectId(String(sList[0].id));
    } catch (e) {
      setError(e.message);
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function handleCreate(e) {
    e.preventDefault();
    setError('');
    setMsg('');
    try {
      const fd = new FormData();
      fd.append('subjectId', subjectId);
      fd.append('classLevel', classLevel);
      fd.append('title', title);
      fd.append('totalMarks', totalMarks);
      if (file) fd.append('file', file);
      await apiUpload('/api/master-tests', fd);
      setTitle('');
      setFile(null);
      setMsg('Master test created.');
      load();
    } catch (e) {
      setError(e.message);
    }
  }

  async function handleDownload(id) {
    try {
      const res = await apiRequest(`/api/master-tests/${id}/download-url`);
      window.open(res.url, '_blank');
    } catch (e) {
      setError(e.message);
    }
  }

  async function handleDelete(id) {
    if (!confirm('Delete this master test?')) return;
    try {
      await apiRequest(`/api/master-tests/${id}`, { method: 'DELETE' });
      setMsg('Master test deleted.');
      load();
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">Master Test Templates</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {msg && <div className="alert alert-success">{msg}</div>}

      <div className="card">
        <h2>Create Master Test</h2>
        <form className="form-grid" onSubmit={handleCreate}>
          <div className="form-group">
            <label>Subject</label>
            <select value={subjectId} onChange={(e) => setSubjectId(e.target.value)} required>
              <option value="">Select Subject</option>
              {subjects.map((s) => (
                <option key={s.id} value={s.id}>{s.code} - {s.name}</option>
              ))}
            </select>
          </div>
          <div className="form-group">
            <label>Class Level</label>
            <input type="number" min="1" max="12" value={classLevel} onChange={(e) => setClassLevel(e.target.value)} required />
          </div>
          <div className="form-group">
            <label>Test Title</label>
            <input value={title} onChange={(e) => setTitle(e.target.value)} required placeholder="Mid-Term Physics" />
          </div>
          <div className="form-group">
            <label>Total Marks</label>
            <input type="number" min="1" value={totalMarks} onChange={(e) => setTotalMarks(e.target.value)} required />
          </div>
          <div className="form-group">
            <label>Question Paper (Optional)</label>
            <input type="file" onChange={(e) => setFile(e.target.files[0])} />
          </div>
          <button className="btn btn-primary">Create Template</button>
        </form>
      </div>

      <div className="card">
        <h2>Master Tests</h2>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Title</th>
                <th>Subject</th>
                <th>Class</th>
                <th>Marks</th>
                <th>Paper</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {tests.map((t) => (
                <tr key={t.id}>
                  <td><strong>{t.title}</strong></td>
                  <td>{t.subjectCode} - {t.subjectName}</td>
                  <td>Class {t.classLevel}</td>
                  <td>{t.totalMarks}</td>
                  <td>
                    {t.hasPaperFile ? (
                      <button className="btn btn-secondary btn-sm" onClick={() => handleDownload(t.id)}>Download</button>
                    ) : '-'}
                  </td>
                  <td>
                    <button className="btn btn-danger btn-sm" onClick={() => handleDelete(t.id)}>Delete</button>
                  </td>
                </tr>
              ))}
              {tests.length === 0 && <tr><td colSpan="6">No master tests yet.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
