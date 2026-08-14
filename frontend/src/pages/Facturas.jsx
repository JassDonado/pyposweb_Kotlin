import { Fragment, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../services/api";
import { fmtMoney, fmtFecha } from "../services/utils";

const ESTADO_CLASS = {
    PAGADA: "badge-success",
    ANULADA: "badge-danger"
};

function Facturas() {
    const [facturas, setFacturas] = useState([]);
    const [expandido, setExpandido] = useState(null);
    const [filtro, setFiltro] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const cargar = async () => {
            try {
                const data = await api.get("/facturas");
                setFacturas(data || []);
            } catch (err) {
                setError(err.message);
            } finally {
                setLoading(false);
            }
        };

        cargar();
    }, []);

    const filtradas = filtro ? facturas.filter((f) => f.estado === filtro) : facturas;

    return (
        <div className="page">
            <div className="page-header">
                <h1>Facturas</h1>
                <div className="page-actions">
                    <Link to="/facturas/nueva" className="btn btn-primary">
                        + Nueva factura
                    </Link>
                </div>
            </div>

            <p className="page-subtitle">Historial de facturación</p>

            {error && <div className="alert alert-error">{error}</div>}

            <div className="filter-bar">
                <select value={filtro} onChange={(e) => setFiltro(e.target.value)}>
                    <option value="">Todas</option>
                    <option value="PAGADA">Pagadas</option>
                    <option value="ANULADA">Anuladas</option>
                </select>
            </div>

            {loading ? (
                <p>Cargando…</p>
            ) : filtradas.length === 0 ? (
                <p className="empty">No hay facturas registradas.</p>
            ) : (
                <div className="card">
                    <table className="table">
                        <thead>
                            <tr>
                                <th>Número</th>
                                <th>Fecha</th>
                                <th>Pedido</th>
                                <th>Mesa</th>
                                <th>Cliente</th>
                                <th>Método de pago</th>
                                <th>Estado</th>
                                <th>Total</th>
                                <th>Acciones</th>
                            </tr>
                        </thead>
                        <tbody>
                            {filtradas.map((factura) => (
                                <Fragment key={factura.id}>
                                    <tr
                                        onClick={() =>
                                            setExpandido(expandido === factura.id ? null : factura.id)
                                        }
                                    >
                                        <td>{factura.numero || `#${factura.id}`}</td>
                                        <td>{fmtFecha(factura.fecha)}</td>
                                        <td>#{factura.pedidoId}</td>
                                        <td>{factura.mesaNumero || "—"}</td>
                                        <td>{factura.clienteNombre || "—"}</td>
                                        <td>{factura.metodoPago}</td>
                                        <td>
                                            <span className={`badge ${ESTADO_CLASS[factura.estado] || ""}`}>
                                                {factura.estado}
                                            </span>
                                        </td>
                                        <td>{fmtMoney(factura.total)}</td>
                                        <td onClick={(e) => e.stopPropagation()}>
                                            <Link
                                                to={`/facturas/detalle/${factura.id}`}
                                                className="btn btn-ghost btn-sm"
                                            >
                                                Ver factura
                                            </Link>
                                        </td>
                                    </tr>

                                    {expandido === factura.id && (
                                        <tr className="row-detail">
                                            <td colSpan="9">
                                                <div className="detail-box">
                                                    <p>
                                                        <strong>Factura:</strong> {factura.numero} ·{" "}
                                                        {fmtFecha(factura.fecha)}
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
                                                            {factura.detalles?.map((detalle, idx) => (
                                                                <tr key={idx}>
                                                                    <td>{detalle.productoNombre}</td>
                                                                    <td>{detalle.cantidad}</td>
                                                                    <td>{fmtMoney(detalle.precioUnitario)}</td>
                                                                    <td>{fmtMoney(detalle.subtotal)}</td>
                                                                </tr>
                                                            ))}
                                                        </tbody>
                                                    </table>

                                                    <div className="detail-totals">
                                                        <div>Subtotal: {fmtMoney(factura.subtotal)}</div>
                                                        <div>IVA (19%): {fmtMoney(factura.impuesto)}</div>
                                                        <div>
                                                            <strong>Total: {fmtMoney(factura.total)}</strong>
                                                        </div>
                                                    </div>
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

export default Facturas;
