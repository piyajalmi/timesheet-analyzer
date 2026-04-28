import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import { useAuth } from "./context/AuthContext";
import Login from "./pages/Login";
import Register from "./pages/Register";
import AdminDashboard from "./pages/admin/Dashboard";
import AdminTasks from "./pages/admin/Tasks";
import NewTask from "./pages/admin/NewTask";
import ContributorDashboard from "./pages/contributor/Dashboard";

const ProtectedRoute = ({ children, role }) => {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" />;
  if (role && user.role !== role) return <Navigate to="/login" />;
  return children;
};

function App() {
  return (
    <BrowserRouter>
      <Routes>
        {/* Public */}
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />

        {/* Admin */}
        <Route path="/admin/dashboard" element={
          <ProtectedRoute role="ADMIN">
            <AdminDashboard />
          </ProtectedRoute>
        } />
        <Route path="/admin/tasks" element={
          <ProtectedRoute role="ADMIN">
            <AdminTasks />
          </ProtectedRoute>
        } />
        <Route path="/admin/tasks/new" element={
          <ProtectedRoute role="ADMIN">
            <NewTask />
          </ProtectedRoute>
        } />

        {/* Contributor */}
        <Route path="/contributor/dashboard" element={
          <ProtectedRoute role="CONTRIBUTOR">
            <ContributorDashboard />
          </ProtectedRoute>
        } />

        {/* Default */}
        <Route path="/" element={<Navigate to="/login" />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;