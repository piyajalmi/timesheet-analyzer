import { createContext, useContext, useState } from "react";

// Step 1 — Create the context (the shared whiteboard)
const AuthContext = createContext();

// Step 2 — Create the provider (the whiteboard manager)
export const AuthProvider = ({ children }) => {

  const [user, setUser] = useState(() => {
    // Load user from localStorage on page refresh
    const token = localStorage.getItem("token");
    const role = localStorage.getItem("role");
    const name = localStorage.getItem("name");
    if (token) return { token, role, name };
    return null;
  });

  const login = (data) => {
    // Save to localStorage
    localStorage.setItem("token", data.token);
    localStorage.setItem("role", data.role);
    localStorage.setItem("name", data.name);
    // Save to state
    setUser(data);
  };

  const logout = () => {
    // Clear localStorage
    localStorage.removeItem("token");
    localStorage.removeItem("role");
    localStorage.removeItem("name");
    // Clear state
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
};

// Step 3 — Custom hook to use auth anywhere
export const useAuth = () => useContext(AuthContext);