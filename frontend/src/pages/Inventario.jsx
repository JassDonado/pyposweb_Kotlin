import { useEffect, useState } from "react";
import { api } from "../services/api";
import { isAdmin } from "../services/utils";

function Inventario() {
    const admin = isAdmin();

    const [items, setItems] = useState([]);
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(true);

    const [form, setForm] = useState({ inventarioId: "", tipo: "ENTRADA", cantidad: "", motivo: "" });

    const cargar = () => {
        api.get("/inventario")
            .then((data) => setItems(data || []))
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    };

    useEffect(() => {
        cargar();
    }, []);

    const registrarMovimiento = async (e) => {
        e.preventDefault();

        try {
            await api.post("/inventario/movimiento", {
                inventarioId: Number(form.inventarioId),
                tipo: form.tipo,
                cantidad: Number(form.cantidad),
                motivo: form.motivo || null
            });
            setForm({ inventarioId: "", tipo: "ENTRADA", cantidad: "", motivo: "" });
            await cargar();
        } catch (err) {
            setError(err.message);
        }
    };

    const bajoStock = items.filter((item) => item.cantidad <= item.cantidadMinima);
    const conStock = items.filter((item) => item.cantidad > item.cantidadMinima);

    const estadoItem = (item) => {
        const cantidad = Number(item.cantidad);
        const minimo = Number(item.cantidadMinima);
        if (cantidad <= 0) return { texto: "AGOTADO", clase: "badge-danger" };
        if (cantidad <= minimo) return { texto: "BAJO STOCK", clase: "badge-warning" };
        return { texto: "OK", clase: "badge-success" };
    };

    const mostrarItems = (lista) =>
        lista.length === 0 ? (
            <p className="empty">Sin registros.</p>
        ) : (
            <div className="card">
                <table className="table">
                    <thead>
                        <tr>
                            <th>Producto</th>
                            <th>Cantidad</th>
                            <th>Mínimo</th>
                            <th>Proveedor</th>
                            <th>Estado</th>
                        </tr>
                    </thead>
                    <tbody>
                        {lista.map((item) => (
                            <tr key={item.id}>
                                <td>{item.productoNombre || "—"}</td>
                                <td>{Number(item.cantidad)}</td>
                                <td>{Number(item.cantidadMinima)}</td>
                                <td>{item.proveedorNombre || "—"}</td>
                                <td>
                                    <span className={`badge ${estadoItem(item).clase}`}>
                                        {estadoItem(item).texto}
                                    </span>
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            </div>
        );

    return (
        <div className="page">
            <div className="page-header">
                <h1>Inventario</h1>
            </div>

            <p className="page-subtitle">Control de existencias</p>

            {error && <div className="alert alert-error">{error}</div>}

            {admin && (
                <div className="card">
                    <h2>Registrar movimiento</h2>
                    <form onSubmit={registrarMovimiento} className="form form-inline">
                        <div className="form-field">
                            <label>Producto</label>
                            <select
                                value={form.inventarioId}
                                onChange={(e) => setForm({ ...form, inventarioId: e.target.value })}
                                required
                            >
                                <option value="">Seleccionar…</option>
                                {items.map((item) => (
                                    <option key={item.id} value={item.id}>
                                        {item.productoNombre || `#${item.id}`}
                                    </option>
                                ))}
                            </select>
                        </div>

                        <div className="form-field">
                            <label>Tipo</label>
                            <select
                                value={form.tipo}
                                onChange={(e) => setForm({ ...form, tipo: e.target.value })}
                            >
                                <option value="ENTRADA">Entrada</option>
                                <option value="SALIDA">Salida</option>
                                <option value="AJUSTE">Ajuste</option>
                            </select>
                        </div>

                        <div className="form-field">
                            <label>Cantidad</label>
                            <input
                                type="number"
                                min="0"
                                step="0.01"
                                value={form.cantidad}
                                onChange={(e) => setForm({ ...form, cantidad: e.target.value })}
                                required
                            />
                        </div>

                        <div className="form-field form-field-grow">
                            <label>Motivo</label>
                            <input
                                type="text"
                                value={form.motivo}
                                onChange={(e) => setForm({ ...form, motivo: e.target.value })}
                            />
                        </div>

                        <button type="submit" className="btn btn-primary">Registrar</button>
                    </form>
                </div>
            )}

            <h2 className="section-title">⚠️ Bajo stock</h2>
            {loading ? <p>Cargando…</p> : mostrarItems(bajoStock)}

            <h2 className="section-title">Inventario general</h2>
            {loading ? <p>Cargando…</p> : mostrarItems(conStock)}
        </div>
    );
}

export default Inventario;
