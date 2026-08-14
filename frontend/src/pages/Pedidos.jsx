import { Fragment, useEffect, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { api } from "../services/api";
import { fmtMoney, hasRol } from "../services/utils";

const ESTADO_LABEL = {
    PENDIENTE: "Pendiente",
    EN_PREPARACION: "En preparación",
    LISTO: "Listo",
    FACTURADO: "Facturado",
    CANCELADO: "Cancelado"
};

const ESTADO_CLASS = {
    PENDIENTE: "badge-warning",
    EN_PREPARACION: "badge-info",
    LISTO: "badge-success",
    FACTURADO: "badge-accent",
    CANCELADO: "badge-danger"
};

const TABS = [
    { value: "", label: "Todos" },
    { value: "PENDIENTE", label: "Pendientes" },
    { value: "EN_PREPARACION", label: "En preparación" },
    { value: "LISTO", label: "Listos" },
    { value: "FACTURADO", label: "Facturados" },
    { value: "CANCELADO", label: "Cancelados" }
];

function Pedidos() {
    const [searchParams] = useSearchParams();
    const [pedidos, setPedidos] = useState([]);
    const [filtro, setFiltro] = useState(searchParams.get("tab") || "");
    const [expandido, setExpandido] = useState(null);
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(true);

    const puedeFacturar = hasRol("ADMIN", "CAJERO");

    const cargar = (estado) => {
        const url = estado ? `/pedidos?estado=${estado}` : "/pedidos";
        api.get(url)
            .then((data) => setPedidos(data || []))
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    };

    useEffect(() => {
        cargar(filtro);
    }, [filtro]);

    const cambiarEstado = async (pedido, estado) => {
        if (estado === "CANCELADO") {
            const ok = window.confirm(
                `¿Cancelar el pedido #${pedido.id}? Se devolverá el stock y se liberará la mesa.`
            );
            if (!ok) return;
        }

        try {
            await api.patch(`/pedidos/${pedido.id}/estado`, { estado });
            await cargar(filtro);
        } catch (err) {
            setError(err.message);
        }
    };

    const contar = (estado) =>
        estado ? pedidos.filter((p) => p.estado === estado).length : pedidos.length;

    return (
        <div className="page">
            <div className="page-header">
                <h1>Pedidos</h1>
                <div className="page-actions">
                    <Link to="/pedidos/nuevo" className="btn btn-primary">
                        + Nuevo pedido
                    </Link>
                </div>
            </div>

            <p className="page-subtitle">
                Pendiente → En preparación → Listo → Facturado (o Cancelado)
            </p>

            {error && <div className="alert alert-error">{error}</div>}

            <div className="tabs">
                {TABS.map((tab) => (
                    <button
                        key={tab.value}
                        type="button"
                        className={`tab ${filtro === tab.value ? "tab-active" : ""}`}
                        onClick={() => setFiltro(tab.value)}
                    >
                        {tab.label}
                        <span className="tab-count">{contar(tab.value)}</span>
                    </button>
                ))}
            </div>

            {loading ? (
                <p>Cargando…</p>
            ) : pedidos.length === 0 ? (
                <p className="empty">No hay pedidos con este filtro.</p>
            ) : (
                <div className="card">
                    <table className="table">
                        <thead>
                            <tr>
                                <th>#</th>
                                <th>Mesa</th>
                                <th>Cliente</th>
                                <th>Estado</th>
                                <th>Total</th>
                                <th>Acciones</th>
                            </tr>
                        </thead>
                        <tbody>
                            {pedidos.map((pedido) => (
                                <Fragment key={pedido.id}>
                                    <tr
                                        onClick={() =>
                                            setExpandido(expandido === pedido.id ? null : pedido.id)
                                        }
                                    >
                                        <td>{pedido.id}</td>
                                        <td>{pedido.mesaNumero || "—"}</td>
                                        <td>{pedido.clienteNombre || "—"}</td>
                                        <td>
                                            <span className={`badge ${ESTADO_CLASS[pedido.estado] || ""}`}>
                                                {ESTADO_LABEL[pedido.estado] || pedido.estado}
                                            </span>
                                        </td>
                                        <td>{fmtMoney(pedido.total)}</td>
                                        <td onClick={(e) => e.stopPropagation()}>
                                            <div className="cell-actions">
                                                {pedido.estado === "PENDIENTE" && (
                                                    <button
                                                        className="btn btn-primary btn-sm"
                                                        onClick={() =>
                                                            cambiarEstado(pedido, "EN_PREPARACION")
                                                        }
                                                    >
                                                        Iniciar
                                                    </button>
                                                )}

                                                {pedido.estado === "EN_PREPARACION" && (
                                                    <button
                                                        className="btn btn-primary btn-sm"
                                                        onClick={() => cambiarEstado(pedido, "LISTO")}
                                                    >
                                                        Marcar listo
                                                    </button>
                                                )}

                                                {pedido.estado === "LISTO" &&
                                                    puedeFacturar &&
                                                    !pedido.facturaId && (
                                                        <Link
                                                            to={`/facturas/nueva?pedido=${pedido.id}`}
                                                            className="btn btn-success btn-sm"
                                                        >
                                                            Facturar
                                                        </Link>
                                                    )}

                                                {pedido.facturaId && (
                                                    <Link
                                                        to={`/facturas/detalle/${pedido.facturaId}`}
                                                        className="btn btn-ghost btn-sm"
                                                    >
                                                        Ver factura
                                                    </Link>
                                                )}

                                                {(pedido.estado === "PENDIENTE" ||
                                                    pedido.estado === "EN_PREPARACION") && (
                                                    <button
                                                        className="btn btn-danger btn-sm"
                                                        onClick={() =>
                                                            cambiarEstado(pedido, "CANCELADO")
                                                        }
                                                    >
                                                        Cancelar
                                                    </button>
                                                )}
                                            </div>
                                        </td>
                                    </tr>

                                    {expandido === pedido.id && (
                                        <tr className="row-detail">
                                            <td colSpan="6">
                                                <div className="detail-box">
                                                    <p>
                                                        <strong>Nota:</strong> {pedido.nota || "Sin nota"}
                                                    </p>
                                                    <p>
                                                        <strong>Atendido por:</strong>{" "}
                                                        {pedido.usuarioNombre || "—"}
                                                    </p>
                                                    <table className="table table-sm">
                                                        <thead>
                                                            <tr>
                                                                <th>Producto</th>
                                                                <th>Cantidad</th>
                                                                <th>P. Unitario</th>
                                                                <th>Subtotal</th>
                                                            </tr>
                                                        </thead>
                                                        <tbody>
                                                            {pedido.detalles?.map((detalle) => (
                                                                <tr key={detalle.id}>
                                                                    <td>
                                                                        {detalle.producto?.nombre || "—"}
                                                                    </td>
                                                                    <td>{detalle.cantidad}</td>
                                                                    <td>{fmtMoney(detalle.precioUnitario)}</td>
                                                                    <td>{fmtMoney(detalle.subtotal)}</td>
                                                                </tr>
                                                            ))}
                                                        </tbody>
                                                    </table>
                                                </div>
                                            </td>
                                        </tr>
                                    )}
                                </Fragment>
                            ))}
                        </tbody>
                    </table>
                </div>
            )}
        </div>
    );
}

export default Pedidos;
