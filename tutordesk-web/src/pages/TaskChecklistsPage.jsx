import { useEffect, useState } from 'react';
import { apiRequest } from '../api';
import { useAuth } from '../context/AuthContext';
import { useHierarchy } from '../context/HierarchyContext';

const STATUS_BADGE = {
  PENDING: 'badge badge-yellow',
  COMPLETED: 'badge badge-blue',
  VERIFIED: 'badge badge-green',
};

export default function TaskChecklistsPage() {
  const { user } = useAuth();
  const { config, roleLabel } = useHierarchy();

  const [tasks, setTasks] = useState([]);
  const [branches, setBranches] = useState([]);
  const [managers, setManagers] = useState([]);
  const [teachers, setTeachers] = useState([]);

  const [filterBranchId, setFilterBranchId] = useState('');
  const [filterStatus, setFilterStatus] = useState('');

  const [checklistGroup, setChecklistGroup] = useState('General');
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [branchId, setBranchId] = useState('');
  const [targetRole, setTargetRole] = useState('TEACHER');
  const [assignedToUserId, setAssignedToUserId] = useState('');
  const [dueDate, setDueDate] = useState('');

  const [notesByTask, setNotesByTask] = useState({});
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const isOwner = user?.role === 'OWNER';
  const isManager = user?.role === 'MANAGER';

  async function loadTasks() {
    const params = new URLSearchParams();
    if (isOwner && filterBranchId) params.set('branchId', filterBranchId);
    if (filterStatus) params.set('status', filterStatus);
    const qs = params.toString() ? `?${params.toString()}` : '';
    const data = await apiRequest(`/api/checklists${qs}`);
    setTasks(data);
  }

  async function loadOwnerLookups() {
    const [bList, mList, tList] = await Promise.all([
      apiRequest('/api/branches'),
      apiRequest('/api/managers'),
      apiRequest('/api/teachers'),
    ]);
    setBranches(bList);
    setManagers(mList.filter((m) => m.active));
    setTeachers(tList.filter((t) => t.active));
  }

  useEffect(() => {
    setError('');
    loadTasks().catch((e) => setError(e.message));
  }, [filterBranchId, filterStatus]);

  useEffect(() => {
    if (isOwner) {
      loadOwnerLookups().catch((e) => setError(e.message));
    }
  }, [isOwner]);

  const availableAssignees = (() => {
    if (!branchId) return [];
    const bId = Number(branchId);
    if (targetRole === 'MANAGER') {
      return managers
        .filter((m) => m.branchId === bId)
        .map((m) => ({ userId: m.id, name: m.fullName }));
    }
    return teachers
      .filter((t) => t.branchId === bId)
      .map((t) => ({ userId: t.userId, name: t.fullName }));
  })();

  async function handleCreate(e) {
    e.preventDefault();
    setError('');
    setSuccess('');
    try {
      const created = await apiRequest('/api/checklists', {
        method: 'POST',
        body: JSON.stringify({
          checklistGroup: checklistGroup || 'General',
          title,
          description: description || null,
          branchId: branchId ? Number(branchId) : null,
          targetRole,
          assignedToUserId: assignedToUserId ? Number(assignedToUserId) : null,
          dueDate: dueDate || null,
        }),
      });
      setTitle('');
      setDescription('');
      setAssignedToUserId('');
      setDueDate('');
      setSuccess(`Added ${created.length} checklist task(s).`);
      await loadTasks();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleComplete(taskId) {
    setError('');
    setSuccess('');
    try {
      await apiRequest(`/api/checklists/${taskId}/complete`, {
        method: 'PATCH',
        body: JSON.stringify({ completionNote: notesByTask[taskId] || null }),
      });
      setSuccess('Task marked as completed and sent for verification.');
      await loadTasks();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleVerify(taskId) {
    setError('');
    setSuccess('');
    try {
      await apiRequest(`/api/checklists/${taskId}/verify`, { method: 'PATCH' });
      setSuccess('Task verified.');
      await loadTasks();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleReopen(taskId) {
    setError('');
    setSuccess('');
    try {
      await apiRequest(`/api/checklists/${taskId}/reopen`, { method: 'PATCH' });
      setSuccess('Task reopened as PENDING.');
      await loadTasks();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleDelete(taskId) {
    setError('');
    setSuccess('');
    try {
      await apiRequest(`/api/checklists/${taskId}`, { method: 'DELETE' });
      setSuccess('Checklist task deleted.');
      await loadTasks();
    } catch (err) {
      setError(err.message);
    }
  }

  function canComplete(task) {
    return task.status === 'PENDING' && task.targetRole === user?.role;
  }

  function canVerify(task) {
    if (task.status !== 'COMPLETED') return false;
    if (isOwner) return true;
    if (isManager && task.targetRole === 'TEACHER') return true;
    return false;
  }

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">Task Checklists</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      {isOwner && (
        <div className="card">
          <h2>Add Checklist Task ({config.level1} → Lower Hierarchy)</h2>
          <form onSubmit={handleCreate} className="form-grid">
            <div className="form-group">
              <label>Checklist Group</label>
              <input
                value={checklistGroup}
                onChange={(e) => setChecklistGroup(e.target.value)}
                placeholder="e.g. Daily Opening"
                required
              />
            </div>

            <div className="form-group">
              <label>Task Title</label>
              <input
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                placeholder="e.g. Submit safety log"
                required
              />
            </div>

            <div className="form-group">
              <label>Description</label>
              <input
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                placeholder="Optional instructions"
              />
            </div>

            <div className="form-group">
              <label>Target {config.unit}</label>
              <select
                value={branchId}
                onChange={(e) => {
                  setBranchId(e.target.value);
                  setAssignedToUserId('');
                }}
              >
                <option value="">All Active {config.unitPlural}</option>
                {branches.map((b) => (
                  <option key={b.id} value={b.id}>
                    {b.name}
                  </option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label>Target Level</label>
              <select
                value={targetRole}
                onChange={(e) => {
                  setTargetRole(e.target.value);
                  setAssignedToUserId('');
                }}
              >
                <option value="TEACHER">Level 3 — {config.level3}</option>
                <option value="MANAGER">Level 2 — {config.level2}</option>
              </select>
            </div>

            <div className="form-group">
              <label>Specific Person (Optional)</label>
              <select
                value={assignedToUserId}
                onChange={(e) => setAssignedToUserId(e.target.value)}
                disabled={!branchId}
              >
                <option value="">Any {roleLabel(targetRole)} in {config.unit}</option>
                {availableAssignees.map((a) => (
                  <option key={a.userId} value={a.userId}>
                    {a.name}
                  </option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label>Due Date</label>
              <input type="date" value={dueDate} onChange={(e) => setDueDate(e.target.value)} />
            </div>

            <button className="btn btn-primary" type="submit">
              Add Task
            </button>
          </form>
        </div>
      )}

      <div className="card">
        <div className="page-header" style={{ marginBottom: '12px' }}>
          <h2 style={{ marginBottom: 0 }}>Checklist Items ({tasks.length})</h2>
          <div className="actions-row">
            {isOwner && (
              <select value={filterBranchId} onChange={(e) => setFilterBranchId(e.target.value)}>
                <option value="">All {config.unitPlural}</option>
                {branches.map((b) => (
                  <option key={b.id} value={b.id}>
                    {b.name}
                  </option>
                ))}
              </select>
            )}
            <select value={filterStatus} onChange={(e) => setFilterStatus(e.target.value)}>
              <option value="">All Statuses</option>
              <option value="PENDING">PENDING</option>
              <option value="COMPLETED">COMPLETED</option>
              <option value="VERIFIED">VERIFIED</option>
            </select>
          </div>
        </div>

        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Group</th>
                <th>Task</th>
                <th>{config.unit}</th>
                <th>Assigned To</th>
                <th>Due</th>
                <th>Status</th>
                <th>Audit Trail</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {tasks.map((task) => (
                <tr key={task.id}>
                  <td><span className="badge">{task.checklistGroup}</span></td>
                  <td>
                    <strong>{task.title}</strong>
                    {task.description && (
                      <div style={{ fontSize: '12px', color: '#64748b' }}>{task.description}</div>
                    )}
                    {task.completionNote && (
                      <div style={{ fontSize: '12px', color: '#1d4ed8', marginTop: '2px' }}>
                        Note: {task.completionNote}
                      </div>
                    )}
                  </td>
                  <td>{task.branchName}</td>
                  <td>
                    <span className="badge badge-blue">{roleLabel(task.targetRole)}</span>
                    {task.assignedToName && (
                      <div style={{ fontSize: '12px', marginTop: '3px' }}>{task.assignedToName}</div>
                    )}
                  </td>
                  <td>{task.dueDate || '—'}</td>
                  <td>
                    <span className={STATUS_BADGE[task.status] || 'badge'}>{task.status}</span>
                  </td>
                  <td style={{ fontSize: '12px', color: '#475569' }}>
                    {task.completedByName && <div>Done by: {task.completedByName}</div>}
                    {task.verifiedByName && <div>Verified by: {task.verifiedByName}</div>}
                    {!task.completedByName && !task.verifiedByName && 'Awaiting completion'}
                  </td>
                  <td>
                    <div className="actions-row">
                      {canComplete(task) && (
                        <>
                          <input
                            type="text"
                            style={{ width: '140px', padding: '4px 8px', fontSize: '12px' }}
                            placeholder="Note (optional)"
                            value={notesByTask[task.id] || ''}
                            onChange={(e) =>
                              setNotesByTask((prev) => ({ ...prev, [task.id]: e.target.value }))
                            }
                          />
                          <button
                            className="btn btn-primary btn-sm"
                            onClick={() => handleComplete(task.id)}
                          >
                            Mark Complete
                          </button>
                        </>
                      )}
                      {canVerify(task) && (
                        <>
                          <button
                            className="btn btn-success btn-sm"
                            onClick={() => handleVerify(task.id)}
                          >
                            Verify
                          </button>
                          <button
                            className="btn btn-secondary btn-sm"
                            onClick={() => handleReopen(task.id)}
                          >
                            Reopen
                          </button>
                        </>
                      )}
                      {isOwner && (
                        <button
                          className="btn btn-danger btn-sm"
                          onClick={() => handleDelete(task.id)}
                        >
                          Delete
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
              {tasks.length === 0 && (
                <tr>
                  <td colSpan="8">No checklist tasks found.</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
