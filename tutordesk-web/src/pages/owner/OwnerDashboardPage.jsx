import { useEffect, useState } from 'react';
import { apiRequest } from '../../api';
import { useHierarchy } from '../../context/HierarchyContext';

export default function OwnerDashboardPage() {
  const { config, presetKey, presets, applyPreset, updateLabels, resetConfig } = useHierarchy();
  const [stats, setStats] = useState(null);
  const [error, setError] = useState('');
  const [savedMsg, setSavedMsg] = useState('');

  useEffect(() => {
    apiRequest('/api/dashboard/owner').then(setStats).catch((e) => setError(e.message));
  }, []);

  function handlePresetChange(key) {
    applyPreset(key);
    setSavedMsg(`Switched hierarchy preset to "${presets[key].name}".`);
  }

  function handleFieldChange(field, value) {
    updateLabels({ [field]: value });
    setSavedMsg('Updated custom hierarchy labels.');
  }

  if (error) return <div className="alert alert-error">{error}</div>;
  if (!stats) return <p>Loading dashboard...</p>;

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">{config.level1} Dashboard</h1>
      </div>

      {savedMsg && <div className="alert alert-success">{savedMsg}</div>}

      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-label">Active {config.unitPlural}</div>
          <div className="stat-value">{stats.activeBranches}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Active {config.level2}s</div>
          <div className="stat-value">{stats.activeManagers}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Total {config.memberPlural}</div>
          <div className="stat-value">{stats.totalStudents}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Master {config.trackPlural}</div>
          <div className="stat-value">{stats.totalSubjects}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Shares Pending Verification</div>
          <div className="stat-value">{stats.pendingVerificationShares}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Verified Share Revenue</div>
          <div className="stat-value">₹{Number(stats.verifiedSharesTotal || 0).toFixed(2)}</div>
        </div>
      </div>

      <div className="card">
        <div className="page-header" style={{ marginBottom: '12px' }}>
          <h2 style={{ marginBottom: 0 }}>Adaptarchy — 3-Level Hierarchy Setup</h2>
          <button
            className="btn btn-secondary btn-sm"
            type="button"
            onClick={() => {
              resetConfig();
              setSavedMsg('Reset hierarchy labels to Adaptarchy default.');
            }}
          >
            Reset Default
          </button>
        </div>

        <p style={{ marginBottom: '12px', color: '#475569', fontSize: '14px' }}>
          Choose a domain preset or customize the 3-level hierarchy terms (Level 1 → Level 2 → Level 3) for your organization.
        </p>

        <div className="actions-row" style={{ marginBottom: '16px' }}>
          {Object.entries(presets).map(([key, preset]) => (
            <button
              key={key}
              type="button"
              className={`btn btn-sm ${presetKey === key ? 'btn-primary' : 'btn-secondary'}`}
              onClick={() => handlePresetChange(key)}
            >
              {preset.name}
            </button>
          ))}
        </div>

        <div className="form-grid">
          <div className="form-group">
            <label>Level 1 (Top Role)</label>
            <input value={config.level1} onChange={(e) => handleFieldChange('level1', e.target.value)} />
          </div>
          <div className="form-group">
            <label>Level 2 (Middle Role)</label>
            <input value={config.level2} onChange={(e) => handleFieldChange('level2', e.target.value)} />
          </div>
          <div className="form-group">
            <label>Level 3 (Ground Role)</label>
            <input value={config.level3} onChange={(e) => handleFieldChange('level3', e.target.value)} />
          </div>
          <div className="form-group">
            <label>Unit (Singular / Plural)</label>
            <div className="actions-row">
              <input
                style={{ width: '48%' }}
                value={config.unit}
                onChange={(e) => handleFieldChange('unit', e.target.value)}
              />
              <input
                style={{ width: '48%' }}
                value={config.unitPlural}
                onChange={(e) => handleFieldChange('unitPlural', e.target.value)}
              />
            </div>
          </div>
          <div className="form-group">
            <label>Member (Singular / Plural)</label>
            <div className="actions-row">
              <input
                style={{ width: '48%' }}
                value={config.member}
                onChange={(e) => handleFieldChange('member', e.target.value)}
              />
              <input
                style={{ width: '48%' }}
                value={config.memberPlural}
                onChange={(e) => handleFieldChange('memberPlural', e.target.value)}
              />
            </div>
          </div>
          <div className="form-group">
            <label>Group / Track (Plural)</label>
            <div className="actions-row">
              <input
                style={{ width: '48%' }}
                value={config.groupPlural}
                onChange={(e) => handleFieldChange('groupPlural', e.target.value)}
              />
              <input
                style={{ width: '48%' }}
                value={config.trackPlural}
                onChange={(e) => handleFieldChange('trackPlural', e.target.value)}
              />
            </div>
          </div>
        </div>
      </div>

      <div className="card">
        <h2>Quick Guide</h2>
        <p>
          Create {config.unitPlural.toLowerCase()} under <strong>{config.unitPlural}</strong>, provision{' '}
          <strong>{config.level2}s</strong>, assign verifiable tasks under <strong>Task Checklists</strong>,
          configure <strong>{config.trackPlural}</strong>, and verify payouts under <strong>Share Collection</strong>.
        </p>
      </div>
    </div>
  );
}
