import { useAuth } from "../context/AuthContext";
import { useNavigate } from "react-router-dom";

const Navbar = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate("/login");
  };

  return (
    <nav className="top-navbar">

      {/* Left — Logo + brand */}
      <div className="d-flex align-items-center gap-2">
        <div
          className="rounded-2 d-flex align-items-center justify-content-center bg-primary"
          style={{ width: 32, height: 32 }}
        >
          <svg viewBox="0 0 20 20" style={{ width: 16, height: 16, fill: "white" }}>
            <path d="M9 2a1 1 0 000 2h2a1 1 0 100-2H9z" />
            <path fillRule="evenodd" d="M4 5a2 2 0 012-2 3 3 0 003 3h2a3 3 0 003-3 2 2 0 012 2v11a2 2 0 01-2 2H6a2 2 0 01-2-2V5z" />
          </svg>
        </div>
        <span style={{ fontSize: 14, fontWeight: 500, color: "white" }}>
          Timesheet Analyzer
        </span>
      </div>

      {/* Right — role + name + logout */}
      <div className="d-flex align-items-center gap-3">

        {/* Role badge */}
        <span
          style={{
            fontSize: 11,
            color: "#94a3b8",
            background: "#2d3548",
            borderRadius: 4,
            padding: "3px 10px",
          }}
        >
          {user?.role}
        </span>

        {/* Name + avatar */}
        <div className="d-flex align-items-center gap-2">
          <div
            style={{
              width: 30,
              height: 30,
              borderRadius: "50%",
              background: "#3b82f6",
              display: "flex",
              alignItems: "center",
              justifyContent: "center",
              fontSize: 12,
              fontWeight: 500,
              color: "white",
            }}
          >
            {user?.name?.charAt(0).toUpperCase()}
          </div>
          <span style={{ fontSize: 13, color: "#e2e8f0" }}>
            {user?.name}
          </span>
        </div>

        {/* Logout button */}
        <button
          onClick={handleLogout}
          style={{
            fontSize: 12,
            color: "#94a3b8",
            background: "transparent",
            border: "0.5px solid #2d3548",
            borderRadius: 4,
            padding: "4px 10px",
            cursor: "pointer",
          }}
        >
          Logout
        </button>

      </div>
    </nav>
  );
};

export default Navbar;