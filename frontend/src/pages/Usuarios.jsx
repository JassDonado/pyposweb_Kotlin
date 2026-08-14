import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../services/api";
import { getUsuario, hasRol } from "../services/utils";

const ROLES = [
    { value: "ADMIN", label: "Administrador" },
    { value: "CAJERO", label: "Cajero" },
    { value: "MESERO", label: "Mesero" }
];

const ROL_LABEL = Object.fromEntries(ROLES.map((r) => [r.value, r.label]));

function Usuarios() {
    const esAdmin = hasRol("ADMIN");
    const usuarioActual = getUsuario();

    const [usuarios, setUsuarios] = useState([]);
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(true);

    const [editando, setEditando] = useState(null);
    const [form, setForm] = useState({
        nombre: "",
        email: "",
        password: "",
        rol: "MESERO"
    });

    const cargar = () => {
        api.get("/usuarios")
            .then((data) => setUsuarios(data || []))
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    };

    useEffect(() => {
        if (esAdmin) cargar();
    }, [esAdmin]);

    if (!esAdmin) {
        return (
            <div className="page">
                <div className="page-header">
                    <h1>Acceso denegado</h1>
                </div>
                <div className="card">
                    <p className="alert alert-error">
                        No tienes permisos para acceder a la gestión de usuarios. Esta
                        pantalla es exclusiva del rol Administrador.
                    </p>
                    <div className="page-actions">
                        <Link to="/" className="btn btn-primary">
                            Volver al inicio
                        </Link>
                    </div>
                </div>
            </div>
        );
    }

    const iniciarEdicion = (usuario) => {
        setEditando(usuario.id);
        setForm({
            nombre: usuario.nombre,
            email: usuario.email,
            password: "",
            rol: usuario.rol
        });
    };

    const limpiarForm = () => {
        setEditando(null);
        setForm({ nombre: "", email: "", password: "", rol: "MESERO" });
    };

    const guardar = async (e) => {
        e.preventDefault();

        const body = {
            nombre: form.nombre,
            email: form.email,
            password: form.password,
            rol: form.rol
        };

        try {
            if (editando) {
                await api.put(`/usuarios/${editando}`, body);
            } else {
                await api.post("/usuarios", body);
            }
            limpiarForm();
            await cargar();
        } catch (err) {
            setError(err.message);
        }
    };

    const toggleActivo = async (usuario) => {
        try {
            await api.patch(`/usuarios/${usuario.id}/estado`);
            await cargar();
        } catch (err) {
            setError(err.message);
        }
    };

    const eliminar = async (usuario) => {
        if (usuarioActual?.usuarioId === usuario.id) {
            setError("No puedes eliminar el usuario con el que iniciaste sesión.");
            return;
        }
        if (!window.confirm(`¿Eliminar al usuario "${usuario.nombre}"?`)) return;
        try {
            await api.delete(`/usuarios/${usuario.id}`);
            await cargar();
        } catch (err) {
            setError(err.message);
        }
    };

    return (
        <div className="page">
            <div className="page-header">
                <h1>Usuarios</h1>
                {editando && (
                    <div className="page-actions">
                        <button className="btn btn-ghost" onClick={limpiarForm}>
                            Cancelar edición
                        </button>
                    </div>
                )}
            </div>

            <p className="page-subtitle">Gestión de usuarios del sistema</p>

            {error && <div className="alert alert-error">{error}</div>}

            <div className="card">
                <h2>{editando ? `Editando usuario #${editando}` : "Nuevo usuario"}</h2>
                <form onSubmit={guardar} className="form form-grid">
                    <div className="form-field">
                        <label>Nombre</label>
                        <input
                            type="text"
                            value={form.nombre}
                            onChange={(e) => setForm({ ...form, nombre: e.target.value })}
                            minLength="2"
                            required
                        />
                    </div>

                    <div className="form-field">
                        <label>Email</label>
                        <input
                            type="email"
                            value={form.email}
                            onChange={(e) => setForm({ ...form, email: e.target.value })}
                            required
                        />
                    </div>

                    <div className="form-field">
                        <label>{editando ? "Nueva contraseña" : "Contraseña"}</label>
                        <input
                            type="password"
                            value={form.password}
                            onChange={(e) => setForm({ ...form, password: e.target.value })}
                            minLength="6"
                            autoComplete="new-password"
                            required
                        />
                    </div>

                    <div className="form-field">
                        <label>Rol</label>
                        <select
                            value={form.rol}
                            onChange={(e) => setForm({ ...form, rol: e.target.value })}
                            disabled={editando === usuarioActual?.usuarioId}
                        >
                            {ROLES.map((rol) => (
                                <option key={rol.value} value={rol.value}>
                                    {rol.label}
                                </option>
                            ))}
                        </select>
                        {editando === usuarioActual?.usuarioId && (
                            <span className="cell-desc">
                                No puedes cambiar tu propio rol.
                            </span>
                        )}
                    </div>

                    <button type="submit" className="btn btn-primary">
                        {editando ? "Guardar cambios" : "Crear usuario"}
                    </button>
                </form>
            </div>

            {loading ? (
                <p>Cargando…</p>
            ) : usuarios.length === 0 ? (
                <p className="empty">No hay usuarios registrados.</p>
            ) : (
                <div className="card">
                    <table className="table">
                        <thead>
                            <tr>
                                <th>Nombre</th>
                                <th>Email</th>
                                <th>Rol</th>
                                <th>Estado</th>
                                <th>Acciones</th>
                            </tr>
                        </thead>
                        <tbody>
                            {usuarios.map((usuario) => (
                                <tr key={usuario.id}>
                                    <td>
                                        {usuario.nombre}
                                        {usuarioActual?.usuarioId === usuario.id && (
                                            <span className="cell-desc"> (tú)</span>
                                        )}
                                    </td>
                                    <td>{usuario.email}</td>
                                    <td>{ROL_LABEL[usuario.rol] || usuario.rol}</td>
                                    <td>
                                        <span
                                            className={`badge ${
                                                usuario.activo ? "badge-success" : "badge-danger"
                                            }`}
                                        >
                                            {usuario.activo ? "Activo" : "Inactivo"}
                                        </span>
                                    </td>
                                    <td className="cell-actions">
                                        <button
                                            className="btn btn-ghost btn-sm"
                                            onClick={() => toggleActivo(usuario)}
                                            disabled={usuarioActual?.usuarioId === usuario.id}
                                            title={
                                                usuarioActual?.usuarioId === usuario.id
                                                    ? "No puedes desactivar tu propio usuario"
                                                    : ""
                                            }
                                        >
                                            {usuario.activo ? "Desactivar" : "Activar"}
                                        </button>
                                        <button
                                            className="btn btn-ghost btn-sm"
                                            onClick={() => iniciarEdicion(usuario)}
                                        >
                                            Editar
                                        </button>
                                        <button
                                            className="btn btn-danger btn-sm"
                                            onClick={() => eliminar(usuario)}
                                            disabled={usuarioActual?.usuarioId === usuario.id}
                                            title={
                                                usuarioActual?.usuarioId === usuario.id
                                                    ? "No puedes eliminar tu propio usuario"
                                                    : ""
                                            }
                                        >
                                            Eliminar
                                        </button>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            )}
        </div>
    );
}

export default Usuarios;
