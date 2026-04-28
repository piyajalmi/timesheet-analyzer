import { useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import { registerUser } from "../services/api";

const Register = () => {
  const [formData, setFormData] = useState({
    name: "",
    email: "",
    password: "",
    role: "",
  });
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [loading, setLoading] = useState(false);

  const navigate = useNavigate();

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    setLoading(true);
    try {
      await registerUser(formData);
      setSuccess("Account created! Redirecting to login...");
      setTimeout(() => navigate("/login"), 2000);
    } catch (err) {
      setError(err.response?.data || "Registration failed");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-vh-100 d-flex align-items-center
                    justify-content-center bg-light">

      <div className="bg-white rounded-3 p-4 shadow-sm"
           style={{ width: "100%", maxWidth: 400 }}>

        {/* Logo */}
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
          <span className="fw-semibold text-dark"
                style={{ fontSize: 14 }}>
            Timesheet Analyzer
          </span>
        </div>

        {/* Heading */}
        <h5 className="fw-semibold text-dark mb-1">
          Create account
        </h5>
        <p className="text-secondary mb-4" style={{ fontSize: 13 }}>
          Start tracking your team's time
        </p>

        {/* Error */}
        {error && (
          <div className="alert alert-danger py-2 px-3 mb-3"
               style={{ fontSize: 13 }}>
            {error}
          </div>
        )}

        {/* Success */}
        {success && (
          <div className="alert alert-success py-2 px-3 mb-3"
               style={{ fontSize: 13 }}>
            {success}
          </div>
        )}

        {/* Form */}
        <form onSubmit={handleSubmit}>

          {/* Name */}
          <div className="mb-3">
            <label className="form-label fw-semibold text-secondary"
                   style={{ fontSize: 12 }}>
              Full name
            </label>
            <input
              type="text"
              name="name"
              value={formData.name}
              onChange={handleChange}
              required
              placeholder="Piya Jalmi"
              className="form-control"
              style={{ fontSize: 13 }}
            />
          </div>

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
          <div className="mb-3">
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

          {/* Role */}
          <div className="mb-4">
            <label className="form-label fw-semibold text-secondary"
                   style={{ fontSize: 12 }}>
              Role
            </label>
            <select
              name="role"
              value={formData.role}
              onChange={handleChange}
              required
              className="form-select"
              style={{ fontSize: 13 }}
            >
              <option value="">Select your role</option>
              <option value="ADMIN">Admin</option>
              <option value="CONTRIBUTOR">Contributor</option>
            </select>
          </div>

          {/* Submit */}
          <button
            type="submit"
            disabled={loading}
            className="btn btn-primary w-100"
            style={{ fontSize: 13 }}
          >
            {loading ? "Creating account..." : "Create account"}
          </button>

        </form>

        {/* Login link */}
        <p className="text-center text-secondary mt-3 mb-0"
           style={{ fontSize: 12 }}>
          Already have an account?{" "}
          <Link to="/login"
                className="text-primary text-decoration-none">
            Sign in
          </Link>
        </p>

      </div>
    </div>
  );
};

export default Register;