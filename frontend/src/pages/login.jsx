import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { login } from "../services/authService";

function Login() {
    const navigate = useNavigate();

    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState("");

    const handleSubmit = async (e) => {
        e.preventDefault();

        setError("");

        try {
            await login(email, password);

            navigate("/");

        } catch (error) {
            setError(error.message);
        }
    };

    return (
        <div className="login-wrap">
            <div className="login-card">
                <h1>POSWEB</h1>

                <h2>Iniciar sesión</h2>

                <form onSubmit={handleSubmit} className="form">
                    <div className="form-field">
                        <label>Email</label>

                        <input
                            type="email"
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            required
                        />
                    </div>

                    <div className="form-field">
                        <label>Contraseña</label>

                        <input
                            type="password"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            required
                        />
                    </div>

                    {error && <div className="alert alert-error">{error}</div>}

                    <button type="submit" className="btn btn-primary btn-block">
                        Iniciar sesión
                    </button>
                </form>
            </div>
        </div>
    );
}

export default Login;
