import { useEffect, useState } from 'react';
import { apiRequest } from '../../api';

const DAYS = ['MON', 'TUE', 'WED', 'THU', 'FRI', 'SAT', 'SUN'];

export default function BatchesTimetablePage() {
  const [batches, setBatches] = useState([]);
  const [subjects, setSubjects] = useState([]);
  const [teachers, setTeachers] = useState([]);
  const [students, setStudents] = useState([]);
  const [timetables, setTimetables] = useState([]);

  // Batch form
  const [name, setName] = useState('');
  const [classLevel, setClassLevel] = useState('10');
  const [subjectId, setSubjectId] = useState('');
  const [teacherId, setTeacherId] = useState('');
  const [academicYear, setAcademicYear] = useState('2026-27');

  // Enrollment panel
  const [selectedBatchId, setSelectedBatchId] = useState('');
  const [enrolledStudents, setEnrolledStudents] = useState([]);
  const [enrollStudentId, setEnrollStudentId] = useState('');

  // Timetable form
  const [ttBatchId, setTtBatchId] = useState('');
  const [dayOfWeek, setDayOfWeek] = useState('MON');
  const [startTime, setStartTime] = useState('16:00');
  const [endTime, setEndTime] = useState('17:00');

  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  async function loadAll() {
    try {
      const [bList, subList, tList, stList, ttList] = await Promise.all([
        apiRequest('/api/batches'),
        apiRequest('/api/subjects'),
        apiRequest('/api/teachers'),
        apiRequest('/api/students'),
        apiRequest('/api/timetables'),
      ]);
      setBatches(bList);
      setSubjects(subList);
      setTeachers(tList.filter((t) => t.active));
      setStudents(stList);
      setTimetables(ttList);
      if (!subjectId && subList.length) setSubjectId(String(subList[0].id));
      if (!teacherId && tList.length) setTeacherId(String(tList[0].id));
      if (!ttBatchId && bList.length) setTtBatchId(String(bList[0].id));
    } catch (e) {
      setError(e.message);
    }
  }

  useEffect(() => {
    loadAll();
  }, []);

  async function loadEnrolled(batchId) {
    if (!batchId) {
      setEnrolledStudents([]);
      return;
    }
    try {
      setEnrolledStudents(await apiRequest(`/api/batches/${batchId}/students`));
    } catch (e) {
      setError(e.message);
    }
  }

  async function handleCreateBatch(e) {
    e.preventDefault();
    setError('');
    setMsg('');
    try {
      await apiRequest('/api/batches', {
        method: 'POST',
        body: JSON.stringify({
          name,
          classLevel: Number(classLevel),
          subjectId: Number(subjectId),
          teacherId: Number(teacherId),
          academicYear,
        }),
      });
      setName('');
      setMsg('Batch created.');
      loadAll();
    } catch (e) {
      setError(e.message);
    }
  }

  async function handleEnroll(e) {
    e.preventDefault();
    if (!selectedBatchId || !enrollStudentId) return;
    setError('');
    setMsg('');
    try {
      await apiRequest(`/api/batches/${selectedBatchId}/students`, {
        method: 'POST',
        body: JSON.stringify({ studentIds: [Number(enrollStudentId)] }),
      });
      setMsg('Student enrolled in batch.');
      loadEnrolled(selectedBatchId);
      loadAll();
    } catch (e) {
      setError(e.message);
    }
  }

  async function handleRemoveStudent(studentId) {
    try {
      await apiRequest(`/api/batches/${selectedBatchId}/students/${studentId}`, { method: 'DELETE' });
      loadEnrolled(selectedBatchId);
      loadAll();
    } catch (e) {
      setError(e.message);
    }
  }

  async function handleCreateSlot(e) {
    e.preventDefault();
    setError('');
    setMsg('');
    try {
      await apiRequest('/api/timetables', {
        method: 'POST',
        body: JSON.stringify({
          batchId: Number(ttBatchId),
          dayOfWeek,
          startTime,
          endTime,
        }),
      });
      setMsg('Timetable slot added.');
      loadAll();
    } catch (e) {
      setError(e.message);
    }
  }

  async function handleDeleteSlot(id) {
    try {
      await apiRequest(`/api/timetables/${id}`, { method: 'DELETE' });
      loadAll();
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">Batches & Timetable</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {msg && <div className="alert alert-success">{msg}</div>}

      <div className="card">
        <h2>Create Batch</h2>
        <form className="form-grid" onSubmit={handleCreateBatch}>
          <div className="form-group">
            <label>Batch Name</label>
            <input value={name} onChange={(e) => setName(e.target.value)} required placeholder="Class 10 Morning Math" />
          </div>
          <div className="form-group">
            <label>Class Level</label>
            <input type="number" min="1" max="12" value={classLevel} onChange={(e) => setClassLevel(e.target.value)} required />
          </div>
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
            <label>Teacher</label>
            <select value={teacherId} onChange={(e) => setTeacherId(e.target.value)} required>
              <option value="">Select Teacher</option>
              {teachers.map((t) => (
                <option key={t.id} value={t.id}>{t.fullName}</option>
              ))}
            </select>
          </div>
          <div className="form-group">
            <label>Academic Year</label>
            <input value={academicYear} onChange={(e) => setAcademicYear(e.target.value)} required />
          </div>
          <button className="btn btn-primary">Create Batch</button>
        </form>
      </div>

      <div className="card">
        <h2>Batches & Student Enrollment</h2>
        <div className="table-wrap" style={{ marginBottom: '16px' }}>
          <table>
            <thead>
              <tr>
                <th>Batch</th>
                <th>Subject</th>
                <th>Teacher</th>
                <th>Class</th>
                <th>Students</th>
                <th>Manage Enrollment</th>
              </tr>
            </thead>
            <tbody>
              {batches.map((b) => (
                <tr key={b.id}>
                  <td><strong>{b.name}</strong></td>
                  <td>{b.subjectCode} - {b.subjectName}</td>
                  <td>{b.teacherName}</td>
                  <td>Class {b.classLevel}</td>
                  <td>{b.studentCount}</td>
                  <td>
                    <button
                      className="btn btn-secondary btn-sm"
                      onClick={() => { setSelectedBatchId(String(b.id)); loadEnrolled(b.id); }}
                    >
                      {selectedBatchId === String(b.id) ? 'Selected' : 'Enroll Students'}
                    </button>
                  </td>
                </tr>
              ))}
              {batches.length === 0 && <tr><td colSpan="6">No batches created yet.</td></tr>}
            </tbody>
          </table>
        </div>

        {selectedBatchId && (
          <div style={{ borderTop: '1px solid #e2e8f0', paddingTop: '14px' }}>
            <h3>Enrolled Students for Batch #{selectedBatchId}</h3>
            <form className="form-grid" onSubmit={handleEnroll} style={{ marginBottom: '12px' }}>
              <div className="form-group">
                <label>Add Student</label>
                <select value={enrollStudentId} onChange={(e) => setEnrollStudentId(e.target.value)} required>
                  <option value="">-- Choose Student --</option>
                  {students.map((s) => (
                    <option key={s.id} value={s.id}>{s.fullName} (Class {s.classLevel})</option>
                  ))}
                </select>
              </div>
              <button className="btn btn-success">Enroll Student</button>
            </form>
            <div className="actions-row">
              {enrolledStudents.map((s) => (
                <span key={s.id} className="checkbox-item">
                  {s.fullName}
                  <button type="button" className="btn btn-danger btn-sm" onClick={() => handleRemoveStudent(s.id)}>x</button>
                </span>
              ))}
              {enrolledStudents.length === 0 && <p>No students enrolled yet.</p>}
            </div>
          </div>
        )}
      </div>

      <div className="card">
        <h2>Weekly Timetable</h2>
        <form className="form-grid" onSubmit={handleCreateSlot} style={{ marginBottom: '16px' }}>
          <div className="form-group">
            <label>Batch</label>
            <select value={ttBatchId} onChange={(e) => setTtBatchId(e.target.value)} required>
              <option value="">Select Batch</option>
              {batches.map((b) => (
                <option key={b.id} value={b.id}>{b.name} ({b.teacherName})</option>
              ))}
            </select>
          </div>
          <div className="form-group">
            <label>Day</label>
            <select value={dayOfWeek} onChange={(e) => setDayOfWeek(e.target.value)}>
              {DAYS.map((d) => <option key={d} value={d}>{d}</option>)}
            </select>
          </div>
          <div className="form-group">
            <label>Start Time</label>
            <input type="time" value={startTime} onChange={(e) => setStartTime(e.target.value)} required />
          </div>
          <div className="form-group">
            <label>End Time</label>
            <input type="time" value={endTime} onChange={(e) => setEndTime(e.target.value)} required />
          </div>
          <button className="btn btn-primary">Add Slot</button>
        </form>

        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Day</th>
                <th>Time</th>
                <th>Batch</th>
                <th>Subject</th>
                <th>Teacher</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {timetables.map((tt) => (
                <tr key={tt.id}>
                  <td><span className="badge badge-blue">{tt.dayOfWeek}</span></td>
                  <td>{tt.startTime} - {tt.endTime}</td>
                  <td>{tt.batchName}</td>
                  <td>{tt.subjectName}</td>
                  <td>{tt.teacherName}</td>
                  <td>
                    <button className="btn btn-danger btn-sm" onClick={() => handleDeleteSlot(tt.id)}>Delete</button>
                  </td>
                </tr>
              ))}
              {timetables.length === 0 && <tr><td colSpan="6">No timetable slots yet.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
