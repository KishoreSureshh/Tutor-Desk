import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useHierarchy } from '../context/HierarchyContext';
import BrandLogo from './BrandLogo';

function getMenuByRole(config) {
  return {
    OWNER: [
      { to: '/owner', label: 'Dashboard', end: true },
      { to: '/owner/checklists', label: 'Task Checklists' },
      { to: '/owner/branches', label: config.unitPlural },
      { to: '/owner/managers', label: `${config.level2}s` },
      { to: '/owner/subjects', label: config.trackPlural },
      { to: '/owner/shares', label: 'Share Collection' },
      { to: '/owner/materials', label: 'Resources & Materials' },
      { to: '/owner/master-tests', label: 'Master Assessments' },
    ],
    MANAGER: [
      { to: '/manager', label: 'Dashboard', end: true },
      { to: '/manager/checklists', label: 'Task Checklists' },
      { to: '/manager/students', label: config.memberPlural },
      { to: '/manager/teachers', label: `${config.level3}s` },
      { to: '/manager/batches', label: `${config.groupPlural} & Schedule` },
      { to: '/manager/teacher-attendance', label: `${config.level3} Attendance` },
      { to: '/manager/salaries', label: `${config.level3} Payroll` },
      { to: '/manager/fees', label: `${config.member} Fees` },
      { to: '/manager/pay-share', label: `Pay Share to ${config.level1}` },
    ],
    TEACHER: [
      { to: '/teacher', label: 'Dashboard', end: true },
      { to: '/teacher/checklists', label: 'Task Checklists' },
      { to: '/teacher/timetable', label: 'My Schedule' },
      { to: '/teacher/batches', label: `My ${config.groupPlural}` },
      { to: '/teacher/attendance', label: `${config.member} Attendance` },
      { to: '/teacher/tests', label: 'Assessments & Scores' },
      { to: '/teacher/my-attendance', label: 'My Attendance & Pay' },
    ],
  };
}

export default function Layout() {
  const { user, logout } = useAuth();
  const { config, roleLabel } = useHierarchy();
  const navigate = useNavigate();

  const menuByRole = getMenuByRole(config);
  const links = menuByRole[user?.role] || [];

  function handleLogout() {
    logout();
    navigate('/login');
  }

  return (
    <div className="app-shell">
      <header className="topbar">
        <div className="topbar-left">
          <div className="brand-lockup">
            <BrandLogo size={30} />
            <span className="brand">{config.appName}</span>
          </div>
          {user?.branchName && <span className="badge badge-blue">{user.branchName}</span>}
        </div>
        <div className="topbar-right">
          <span>{user?.fullName}</span>
          <span className="badge">{roleLabel(user?.role)}</span>
          <button className="btn btn-secondary btn-sm" onClick={handleLogout}>
            Logout
          </button>
        </div>
      </header>

      <div className="app-body">
        <aside className="sidebar">
          {links.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}
            >
              {item.label}
            </NavLink>
          ))}
        </aside>

        <main className="main-content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
