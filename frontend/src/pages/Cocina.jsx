import { useEffect, useState } from "react";
import { api } from "../services/api";
import { fmtFecha } from "../services/utils";

const ORDEN_ESTADOS = {
    PENDIENTE: "badge-warning",
    EN_PREPARACION: "badge-info",
    LISTO: "badge-success",
    CANCELADO: "badge-danger"
};

const SIGUIENTE = {
    PENDIENTE: "EN_PREPARACION",
    EN_PREPARACION: "LISTO",
    LISTO: null,
    CANCELADO: null
};

const ACCION_LABEL = {
    PENDIENTE: "Iniciar preparación",
    EN_PREPARACION: "Marcar listo",
    LISTO: "Completado",
    CANCELADO: "Cancelada"
};

function Cocina() {
    const [tab, setTab] = useState("activas");
    const [ordenes, setOrdenes] = useState([]);
    const [filtro, setFiltro] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(true);

    const cargarActivas = (estado) => {
        const url = estado ? `/cocina/ordenes?estado=${estado}` : "/cocina/ordenes/pendientes";
        api.get(url)
            .then((data) => setOrdenes(data || []))
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    };

    const cargarHistorial = () => {
        setLoading(true);
        api.get("/cocina/historial")
            .then((data) => setOrdenes(data || []))
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    };

    useEffect(() => {
        if (tab === "activas") {
            cargarActivas(filtro);
        } else {
            cargarHistorial();
        }
    }, [tab, filtro]);

    const avanzar = async (orden) => {
        const siguiente = SIGUIENTE[orden.estado];
        if (!siguiente) return;

        try {
            await api.patch(`/cocina/ordenes/${orden.id}/estado`, { estado: siguiente });
            cargarActivas(filtro);
        } catch (err) {
            setError(err.message);
        }
    };

    const cancelar = async (orden) => {
        if (!window.confirm(`¿Cancelar la orden de cocina #${orden.id}?`)) return;
        try {
            await api.patch(`/cocina/ordenes/${orden.id}/estado`, { estado: "CANCELADO" });
            cargarActivas(filtro);
        } catch (err) {
            setError(err.message);
        }
    };

    return (
        <div className="page">
            <div className="page-header">
                <h1>Cocina</h1>
            </div>

            <p className="page-subtitle">Órdenes de cocina y su estado</p>

            {error && <div className="alert alert-error">{error}</div>}

            <div className="tab-bar">
                <button
                    className={`tab ${tab === "activas" ? "tab-active" : ""}`}
                    onClick={() => { setTab("activas"); setFiltro(""); }}
                >
                    Activas
                </button>
                <button
                    className={`tab ${tab === "historial" ? "tab-active" : ""}`}
                    onClick={() => setTab("historial")}
                >
                    Historial
                </button>
            </div>

            {tab === "activas" && (
                <div className="filter-bar">
                    <select value={filtro} onChange={(e) => setFiltro(e.target.value)}>
                        <option value="">Pendientes</option>
                        <option value="EN_PREPARACION">En preparación</option>
                        <option value="LISTO">Listas</option>
                        <option value="CANCELADO">Canceladas</option>
                    </select>
                </div>
            )}

            {loading ? (
                <p>Cargando…</p>
            ) : ordenes.length === 0 ? (
                <p className="empty">No hay órdenes de cocina.</p>
            ) : (
                <div className="cocina-grid">
                    {ordenes.map((orden) => (
                        <div key={orden.id} className="card cocina-card">
                            <div className="cocina-header">
                                <span className="cocina-titulo">
                                    Orden #{orden.id}
                                    {orden.pedido?.mesaNumero
                                        ? ` · Mesa ${orden.pedido.mesaNumero}`
                                        : ""}
                                </span>
                                <span className={`badge ${ORDEN_ESTADOS[orden.estado] || ""}`}>
                                    {orden.estado}
                                </span>
                            </div>

                            {tab === "historial" && orden.createdAt && (
                                <p className="cocina-meta">
                                    Creada: {fmtFecha(orden.createdAt)}
                                    {orden.updatedAt && ` · Actualizada: ${fmtFecha(orden.updatedAt)}`}
                                </p>
                            )}

                            {orden.pedido?.clienteNombre && (
                                <p className="cocina-cliente">
                                    Cliente: {orden.pedido.clienteNombre}
                                </p>
                            )}

                            <ul className="cocina-items">
                                {orden.pedido?.detalles?.map((detalle) => (
                                    <li key={detalle.id}>
                                        <span className="cocina-cantidad">×{detalle.cantidad}</span>
                                        <span>{detalle.producto?.nombre || "Producto"}</span>
                                    </li>
                                ))}
                            </ul>

                            {orden.pedido?.nota && (
                                <p className="cocina-nota">📝 {orden.pedido.nota}</p>
                            )}

                            {tab === "activas" && (
                                <div className="cocina-acciones">
                                    <button
                                        className="btn btn-primary"
                                        disabled={!SIGUIENTE[orden.estado]}
                                        onClick={() => avanzar(orden)}
                                    >
                                        {ACCION_LABEL[orden.estado]}
                                    </button>

                                    {(orden.estado === "PENDIENTE" ||
                                        orden.estado === "EN_PREPARACION") && (
                                        <button
                                            className="btn btn-danger"
                                            onClick={() => cancelar(orden)}
                                        >
                                            Cancelar
                                        </button>
                                    )}
                                </div>
                            )}
                        </div>
                    ))}
                </div>
            )}
        </div>
    );
}

export default Cocina;
