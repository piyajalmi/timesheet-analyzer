import { NavLink } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

const Sidebar = () => {
  const { user } = useAuth();

  return (
    <div className="sidebar">

      {/* Admin menu */}
      {user?.role === "ADMIN" && (
        <>
          <div className="sidebar-section">Main</div>

          <NavLink
            to="/admin/dashboard"
            className={({ isActive }) =>
              "sidebar-item" + (isActive ? " active" : "")
            }
          >
            {/* Dashboard icon */}
            <svg viewBox="0 0 20 20" style={{ width: 15, height: 15, fill: "currentColor" }}>
              <path d="M3 4a1 1 0 011-1h12a1 1 0 011 1v2a1 1 0 01-1 1H4a1 1 0 01-1-1V4zM3 10a1 1 0 011-1h6a1 1 0 011 1v6a1 1 0 01-1 1H4a1 1 0 01-1-1v-6zM14 9a1 1 0 00-1 1v6a1 1 0 001 1h2a1 1 0 001-1v-6a1 1 0 00-1-1h-2z" />
            </svg>
            Dashboard
          </NavLink>

          <NavLink
            to="/admin/tasks"
            className={({ isActive }) =>
              "sidebar-item" + (isActive ? " active" : "")
            }
          >
            {/* Tasks icon */}
            <svg viewBox="0 0 20 20" style={{ width: 15, height: 15, fill: "currentColor" }}>
              <path fillRule="evenodd" d="M6 2a1 1 0 00-1 1v1H4a2 2 0 00-2 2v10a2 2 0 002 2h12a2 2 0 002-2V6a2 2 0 00-2-2h-1V3a1 1 0 10-2 0v1H7V3a1 1 0 00-1-1zm0 5a1 1 0 000 2h8a1 1 0 100-2H6z" />
            </svg>
            Tasks
          </NavLink>

          <NavLink
            to="/admin/contributors"
            className={({ isActive }) =>
              "sidebar-item" + (isActive ? " active" : "")
            }
          >
            {/* Contributors icon */}
            <svg viewBox="0 0 20 20" style={{ width: 15, height: 15, fill: "currentColor" }}>
              <path d="M9 6a3 3 0 11-6 0 3 3 0 016 0zM17 6a3 3 0 11-6 0 3 3 0 016 0zM12.93 17c.046-.327.07-.66.07-1a6.97 6.97 0 00-1.5-4.33A5 5 0 0119 16v1h-6.07zM6 11a5 5 0 015 5v1H1v-1a5 5 0 015-5z" />
            </svg>
            Contributors
          </NavLink>
        </>
      )}

      {/* Contributor menu */}
      {user?.role === "CONTRIBUTOR" && (
        <>
          <div className="sidebar-section">Main</div>

          <NavLink
            to="/contributor/dashboard"
            className={({ isActive }) =>
              "sidebar-item" + (isActive ? " active" : "")
            }
          >
            <svg viewBox="0 0 20 20" style={{ width: 15, height: 15, fill: "currentColor" }}>
              <path d="M3 4a1 1 0 011-1h12a1 1 0 011 1v2a1 1 0 01-1 1H4a1 1 0 01-1-1V4zM3 10a1 1 0 011-1h6a1 1 0 011 1v6a1 1 0 01-1 1H4a1 1 0 01-1-1v-6zM14 9a1 1 0 00-1 1v6a1 1 0 001 1h2a1 1 0 001-1v-6a1 1 0 00-1-1h-2z" />
            </svg>
            My Tasks
          </NavLink>

          <NavLink
            to="/contributor/history"
            className={({ isActive }) =>
              "sidebar-item" + (isActive ? " active" : "")
            }
          >
            <svg viewBox="0 0 20 20" style={{ width: 15, height: 15, fill: "currentColor" }}>
              <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm1-12a1 1 0 10-2 0v4a1 1 0 00.293.707l2.828 2.829a1 1 0 101.415-1.415L11 9.586V6z" />
            </svg>
            History
          </NavLink>
        </>
      )}

    </div>
  );
};

export default Sidebar;