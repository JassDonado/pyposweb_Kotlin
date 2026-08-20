import { useEffect, useState } from "react";
import { api } from "../services/api";
import { fmtMoney, fmtFecha } from "../services/utils";

function Clientes() {
    const [clientes, setClientes] = useState([]);
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(true);

    const [editando, setEditando] = useState(null);
    const [form, setForm] = useState({
        nombre: "",
        telefono: "",
        email: "",
        direccion: ""
    });

    const [historial, setHistorial] = useState(null);
    const [historialCliente, setHistorialCliente] = useState(null);
    const [cargandoHistorial, setCargandoHistorial] = useState(false);
    const [busqueda, setBusqueda] = useState("");
    const [busquedaActiva, setBusquedaActiva] = useState("");

    const cargar = (q) => {
        const url = q ? `/clientes?q=${encodeURIComponent(q)}` : "/clientes";
        api.get(url)
            .then((data) => setClientes(data || []))
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    };

    useEffect(() => {
        cargar("");
    }, []);

    const buscar = () => {
        setLoading(true);
        setBusquedaActiva(busqueda);
        cargar(busqueda);
    };

    const limpiarBusqueda = () => {
        setBusqueda("");
        setBusquedaActiva("");
        setLoading(true);
        cargar("");
    };

    const iniciarEdicion = (cliente) => {
        setEditando(cliente.id);
        setForm({
            nombre: cliente.nombre,
            telefono: cliente.telefono || "",
            email: cliente.email || "",
            direccion: cliente.direccion || ""
        });
    };

    const limpiarForm = () => {
        setEditando(null);
        setForm({ nombre: "", telefono: "", email: "", direccion: "" });
    };

    const guardar = async (e) => {
        e.preventDefault();

        const body = {
            nombre: form.nombre,
            telefono: form.telefono || null,
            email: form.email || null,
            direccion: form.direccion || null
        };

        try {
            if (editando) {
                await api.put(`/clientes/${editando}`, body);
            } else {
                await api.post("/clientes", body);
            }
            limpiarForm();
            cargar(busquedaActiva);
        } catch (err) {
            setError(err.message);
        }
    };

    const eliminar = async (cliente) => {
        if (!window.confirm(`¿Eliminar a "${cliente.nombre}"?`)) return;
        try {
            await api.delete(`/clientes/${cliente.id}`);
            cargar(busquedaActiva);
        } catch (err) {
            setError(err.message);
        }
    };

    const verHistorial = async (cliente) => {
        setHistorialCliente(cliente);
        setHistorial(null);
        setCargandoHistorial(true);
        try {
            const data = await api.get(`/clientes/${cliente.id}/historial`);
            setHistorial(data);
        } catch (err) {
            setError(err.message);
        } finally {
            setCargandoHistorial(false);
        }
    };

    return (
        <div className="page">
            <div className="page-header">
                <h1>Clientes</h1>
                {editando && (
                    <div className="page-actions">
                        <button className="btn btn-ghost" onClick={limpiarForm}>
                            Cancelar edición
                        </button>
                    </div>
                )}
            </div>

            <p className="page-subtitle">Directorio de clientes</p>

            {error && <div className="alert alert-error">{error}</div>}

            <div className="card">
                <h2>{editando ? `Editando cliente #${editando}` : "Nuevo cliente"}</h2>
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

                    <div className="form-field">
                        <label>Dirección</label>
                        <input
                            type="text"
                            value={form.direccion}
                            onChange={(e) => setForm({ ...form, direccion: e.target.value })}
                        />
                    </div>

                    <button type="submit" className="btn btn-primary">
                        {editando ? "Guardar cambios" : "Crear cliente"}
                    </button>
                </form>
            </div>

            {loading ? (
                <p>Cargando…</p>
            ) : clientes.length === 0 ? (
                <p className="empty">No hay clientes.</p>
            ) : (
                <div className="card">
                    <div className="card-header">
                        <h2>Lista de clientes</h2>
                    </div>
                    <div className="search-bar">
                        <input
                            type="text"
                            placeholder="Buscar por nombre o email..."
                            value={busqueda}
                            onChange={(e) => setBusqueda(e.target.value)}
                            onKeyDown={(e) => e.key === "Enter" && buscar()}
                        />
                        <button className="btn btn-primary btn-sm" onClick={buscar}>
                            Buscar
                        </button>
                        {busquedaActiva && (
                            <button className="btn btn-ghost btn-sm" onClick={limpiarBusqueda}>
                                Limpiar
                            </button>
                        )}
                    </div>
                    <table className="table">
                        <thead>
                            <tr>
                                <th>Nombre</th>
                                <th>Teléfono</th>
                                <th>Email</th>
                                <th>Dirección</th>
                                <th>Acciones</th>
                            </tr>
                        </thead>
                        <tbody>
                            {clientes.map((cliente) => (
                                <tr key={cliente.id}>
                                    <td>{cliente.nombre}</td>
                                    <td>{cliente.telefono || "—"}</td>
                                    <td>{cliente.email || "—"}</td>
                                    <td>{cliente.direccion || "—"}</td>
                                    <td className="cell-actions">
                                        <button
                                            className="btn btn-ghost btn-sm"
                                            onClick={() => verHistorial(cliente)}
                                        >
                                            Historial
                                        </button>
                                        <button
                                            className="btn btn-ghost btn-sm"
                                            onClick={() => iniciarEdicion(cliente)}
                                        >
                                            Editar
                                        </button>
                                        <button
                                            className="btn btn-danger btn-sm"
                                            onClick={() => eliminar(cliente)}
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

            {historialCliente && (
                <div className="modal-overlay" onClick={() => setHistorialCliente(null)}>
                    <div className="modal" onClick={(e) => e.stopPropagation()}>
                        <div className="modal-header">
                            <h2>Historial de {historialCliente.nombre}</h2>
                            <button
                                type="button"
                                className="btn btn-ghost btn-sm"
                                onClick={() => setHistorialCliente(null)}
                            >
                                Cerrar
                            </button>
                        </div>

                        <div className="modal-body">
                            {cargandoHistorial ? (
                                <p>Cargando historial…</p>
                            ) : historial ? (
                                <>
                                    <div className="stats-grid">
                                        <div className="stat-card">
                                            <div className="stat-label">Pedidos</div>
                                            <div className="stat-value">{historial.cantidadPedidos}</div>
                                        </div>
                                        <div className="stat-card">
                                            <div className="stat-label">Total comprado</div>
                                            <div className="stat-value">
                                                {fmtMoney(historial.totalComprado)}
                                            </div>
                                        </div>
                                        <div className="stat-card">
                                            <div className="stat-label">Última visita</div>
                                            <div className="stat-value stat-value-sm">
                                                {fmtFecha(historial.ultimaVisita)}
                                            </div>
                                        </div>
                                    </div>

                                    <h3>Pedidos</h3>
                                    {historial.pedidos?.length === 0 ? (
                                        <p className="empty">Sin pedidos registrados.</p>
                                    ) : (
                                        <table className="table table-sm">
                                            <thead>
                                                <tr>
                                                    <th>#</th>
                                                    <th>Estado</th>
                                                    <th>Mesa</th>
                                                    <th>Total</th>
                                                    <th>Fecha</th>
                                                </tr>
                                            </thead>
                                            <tbody>
                                                {historial.pedidos.map((pedido) => (
                                                    <tr key={pedido.id}>
                                                        <td>#{pedido.id}</td>
                                                        <td>{pedido.estado}</td>
                                                        <td>{pedido.mesaNumero || "—"}</td>
                                                        <td>{fmtMoney(pedido.total)}</td>
                                                        <td>{fmtFecha(pedido.fecha)}</td>
                                                    </tr>
                                                ))}
                                            </tbody>
                                        </table>
                                    )}

                                    <h3>Facturas</h3>
                                    {historial.facturas?.length === 0 ? (
                                        <p className="empty">Sin facturas registradas.</p>
                                    ) : (
                                        <table className="table table-sm">
                                            <thead>
                                                <tr>
                                                    <th>Número</th>
                                                    <th>Método</th>
                                                    <th>Estado</th>
                                                    <th>Total</th>
                                                    <th>Fecha</th>
                                                </tr>
                                            </thead>
                                            <tbody>
                                                {historial.facturas.map((factura) => (
                                                    <tr key={factura.id}>
                                                        <td>{factura.numero}</td>
                                                        <td>{factura.metodoPago}</td>
                                                        <td>{factura.estado}</td>
                                                        <td>{fmtMoney(factura.total)}</td>
                                                        <td>{fmtFecha(factura.fecha)}</td>
                                                    </tr>
                                                ))}
                                            </tbody>
                                        </table>
                                    )}
                                </>
                            ) : (
                                <p className="empty">No se pudo cargar el historial.</p>
                            )}
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
}

export default Clientes;
