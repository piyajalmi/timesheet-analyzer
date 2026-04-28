import { useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { loginUser } from "../services/api";

const Login = () => {
  const [formData, setFormData] = useState({ email: "", password: "" });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const { login } = useAuth();
  const navigate = useNavigate();

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      const response = await loginUser(formData);
      login(response.data);
      if (response.data.role === "ADMIN") {
        navigate("/admin/dashboard");
      } else {
        navigate("/contributor/dashboard");
      }
    } catch (err) {
      setError(err.response?.data || "Invalid email or password");
    } finally {
      setLoading(false);
    }
  };

  return (
    // Full screen centered layout
    <div className="min-vh-100 d-flex align-items-center 
                    justify-content-center bg-light">

      {/* Card */}
      <div className="bg-white rounded-3 p-4 shadow-sm" 
           style={{ width: "100%", maxWidth: 400 }}>

        {/* Logo + brand */}
        <div className="d-flex align-items-center gap-2 mb-4">
          <div className="rounded-2 d-flex align-items-center 
                          justify-content-center bg-primary"
               style={{ width: 36, height: 36 }}>
            <svg viewBox="0 0 20 20" 
                 style={{ width: 18, height: 18, fill: "white" }}>
              <path d="M9 2a1 1 0 000 2h2a1 1 0 100-2H9z" />
              <path fillRule="evenodd" d="M4 5a2 2 0 012-2 3 3 0 003 3h2a3 3 0 003-3 2 2 0 012 2v11a2 2 0 01-2 2H6a2 2 0 01-2-2V5z" />
            </svg>
          </div>
          <span className="fw-500 text-dark" style={{ fontSize: 14 }}>
            Timesheet Analyzer
          </span>
        </div>

        {/* Heading */}
        <h5 className="fw-semibold text-dark mb-1">Welcome back</h5>
        <p className="text-secondary mb-4" style={{ fontSize: 13 }}>
          Sign in to your account
        </p>

        {/* Error alert */}
        {error && (
          <div className="alert alert-danger py-2 px-3 mb-3" 
               style={{ fontSize: 13 }}>
            {error}
          </div>
        )}

        {/* Form */}
        <form onSubmit={handleSubmit}>

          {/* Email */}
          <div className="mb-3">
            <label className="form-label fw-semibold text-secondary"
                   style={{ fontSize: 12 }}>
              Email address
            </label>
            <input
              type="email"
              name="email"
              value={formData.email}
              onChange={handleChange}
              required
              placeholder="piya@company.com"
              className="form-control"
              style={{ fontSize: 13 }}
            />
          </div>

          {/* Password */}
          <div className="mb-4">
            <label className="form-label fw-semibold text-secondary"
                   style={{ fontSize: 12 }}>
              Password
            </label>
            <input
              type="password"
              name="password"
              value={formData.password}
              onChange={handleChange}
              required
              placeholder="••••••••"
              className="form-control"
              style={{ fontSize: 13 }}
            />
          </div>

          {/* Submit button */}
          <button
            type="submit"
            disabled={loading}
            className="btn btn-primary w-100"
            style={{ fontSize: 13 }}
          >
            {loading ? "Signing in..." : "Sign in"}
          </button>
        </form>

        {/* Divider */}
        <div className="d-flex align-items-center gap-2 my-3">
          <hr className="flex-grow-1 m-0" />
          <span className="text-secondary" style={{ fontSize: 11 }}>or</span>
          <hr className="flex-grow-1 m-0" />
        </div>

        {/* Register link */}
        <p className="text-center text-secondary mb-0" style={{ fontSize: 12 }}>
          No account yet?{" "}
          <Link to="/register" className="text-primary text-decoration-none">
            Register here
          </Link>
        </p>

      </div>
    </div>
  );
};

export default Login;