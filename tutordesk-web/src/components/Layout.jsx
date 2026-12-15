import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import BrandLogo from './BrandLogo';

const MENU_BY_ROLE = {
  OWNER: [
    { to: '/owner', label: 'Dashboard', end: true },
    { to: '/owner/branches', label: 'Branches' },
    { to: '/owner/managers', label: 'Managers' },
    { to: '/owner/subjects', label: 'Subjects' },
    { to: '/owner/shares', label: 'Share Collection' },
    { to: '/owner/materials', label: 'Syllabus & Materials' },
    { to: '/owner/master-tests', label: 'Master Tests' },
  ],
  MANAGER: [
    { to: '/manager', label: 'Dashboard', end: true },
    { to: '/manager/students', label: 'Students' },
    { to: '/manager/teachers', label: 'Teachers' },
    { to: '/manager/batches', label: 'Batches & Timetable' },
    { to: '/manager/teacher-attendance', label: 'Teacher Attendance' },
    { to: '/manager/salaries', label: 'Teacher Salary' },
    { to: '/manager/fees', label: 'Student Fees' },
    { to: '/manager/pay-share', label: 'Pay Share to Owner' },
  ],
  TEACHER: [
    { to: '/teacher', label: 'Dashboard', end: true },
    { to: '/teacher/timetable', label: 'My Timetable' },
    { to: '/teacher/batches', label: 'Batches & Courses' },
    { to: '/teacher/attendance', label: 'Student Attendance' },
    { to: '/teacher/tests', label: 'Tests & Marks' },
    { to: '/teacher/my-attendance', label: 'My Attendance' },
  ],
};

export default function Layout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const links = MENU_BY_ROLE[user?.role] || [];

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
            <span className="brand">TutorDesk</span>
          </div>
          {user?.branchName && <span className="badge badge-blue">{user.branchName}</span>}
        </div>
        <div className="topbar-right">
          <span>{user?.fullName}</span>
          <span className="badge">{user?.role}</span>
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
