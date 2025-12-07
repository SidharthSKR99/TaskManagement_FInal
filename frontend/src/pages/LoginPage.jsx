import React, { useState } from 'react';
import axios from 'axios';

/**
 * LoginPage Component
 * 
 * Handles user authentication (Login and Registration).
 * Toggles between forms.
 * returns token to parent via onLogin prop.
 */
function LoginPage({ onLogin }) {
    const [isLogin, setIsLogin] = useState(true);

    // Form State
    const [name, setName] = useState("");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [role, setRole] = useState("MEMBER");

    const [error, setError] = useState("");

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError("");

        try {
            if (isLogin) {
                // --- LOGIN FLOW ---
                const res = await axios.post('/api/auth/login', {
                    email,
                    password
                });
                // Expecting { accessToken: "..." }
                onLogin(res.data.accessToken);
            } else {
                // --- REGISTER FLOW ---
                await axios.post('/api/auth/register', {
                    name,
                    email,
                    password,
                    role
                });
                // After register, switch to login or auto-login. Let's switch to login.
                setIsLogin(true);
                alert("Registration successful! Please login.");
            }
        } catch (err) {
            console.error(err);
            setError(err.response?.data?.message || "Authentication failed");
        }
    };

    return (
        <div className="login-container">
            <div className="login-box">
                <h2>{isLogin ? 'Login' : 'Register'}</h2>

                {error && <div className="error-message">{error}</div>}

                <form onSubmit={handleSubmit}>
                    {!isLogin && (
                        <div className="form-group">
                            <label>Name</label>
                            <input
                                type="text"
                                value={name}
                                onChange={e => setName(e.target.value)}
                                required
                            />
                        </div>
                    )}

                    <div className="form-group">
                        <label>Email</label>
                        <input
                            type="email"
                            value={email}
                            onChange={e => setEmail(e.target.value)}
                            required
                        />
                    </div>

                    <div className="form-group">
                        <label>Password</label>
                        <input
                            type="password"
                            value={password}
                            onChange={e => setPassword(e.target.value)}
                            required
                        />
                    </div>

                    {!isLogin && (
                        <div className="form-group">
                            <label>Role</label>
                            <select value={role} onChange={e => setRole(e.target.value)}>
                                <option value="MEMBER">Member</option>
                                <option value="LEADER">Leader</option>
                            </select>
                        </div>
                    )}

                    <button type="submit" className="auth-btn">
                        {isLogin ? 'Login' : 'Register'}
                    </button>
                </form>

                <p className="toggle-auth">
                    {isLogin ? "Don't have an account? " : "Already have an account? "}
                    <span onClick={() => setIsLogin(!isLogin)}>
                        {isLogin ? 'Register' : 'Login'}
                    </span>
                </p>
            </div>
        </div>
    );
}

export default LoginPage;
