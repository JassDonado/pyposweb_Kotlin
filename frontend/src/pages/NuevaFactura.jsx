import { useEffect, useMemo, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { api } from "../services/api";
import { fmtMoney } from "../services/utils";

const METODOS = [
    { value: "EFECTIVO", label: "Efectivo" },
    { value: "TARJETA", label: "Tarjeta" },
    { value: "TRANSFERENCIA", label: "Transferencia" }
];

function NuevaFactura() {
    const [searchParams] = useSearchParams();

    const [pedidos, setPedidos] = useState([]);
    const [pedidoId, setPedidoId] = useState(searchParams.get("pedido") || "");
    const [metodoPago, setMetodoPago] = useState("EFECTIVO");

    const [error, setError] = useState("");
    const [enviando, setEnviando] = useState(false);
    const [resultado, setResultado] = useState(null);

    const cargarPedidos = () => {
        api.get("/pedidos?estado=LISTO")
            .then((data) => setPedidos(data || []))
            .catch((err) => setError(err.message));
    };

    useEffect(() => {
        cargarPedidos();
    }, []);

    const pedido = useMemo(
        () => pedidos.find((p) => String(p.id) === String(pedidoId)),
        [pedidos, pedidoId]
    );

    const emitir = async (e) => {
        e.preventDefault();

        if (!pedido) {
            setError("Selecciona un pedido listo para facturar.");
            return;
        }

        setEnviando(true);
        setError("");

        try {
            const factura = await api.post("/facturas", {
                pedidoId: Number(pedido.id),
                metodoPago
            });
            await cargarPedidos();
            setResultado(factura);
        } catch (err) {
            setError(err.message);
        } finally {
            setEnviando(false);
        }
    };

    if (resultado) {
        return (
            <div className="page">
                <div className="page-header">
                    <h1>Factura emitida</h1>
                </div>

                <div className="card">
                    <p className="empty">
                        La factura <strong>{resultado.numero}</strong> se registró correctamente
                        por {fmtMoney(resultado.total)} ({resultado.metodoPago}).
                    </p>

                    <div className="detail-totals">
                        <div>Subtotal: {fmtMoney(resultado.subtotal)}</div>
                        <div>IVA (19%): {fmtMoney(resultado.impuesto)}</div>
                        <div>
                            <strong>Total: {fmtMoney(resultado.total)}</strong>
                        </div>
                    </div>

                    <div className="page-actions" style={{ marginTop: 16 }}>
                        <button
                            className="btn btn-ghost"
                            onClick={() => {
                                setResultado(null);
                                cargarPedidos();
                            }}
                        >
                            Emitir otra factura
                        </button>
                        <Link
                            to={`/facturas/detalle/${resultado.id}`}
                            className="btn btn-primary"
                        >
                            Ver factura
                        </Link>
                    </div>
                </div>
            </div>
        );
    }

    return (
        <div className="page">
            <div className="page-header">
                <h1>Nueva factura</h1>
                <div className="page-actions">
                    <Link to="/facturas" className="btn btn-ghost">
                        Volver
                    </Link>
                </div>
            </div>

            <p className="page-subtitle">
                Emite la factura de un pedido en estado Listo. Al facturar, el pedido pasa a
                Facturado y se libera la mesa.
            </p>

            {error && <div className="alert alert-error">{error}</div>}

            <form onSubmit={emitir}>
                <div className="dash-grid">
                    <div className="card">
                        <h2>Datos de la factura</h2>

                        <div className="form">
                            <div className="form-field">
                                <label>Pedido a facturar</label>
                                <select
                                    value={pedidoId}
                                    onChange={(e) => setPedidoId(e.target.value)}
                                >
                                    <option value="">Seleccionar pedido listo…</option>
                                    {pedidos.map((p) => (
                                        <option key={p.id} value={p.id}>
                                            Pedido #{p.id}
                                            {p.mesaNumero ? ` · Mesa ${p.mesaNumero}` : ""}
                                            {p.clienteNombre ? ` · ${p.clienteNombre}` : ""}
                                        </option>
                                    ))}
                                </select>
                            </div>

                            <div className="form-field">
                                <label>Método de pago</label>
                                <select
                                    value={metodoPago}
                                    onChange={(e) => setMetodoPago(e.target.value)}
                                >
                                    {METODOS.map((m) => (
                                        <option key={m.value} value={m.value}>
                                            {m.label}
                                        </option>
                                    ))}
                                </select>
                            </div>

                            <button
                                type="submit"
                                className="btn btn-primary btn-lg"
                                disabled={enviando}
                            >
                                {enviando ? "Emitiendo…" : "Emitir factura"}
                            </button>
                        </div>
                    </div>

                    <div className="card">
                        <h2>Detalle del pedido</h2>

                        {!pedido ? (
                            <p className="empty">
                                Selecciona un pedido para ver su detalle y total.
                            </p>
                        ) : (
                            <>
                                <p>
                                    <strong>Cliente:</strong> {pedido.clienteNombre || "—"}
                                </p>
                                <p>
                                    <strong>Mesa:</strong> {pedido.mesaNumero || "—"}
                                </p>

                                <table className="table table-sm">
                                    <thead>
                                        <tr>
                                            <th>Producto</th>
                                            <th>Cant.</th>
                                            <th>Subtotal</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {pedido.detalles?.map((detalle) => (
                                            <tr key={detalle.id}>
                                                <td>{detalle.producto?.nombre || "—"}</td>
                                                <td>{detalle.cantidad}</td>
                                                <td>{fmtMoney(detalle.subtotal)}</td>
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>

                                <div className="detail-totals">
                                    <div>Subtotal: {fmtMoney(pedido.total)}</div>
                                    <div>IVA (19%): {fmtMoney(pedido.total * 0.19)}</div>
                                    <div>
                                        <strong>Total: {fmtMoney(pedido.total * 1.19)}</strong>
                                    </div>
                                </div>
                            </>
                        )}
                    </div>
                </div>
            </form>
        </div>
    );
}

export default NuevaFactura;
