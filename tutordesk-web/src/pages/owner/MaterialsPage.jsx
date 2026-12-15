import { useEffect, useState } from 'react';
import { apiRequest, apiUpload } from '../../api';

export default function MaterialsPage() {
  const [materials, setMaterials] = useState([]);
  const [subjects, setSubjects] = useState([]);
  const [subjectId, setSubjectId] = useState('');
  const [classLevel, setClassLevel] = useState('10');
  const [title, setTitle] = useState('');
  const [file, setFile] = useState(null);
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  async function load() {
    try {
      const [mList, sList] = await Promise.all([apiRequest('/api/materials'), apiRequest('/api/subjects')]);
      setMaterials(mList);
      setSubjects(sList);
      if (!subjectId && sList.length > 0) setSubjectId(String(sList[0].id));
    } catch (e) {
      setError(e.message);
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function handleUpload(e) {
    e.preventDefault();
    if (!file) {
      setError('Please select a file');
      return;
    }
    setError('');
    setMsg('');
    try {
      const fd = new FormData();
      fd.append('subjectId', subjectId);
      fd.append('classLevel', classLevel);
      fd.append('title', title);
      fd.append('file', file);
      await apiUpload('/api/materials', fd);
      setTitle('');
      setFile(null);
      setMsg('Study material uploaded.');
      load();
    } catch (e) {
      setError(e.message);
    }
  }

  async function handleDownload(id) {
    try {
      const res = await apiRequest(`/api/materials/${id}/download-url`);
      window.open(res.url, '_blank');
    } catch (e) {
      setError(e.message);
    }
  }

  async function handleDelete(id) {
    if (!confirm('Delete this material?')) return;
    try {
      await apiRequest(`/api/materials/${id}`, { method: 'DELETE' });
      setMsg('Material deleted.');
      load();
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">Syllabus & Study Materials</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {msg && <div className="alert alert-success">{msg}</div>}

      <div className="card">
        <h2>Upload Study Material</h2>
        <form className="form-grid" onSubmit={handleUpload}>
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
            <label>Title</label>
            <input value={title} onChange={(e) => setTitle(e.target.value)} required placeholder="Chapter 1 Notes" />
          </div>
          <div className="form-group">
            <label>File (PDF / Doc)</label>
            <input type="file" onChange={(e) => setFile(e.target.files[0])} required />
          </div>
          <button className="btn btn-primary">Upload Material</button>
        </form>
      </div>

      <div className="card">
        <h2>Uploaded Materials</h2>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Title</th>
                <th>Subject</th>
                <th>Class</th>
                <th>Uploaded By</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {materials.map((m) => (
                <tr key={m.id}>
                  <td><strong>{m.title}</strong></td>
                  <td>{m.subjectCode} - {m.subjectName}</td>
                  <td>Class {m.classLevel}</td>
                  <td>{m.uploadedByName}</td>
                  <td className="actions-row">
                    <button className="btn btn-secondary btn-sm" onClick={() => handleDownload(m.id)}>Download</button>
                    <button className="btn btn-danger btn-sm" onClick={() => handleDelete(m.id)}>Delete</button>
                  </td>
                </tr>
              ))}
              {materials.length === 0 && <tr><td colSpan="5">No study materials yet.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
