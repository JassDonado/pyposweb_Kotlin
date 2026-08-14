import { useEffect, useState } from "react";
import { api } from "../services/api";

function Proveedores() {
    const [proveedores, setProveedores] = useState([]);
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(true);

    const [editando, setEditando] = useState(null);
    const [form, setForm] = useState({
        nombre: "",
        contacto: "",
        telefono: "",
        email: "",
        direccion: ""
    });

    const cargar = () => {
        api.get("/proveedores")
            .then((data) => setProveedores(data || []))
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    };

    useEffect(() => {
        cargar();
    }, []);

    const iniciarEdicion = (proveedor) => {
        setEditando(proveedor.id);
        setForm({
            nombre: proveedor.nombre,
            contacto: proveedor.contacto || "",
            telefono: proveedor.telefono || "",
            email: proveedor.email || "",
            direccion: proveedor.direccion || ""
        });
    };

    const limpiarForm = () => {
        setEditando(null);
        setForm({ nombre: "", contacto: "", telefono: "", email: "", direccion: "" });
    };

    const guardar = async (e) => {
        e.preventDefault();

        const body = {
            nombre: form.nombre,
            contacto: form.contacto || null,
            telefono: form.telefono || null,
            email: form.email || null,
            direccion: form.direccion || null
        };

        try {
            if (editando) {
                await api.put(`/proveedores/${editando}`, body);
            } else {
                await api.post("/proveedores", body);
            }
            limpiarForm();
            await cargar();
        } catch (err) {
            setError(err.message);
        }
    };

    const eliminar = async (proveedor) => {
        if (!window.confirm(`¿Eliminar a "${proveedor.nombre}"?`)) return;
        try {
            await api.delete(`/proveedores/${proveedor.id}`);
            await cargar();
        } catch (err) {
            setError(err.message);
        }
    };

    return (
        <div className="page">
            <div className="page-header">
                <h1>Proveedores</h1>
                {editando && (
                    <div className="page-actions">
                        <button className="btn btn-ghost" onClick={limpiarForm}>
                            Cancelar edición
                        </button>
                    </div>
                )}
            </div>

            <p className="page-subtitle">Gestión de proveedores</p>

            {error && <div className="alert alert-error">{error}</div>}

            <div className="card">
                <h2>{editando ? `Editando proveedor #${editando}` : "Nuevo proveedor"}</h2>
                <form onSubmit={guardar} className="form form-grid">
                    <div className="form-field">
                        <label>Nombre</label>
                        <input
                            type="text"
                            value={form.nombre}
                            onChange={(e) => setForm({ ...form, nombre: e.target.value })}
                            required
                        />
                    </div>

                    <div className="form-field">
                        <label>Contacto</label>
                        <input
                            type="text"
                            value={form.contacto}
                            onChange={(e) => setForm({ ...form, contacto: e.target.value })}
                        />
                    </div>

                    <div className="form-field">
                        <label>Teléfono</label>
                        <input
                            type="text"
                            value={form.telefono}
                            onChange={(e) => setForm({ ...form, telefono: e.target.value })}
                        />
                    </div>

                    <div className="form-field">
                        <label>Email</label>
                        <input
                            type="email"
                            value={form.email}
                            onChange={(e) => setForm({ ...form, email: e.target.value })}
                        />
                    </div>

                    <div className="form-field form-field-full">
                        <label>Dirección</label>
                        <input
                            type="text"
                            value={form.direccion}
                            onChange={(e) => setForm({ ...form, direccion: e.target.value })}
                        />
                    </div>

                    <button type="submit" className="btn btn-primary">
                        {editando ? "Guardar cambios" : "Crear proveedor"}
                    </button>
                </form>
            </div>

            {loading ? (
                <p>Cargando…</p>
            ) : proveedores.length === 0 ? (
                <p className="empty">No hay proveedores.</p>
            ) : (
                <div className="card">
                    <table className="table">
                        <thead>
                            <tr>
                                <th>Nombre</th>
                                <th>Contacto</th>
                                <th>Teléfono</th>
                                <th>Email</th>
                                <th>Acciones</th>
                            </tr>
                        </thead>
                        <tbody>
                            {proveedores.map((proveedor) => (
                                <tr key={proveedor.id}>
                                    <td>{proveedor.nombre}</td>
                                    <td>{proveedor.contacto || "—"}</td>
                                    <td>{proveedor.telefono || "—"}</td>
                                    <td>{proveedor.email || "—"}</td>
                                    <td className="cell-actions">
                                        <button
                                            className="btn btn-ghost btn-sm"
                                            onClick={() => iniciarEdicion(proveedor)}
                                        >
                                            Editar
                                        </button>
                                        <button
                                            className="btn btn-danger btn-sm"
                                            onClick={() => eliminar(proveedor)}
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

export default Proveedores;
