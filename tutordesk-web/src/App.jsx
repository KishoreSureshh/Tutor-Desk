import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { HierarchyProvider } from './context/HierarchyContext';
import Layout from './components/Layout';
import LoginPage from './pages/LoginPage';
import ResetPasswordPage from './pages/ResetPasswordPage';
import TaskChecklistsPage from './pages/TaskChecklistsPage';

import OwnerDashboardPage from './pages/owner/OwnerDashboardPage';
import BranchesPage from './pages/owner/BranchesPage';
import ManagersPage from './pages/owner/ManagersPage';
import SubjectsPage from './pages/owner/SubjectsPage';
import ShareCollectionPage from './pages/owner/ShareCollectionPage';
import MaterialsPage from './pages/owner/MaterialsPage';
import MasterTestsPage from './pages/owner/MasterTestsPage';

import ManagerDashboardPage from './pages/manager/ManagerDashboardPage';
import StudentsPage from './pages/manager/StudentsPage';
import TeachersPage from './pages/manager/TeachersPage';
import BatchesTimetablePage from './pages/manager/BatchesTimetablePage';
import TeacherAttendancePage from './pages/manager/TeacherAttendancePage';
import TeacherSalaryPage from './pages/manager/TeacherSalaryPage';
import StudentFeesPage from './pages/manager/StudentFeesPage';
import PaySharePage from './pages/manager/PaySharePage';

import TeacherDashboardPage from './pages/teacher/TeacherDashboardPage';
import MyTimetablePage from './pages/teacher/MyTimetablePage';
import MyBatchesPage from './pages/teacher/MyBatchesPage';
import StudentAttendancePage from './pages/teacher/StudentAttendancePage';
import TestsMarksPage from './pages/teacher/TestsMarksPage';
import MyAttendancePage from './pages/teacher/MyAttendancePage';

function HomeRedirect() {
  const { user, loading } = useAuth();
  if (loading) return <p style={{ padding: '24px' }}>Loading...</p>;
  if (!user) return <Navigate to="/login" replace />;
  if (user.mustResetPassword) return <Navigate to="/reset-password" replace />;
  if (user.role === 'OWNER') return <Navigate to="/owner" replace />;
  if (user.role === 'MANAGER') return <Navigate to="/manager" replace />;
  return <Navigate to="/teacher" replace />;
}

function RequireRole({ role, children }) {
  const { user, loading } = useAuth();
  if (loading) return <p style={{ padding: '24px' }}>Loading...</p>;
  if (!user) return <Navigate to="/login" replace />;
  if (user.mustResetPassword) return <Navigate to="/reset-password" replace />;
  if (user.role !== role) return <Navigate to="/" replace />;
  return children;
}

function RequireAuth({ children }) {
  const { user, loading } = useAuth();
  if (loading) return <p style={{ padding: '24px' }}>Loading...</p>;
  if (!user) return <Navigate to="/login" replace />;
  return children;
}

export default function App() {
  return (
    <HierarchyProvider>
      <AuthProvider>
        <BrowserRouter>
        <Routes>
          <Route path="/" element={<HomeRedirect />} />
          <Route path="/login" element={<LoginPage />} />
          <Route
            path="/reset-password"
            element={
              <RequireAuth>
                <ResetPasswordPage />
              </RequireAuth>
            }
          />

          <Route
            path="/owner"
            element={
              <RequireRole role="OWNER">
                <Layout />
              </RequireRole>
            }
          >
            <Route index element={<OwnerDashboardPage />} />
            <Route path="branches" element={<BranchesPage />} />
            <Route path="managers" element={<ManagersPage />} />
            <Route path="subjects" element={<SubjectsPage />} />
            <Route path="shares" element={<ShareCollectionPage />} />
            <Route path="materials" element={<MaterialsPage />} />
            <Route path="master-tests" element={<MasterTestsPage />} />
            <Route path="checklists" element={<TaskChecklistsPage />} />
          </Route>

          <Route
            path="/manager"
            element={
              <RequireRole role="MANAGER">
                <Layout />
              </RequireRole>
            }
          >
            <Route index element={<ManagerDashboardPage />} />
            <Route path="students" element={<StudentsPage />} />
            <Route path="teachers" element={<TeachersPage />} />
            <Route path="batches" element={<BatchesTimetablePage />} />
            <Route path="teacher-attendance" element={<TeacherAttendancePage />} />
            <Route path="salaries" element={<TeacherSalaryPage />} />
            <Route path="fees" element={<StudentFeesPage />} />
            <Route path="pay-share" element={<PaySharePage />} />
            <Route path="checklists" element={<TaskChecklistsPage />} />
          </Route>

          <Route
            path="/teacher"
            element={
              <RequireRole role="TEACHER">
                <Layout />
              </RequireRole>
            }
          >
            <Route index element={<TeacherDashboardPage />} />
            <Route path="timetable" element={<MyTimetablePage />} />
            <Route path="batches" element={<MyBatchesPage />} />
            <Route path="attendance" element={<StudentAttendancePage />} />
            <Route path="tests" element={<TestsMarksPage />} />
            <Route path="my-attendance" element={<MyAttendancePage />} />
            <Route path="checklists" element={<TaskChecklistsPage />} />
          </Route>

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
      </AuthProvider>
    </HierarchyProvider>
  );
}
