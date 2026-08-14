import { useEffect, useState } from "react";
import { api } from "../services/api";
import { isAdmin } from "../services/utils";

const ESTADOS = ["DISPONIBLE", "OCUPADA", "RESERVADA"];

const ACCIONES = {
    DISPONIBLE: [
        { estado: "RESERVADA", label: "Reservar", clase: "btn-ghost" },
        { estado: "OCUPADA", label: "Ocupar", clase: "btn-primary" }
    ],
    RESERVADA: [
        { estado: "OCUPADA", label: "Ocupar", clase: "btn-primary" },
        { estado: "DISPONIBLE", label: "Liberar", clase: "btn-ghost" }
    ],
    OCUPADA: [{ estado: "DISPONIBLE", label: "Liberar", clase: "btn-ghost" }]
};

function Mesas() {
    const admin = isAdmin();

    const [mesas, setMesas] = useState([]);
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(true);

    const [form, setForm] = useState({ numero: "", capacidad: 4, estado: "DISPONIBLE" });

    const cargar = () => {
        api.get("/mesas")
            .then((data) => setMesas(data || []))
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    };

    useEffect(() => {
        cargar();
    }, []);

    const cambiarEstado = async (mesa, estado) => {
        try {
            await api.patch(`/mesas/${mesa.id}/estado`, { estado });
            await cargar();
        } catch (err) {
            setError(err.message);
        }
    };

    const crearMesa = async (e) => {
        e.preventDefault();
        try {
            await api.post("/mesas", {
                numero: form.numero,
                capacidad: Number(form.capacidad),
                estado: form.estado
            });
            setForm({ numero: "", capacidad: 4, estado: "DISPONIBLE" });
            await cargar();
        } catch (err) {
            setError(err.message);
        }
    };

    const eliminarMesa = async (mesa) => {
        if (!window.confirm(`¿Eliminar la mesa ${mesa.numero}?`)) return;
        try {
            await api.delete(`/mesas/${mesa.id}`);
            await cargar();
        } catch (err) {
            setError(err.message);
        }
    };

    return (
        <div className="page">
            <div className="page-header">
                <h1>Mesas</h1>
                <p className="page-subtitle">Estado del salón en tiempo real</p>
            </div>

            {error && <div className="alert alert-error">{error}</div>}

            {admin && (
                <div className="card">
                    <h2>Nueva mesa</h2>
                    <form onSubmit={crearMesa} className="form form-inline">
                        <div className="form-field">
                            <label>Número</label>
                            <input
                                type="text"
                                value={form.numero}
                                onChange={(e) => setForm({ ...form, numero: e.target.value })}
                                required
                            />
                        </div>

                        <div className="form-field">
                            <label>Capacidad</label>
                            <input
                                type="number"
                                min="1"
                                value={form.capacidad}
                                onChange={(e) => setForm({ ...form, capacidad: e.target.value })}
                                required
                            />
                        </div>

                        <div className="form-field">
                            <label>Estado</label>
                            <select
                                value={form.estado}
                                onChange={(e) => setForm({ ...form, estado: e.target.value })}
                            >
                                {ESTADOS.map((estado) => (
                                    <option key={estado} value={estado}>{estado}</option>
                                ))}
                            </select>
                        </div>

                        <button type="submit" className="btn btn-primary">Crear mesa</button>
                    </form>
                </div>
            )}

            {loading ? (
                <p>Cargando…</p>
            ) : (
                <div className="mesas-grid">
                    {mesas.map((mesa) => (
                        <div key={mesa.id} className={`mesa-card mesa-${mesa.estado.toLowerCase()}`}>
                            <div className="mesa-numero">Mesa {mesa.numero}</div>
                            <div className="mesa-capacidad">{mesa.capacidad} personas</div>

                            <div className="mesa-acciones">
                                {ACCIONES[mesa.estado]?.map((accion) => (
                                    <button
                                        key={accion.estado}
                                        className={`btn ${accion.clase} btn-sm`}
                                        onClick={() => cambiarEstado(mesa, accion.estado)}
                                    >
                                        {accion.label}
                                    </button>
                                ))}

                                {admin && (
                                    <button
                                        className="btn btn-danger btn-sm"
                                        onClick={() => eliminarMesa(mesa)}
                                    >
                                        Eliminar
                                    </button>
                                )}
                            </div>
                        </div>
                    ))}
                </div>
            )}
        </div>
    );
}

export default Mesas;
