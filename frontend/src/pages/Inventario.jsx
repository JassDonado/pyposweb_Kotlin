import { useEffect, useState } from "react";
import { api } from "../services/api";

function Inventario() {
    const [items, setItems] = useState([]);
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(true);

    const cargar = () => {
        api.get("/inventario")
            .then((data) => setItems(data || []))
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    };

    useEffect(() => {
        cargar();
    }, []);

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

            <h2 className="section-title">⚠️ Bajo stock</h2>
            {loading ? <p>Cargando…</p> : mostrarItems(bajoStock)}

            <h2 className="section-title">Inventario general</h2>
            {loading ? <p>Cargando…</p> : mostrarItems(conStock)}
        </div>
    );
}

export default Inventario;
