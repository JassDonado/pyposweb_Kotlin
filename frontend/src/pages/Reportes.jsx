import { useEffect, useState } from "react";
import { api } from "../services/api";
import { fmtMoney } from "../services/utils";

function Reportes() {
    const [ventaDiaria, setVentaDiaria] = useState(null);
    const [ventasPorFecha, setVentasPorFecha] = useState([]);
    const [metodoPago, setMetodoPago] = useState([]);
    const [topProductos, setTopProductos] = useState([]);
    const [productosPeriodo, setProductosPeriodo] = useState([]);
    const [clientesFrecuentes, setClientesFrecuentes] = useState([]);
    const [ingresosMensuales, setIngresosMensuales] = useState([]);

    const [inicio, setInicio] = useState("");
    const [fin, setFin] = useState("");

    const [error, setError] = useState("");
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const load = async () => {
            try {
                const [venta, metodo, top, clientes, ingresos] = await Promise.all([
                    api.get("/reportes/ventas-diarias"),
                    api.get("/reportes/ingresos-por-metodo-pago"),
                    api.get("/reportes/productos-mas-vendidos"),
                    api.get("/reportes/clientes-frecuentes"),
                    api.get("/reportes/ingresos-mensuales")
                ]);

                setVentaDiaria(venta);
                setMetodoPago(metodo || []);
                setTopProductos(top || []);
                setClientesFrecuentes(clientes || []);
                setIngresosMensuales(ingresos || []);
            } catch (err) {
                setError(err.message);
            } finally {
                setLoading(false);
            }
        };

        load();
    }, []);

    const consultarPorFecha = async (e) => {
        e.preventDefault();

        if (!inicio || !fin) {
            setError("Selecciona fecha de inicio y fin.");
            return;
        }

        setError("");
        try {
            const [data, productos] = await Promise.all([
                api.get(`/reportes/ventas-por-fecha?inicio=${inicio}&fin=${fin}`),
                api.get(`/reportes/productos-por-fecha?inicio=${inicio}&fin=${fin}`)
            ]);
            setVentasPorFecha(data || []);
            setProductosPeriodo(productos || []);
        } catch (err) {
            setError(err.message);
        }
    };

    const totalPeriodo = ventasPorFecha.reduce((acc, v) => acc + Number(v.total), 0);

    if (loading) {
        return <div className="page"><p>Cargando…</p></div>;
    }

    return (
        <div className="page">
            <div className="page-header">
                <h1>Reportes</h1>
            </div>

            <p className="page-subtitle">Indicadores y estadísticas de ventas</p>

            {error && <div className="alert alert-error">{error}</div>}

            <div className="stats-grid">
                <div className="stat-card stat-accent">
                    <div className="stat-label">Ventas de hoy</div>
                    <div className="stat-value">{fmtMoney(ventaDiaria?.total)}</div>
                    <div className="stat-note">{ventaDiaria?.cantidadPedidos || 0} pedidos</div>
                </div>

                <div className="stat-card">
                    <div className="stat-label">Total del periodo consultado</div>
                    <div className="stat-value">{fmtMoney(totalPeriodo)}</div>
                    <div className="stat-note">{ventasPorFecha.length} días</div>
                </div>
            </div>

            <div className="dash-grid">
                <div className="card">
                    <div className="card-header">
                        <h2>Ventas por fecha</h2>
                    </div>

                    <form onSubmit={consultarPorFecha} className="form form-inline">
                        <div className="form-field">
                            <label>Inicio</label>
                            <input type="date" value={inicio} onChange={(e) => setInicio(e.target.value)} />
                        </div>

                        <div className="form-field">
                            <label>Fin</label>
                            <input type="date" value={fin} onChange={(e) => setFin(e.target.value)} />
                        </div>

                        <button type="submit" className="btn btn-primary">Consultar</button>
                    </form>

                    {ventasPorFecha.length === 0 ? (
                        <p className="empty">Selecciona un rango para consultar.</p>
                    ) : (
                        <table className="table table-sm">
                            <thead>
                                <tr>
                                    <th>Fecha</th>
                                    <th>Pedidos</th>
                                    <th>Total</th>
                                </tr>
                            </thead>
                            <tbody>
                                {ventasPorFecha.map((v) => (
                                    <tr key={v.fecha}>
                                        <td>{v.fecha}</td>
                                        <td>{v.cantidadPedidos}</td>
                                        <td>{fmtMoney(v.total)}</td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    )}
                </div>

                <div className="card">
                    <div className="card-header">
                        <h2>Ingresos por método de pago</h2>
                    </div>

                    {metodoPago.length === 0 ? (
                        <p className="empty">Sin datos.</p>
                    ) : (
                        <ul className="simple-list">
                            {metodoPago.map((m) => (
                                <li key={m.metodoPago}>
                                    <span>{m.metodoPago}</span>
                                    <strong>{fmtMoney(m.total)}</strong>
                                </li>
                            ))}
                        </ul>
                    )}
                </div>
            </div>

            <div className="card">
                <div className="card-header">
                    <h2>Productos más vendidos</h2>
                </div>

                {topProductos.length === 0 ? (
                    <p className="empty">Aún no hay ventas registradas.</p>
                ) : (
                    <table className="table table-sm">
                        <thead>
                            <tr>
                                <th>Producto</th>
                                <th>Cantidad vendida</th>
                                <th>Ingresos</th>
                            </tr>
                        </thead>
                        <tbody>
                            {topProductos.map((producto) => (
                                <tr key={producto.productoId}>
                                    <td>{producto.productoNombre}</td>
                                    <td>{producto.cantidadVendida}</td>
                                    <td>{fmtMoney(producto.totalIngresos)}</td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                )}
            </div>

            <div className="card">
                <div className="card-header">
                    <h2>Productos vendidos en el periodo</h2>
                </div>

                {ventasPorFecha.length === 0 ? (
                    <p className="empty">
                        Consulta un rango de fechas para ver los productos vendidos.
                    </p>
                ) : productosPeriodo.length === 0 ? (
                    <p className="empty">No hay ventas registradas en el periodo.</p>
                ) : (
                    <table className="table table-sm">
                        <thead>
                            <tr>
                                <th>Producto</th>
                                <th>Cantidad vendida</th>
                                <th>Ingresos</th>
                            </tr>
                        </thead>
                        <tbody>
                            {productosPeriodo.map((producto) => (
                                <tr key={producto.productoId}>
                                    <td>{producto.productoNombre}</td>
                                    <td>{producto.cantidadVendida}</td>
                                    <td>{fmtMoney(producto.totalIngresos)}</td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                )}
            </div>

            <div className="card">
                <div className="card-header">
                    <h2>Clientes frecuentes</h2>
                </div>

                {clientesFrecuentes.length === 0 ? (
                    <p className="empty">Aún no hay clientes con pedidos registrados.</p>
                ) : (
                    <table className="table table-sm">
                        <thead>
                            <tr>
                                <th>Cliente</th>
                                <th>Email</th>
                                <th>Pedidos</th>
                                <th>Total comprado</th>
                            </tr>
                        </thead>
                        <tbody>
                            {clientesFrecuentes.map((c) => (
                                <tr key={c.clienteId}>
                                    <td>{c.nombre}</td>
                                    <td>{c.email || "—"}</td>
                                    <td>{c.cantidadPedidos}</td>
                                    <td>{fmtMoney(c.totalComprado)}</td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                )}
            </div>

            <div className="card">
                <div className="card-header">
                    <h2>Ingresos mensuales</h2>
                </div>

                {ingresosMensuales.length === 0 ? (
                    <p className="empty">Aún no hay ingresos registrados.</p>
                ) : (
                    <table className="table table-sm">
                        <thead>
                            <tr>
                                <th>Año</th>
                                <th>Mes</th>
                                <th>Pedidos</th>
                                <th>Total</th>
                            </tr>
                        </thead>
                        <tbody>
                            {ingresosMensuales.map((i) => (
                                <tr key={`${i.anio}-${i.mes}`}>
                                    <td>{i.anio}</td>
                                    <td>{String(i.mes).padStart(2, "0")}</td>
                                    <td>{i.cantidadPedidos}</td>
                                    <td>{fmtMoney(i.total)}</td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                )}
            </div>
        </div>
    );
}

export default Reportes;
