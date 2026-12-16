import { createContext, useContext, useState } from 'react';

const STORAGE_KEY = 'adaptarchy_hierarchy_v1';

export const HIERARCHY_PRESETS = {
  adaptarchy: {
    name: 'Adaptarchy (3-Level Admin)',
    appName: 'Adaptarchy',
    level1: 'Admin',
    level2: 'Unit Head',
    level3: 'Staff',
    unit: 'Unit',
    unitPlural: 'Units',
    member: 'Member',
    memberPlural: 'Members',
    group: 'Team',
    groupPlural: 'Teams',
    track: 'Department',
    trackPlural: 'Departments',
  },
  corporate: {
    name: 'Corporate / Office',
    appName: 'Adaptarchy',
    level1: 'Director',
    level2: 'Dept Manager',
    level3: 'Executive',
    unit: 'Department',
    unitPlural: 'Departments',
    member: 'Client',
    memberPlural: 'Clients',
    group: 'Project',
    groupPlural: 'Projects',
    track: 'Track',
    trackPlural: 'Tracks',
  },
  education: {
    name: 'School / Tuition',
    appName: 'Adaptarchy',
    level1: 'Owner',
    level2: 'Manager',
    level3: 'Teacher',
    unit: 'Branch',
    unitPlural: 'Branches',
    member: 'Student',
    memberPlural: 'Students',
    group: 'Batch',
    groupPlural: 'Batches',
    track: 'Subject',
    trackPlural: 'Subjects',
  },
  healthcare: {
    name: 'Hospital / Clinic',
    appName: 'Adaptarchy',
    level1: 'Medical Director',
    level2: 'Ward Manager',
    level3: 'Practitioner',
    unit: 'Clinic',
    unitPlural: 'Clinics',
    member: 'Patient',
    memberPlural: 'Patients',
    group: 'Care Group',
    groupPlural: 'Care Groups',
    track: 'Specialty',
    trackPlural: 'Specialties',
  },
};

function loadInitialState() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw);
      if (parsed && parsed.config) {
        return {
          presetKey: parsed.presetKey || 'adaptarchy',
          config: { ...HIERARCHY_PRESETS.adaptarchy, ...parsed.config },
        };
      }
    }
  } catch {
    // Ignore invalid stored config and fall back to default preset
  }
  return { presetKey: 'adaptarchy', config: { ...HIERARCHY_PRESETS.adaptarchy } };
}

const HierarchyContext = createContext(null);

export function HierarchyProvider({ children }) {
  const [state, setState] = useState(loadInitialState);

  function persist(nextState) {
    setState(nextState);
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(nextState));
    } catch {
      // Ignore storage errors
    }
  }

  function applyPreset(key) {
    const preset = HIERARCHY_PRESETS[key];
    if (!preset) return;
    persist({ presetKey: key, config: { ...preset } });
  }

  function updateLabels(partial) {
    persist({
      presetKey: 'custom',
      config: { ...state.config, ...partial },
    });
  }

  function resetConfig() {
    applyPreset('adaptarchy');
  }

  function roleLabel(role) {
    if (role === 'OWNER') return state.config.level1;
    if (role === 'MANAGER') return state.config.level2;
    if (role === 'TEACHER') return state.config.level3;
    return role || '';
  }

  return (
    <HierarchyContext.Provider
      value={{
        config: state.config,
        presetKey: state.presetKey,
        presets: HIERARCHY_PRESETS,
        applyPreset,
        updateLabels,
        resetConfig,
        roleLabel,
      }}
    >
      {children}
    </HierarchyContext.Provider>
  );
}

export function useHierarchy() {
  return useContext(HierarchyContext);
}
