import { useCallback, useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { api } from "../services/api";
import { fmtMoney, fmtFecha, hasRol } from "../services/utils";

function FacturaDetalle() {
    const { id } = useParams();
    const puedeAnular = hasRol("ADMIN");

    const [factura, setFactura] = useState(null);
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(true);
    const [anulando, setAnulando] = useState(false);

    const cargar = useCallback(() => {
        api.get(`/facturas/${id}`)
            .then((data) => setFactura(data))
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    }, [id]);

    useEffect(() => {
        cargar();
    }, [cargar]);

    const anular = async () => {
        if (!window.confirm("¿Anular esta factura? El pedido permanece en estado Facturado.")) return;
        setAnulando(true);
        try {
            await api.patch(`/facturas/${id}/estado`, { estado: "ANULADA" });
            await cargar();
        } catch (err) {
            setError(err.message);
        } finally {
            setAnulando(false);
        }
    };

    if (loading) {
        return (
            <div className="page">
                <p>Cargando factura…</p>
            </div>
        );
    }

    if (error && !factura) {
        return (
            <div className="page">
                <div className="alert alert-error">{error}</div>
                <Link to="/facturas" className="btn btn-ghost">
                    Volver a facturas
                </Link>
            </div>
        );
    }

    return (
        <div className="page">
            <div className="page-header no-print">
                <h1>Factura {factura.numero}</h1>
                <div className="page-actions">
                    <Link to="/facturas" className="btn btn-ghost">
                        Volver
                    </Link>
                    <button className="btn btn-ghost" onClick={() => window.print()}>
                        Imprimir
                    </button>
                    {!puedeAnular && factura.estado === "PAGADA" && (
                        <span className="cell-desc">Solo el administrador puede anular facturas.</span>
                    )}
                    {puedeAnular && factura.estado === "PAGADA" && (
                        <button
                            className="btn btn-danger"
                            onClick={anular}
                            disabled={anulando}
                        >
                            {anulando ? "Anulando…" : "Anular factura"}
                        </button>
                    )}
                </div>
            </div>

            {error && <div className="alert alert-error no-print">{error}</div>}

            <div className="invoice-wrap">
                <div className="invoice">
                    <div className="invoice-header">
                        <div>
                            <div className="invoice-brand">POSWEB</div>
                            <div className="invoice-nombre">Restaurante El Sabor</div>
                            <div className="invoice-datos">NIT 900.123.456-7</div>
                            <div className="invoice-datos">Cra 10 # 45-67 · Bogotá</div>
                            <div className="invoice-datos">Tel: 601 555 1234</div>
                        </div>
                        <div className="invoice-titulo">
                            <div className="invoice-numero">FACTURA DE VENTA</div>
                            <div className="invoice-numero">{factura.numero}</div>
                            <div className="invoice-datos">Fecha: {fmtFecha(factura.fecha)}</div>
                            <div className="invoice-datos">
                                Pedido: #{factura.pedidoId}
                                {factura.mesaNumero ? ` · Mesa ${factura.mesaNumero}` : ""}
                            </div>
                        </div>
                    </div>

                    <div className="invoice-cliente">
                        <div>
                            <strong>Cliente:</strong> {factura.clienteNombre || "Consumidor final"}
                        </div>
                        <div>
                            <strong>Método de pago:</strong> {factura.metodoPago}
                        </div>
                    </div>

                    <table className="table invoice-table">
                        <thead>
                            <tr>
                                <th>Producto</th>
                                <th className="text-right">Cant.</th>
                                <th className="text-right">P. Unitario</th>
                                <th className="text-right">Subtotal</th>
                            </tr>
                        </thead>
                        <tbody>
                            {factura.detalles?.map((detalle, idx) => (
                                <tr key={idx}>
                                    <td>{detalle.productoNombre}</td>
                                    <td className="text-right">{detalle.cantidad}</td>
                                    <td className="text-right">{fmtMoney(detalle.precioUnitario)}</td>
                                    <td className="text-right">{fmtMoney(detalle.subtotal)}</td>
                                </tr>
                            ))}
                        </tbody>
                    </table>

                    <div className="invoice-totals">
                        <div className="invoice-line">
                            <span>Subtotal</span>
                            <span>{fmtMoney(factura.subtotal)}</span>
                        </div>
                        <div className="invoice-line">
                            <span>IVA (19%)</span>
                            <span>{fmtMoney(factura.impuesto)}</span>
                        </div>
                        <div className="invoice-line invoice-total">
                            <span>Total</span>
                            <span>{fmtMoney(factura.total)}</span>
                        </div>
                        <div className="invoice-line">
                            <span>Estado</span>
                            <span
                                className={`badge ${
                                    factura.estado === "PAGADA" ? "badge-success" : "badge-danger"
                                }`}
                            >
                                {factura.estado}
                            </span>
                        </div>
                    </div>

                    <div className="invoice-footer">
                        ¡Gracias por su compra!
                    </div>
                </div>
            </div>
        </div>
    );
}

export default FacturaDetalle;
