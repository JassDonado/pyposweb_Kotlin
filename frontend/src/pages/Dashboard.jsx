import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../services/api";
import { fmtMoney, fmtFechaCorta, getUsuario, hasRol } from "../services/utils";

const ESTADO_CLASS = {
    PENDIENTE: "badge-warning",
    EN_PREPARACION: "badge-info",
    LISTO: "badge-success",
    FACTURADO: "badge-accent",
    CANCELADO: "badge-danger"
};

const ESTADO_LABEL = {
    PENDIENTE: "Pendiente",
    EN_PREPARACION: "En preparación",
    LISTO: "Listo",
    FACTURADO: "Facturado",
    CANCELADO: "Cancelado"
};

function hoy() {
    const d = new Date();
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
}

function Dashboard() {
    const usuario = getUsuario();
    const admin = hasRol("ADMIN");
    const puedeFacturar = hasRol("ADMIN", "CAJERO");
    const puedeVerInventario = puedeFacturar;

    const [mesas, setMesas] = useState([]);
    const [pedidos, setPedidos] = useState([]);
    const [facturas, setFacturas] = useState([]);
    const [bajoStock, setBajoStock] = useState([]);
    const [ventaDiaria, setVentaDiaria] = useState(null);
    const [topProductos, setTopProductos] = useState([]);
    const [error, setError] = useState("");

    useEffect(() => {
        const load = async () => {
            try {
                const requests = [
                    api.get("/mesas"),
                    api.get("/pedidos").catch(() => [])
                ];

                if (puedeFacturar) {
                    requests.push(api.get("/facturas").catch(() => []));
                }
                if (puedeVerInventario) {
                    requests.push(api.get("/inventario/bajo-stock").catch(() => []));
                }
                if (admin) {
                    requests.push(api.get("/reportes/ventas-diarias").catch(() => null));
                    requests.push(api.get("/reportes/productos-mas-vendidos").catch(() => []));
                }

                const [mesasData, pedidosData, ...rest] = await Promise.all(requests);

                setMesas(mesasData || []);
                setPedidos(pedidosData || []);

                let i = 0;
                if (puedeFacturar) setFacturas(rest[i++] || []);
                if (puedeVerInventario) setBajoStock(rest[i++] || []);
                if (admin) {
                    setVentaDiaria(rest[i++] || null);
                    setTopProductos(rest[i++] || []);
                }
            } catch (err) {
                setError(err.message);
            }
        };

        load();
    }, [admin, puedeFacturar, puedeVerInventario]);

    const mesasOcupadas = mesas.filter((m) => m.estado === "OCUPADA").length;
    const enCocina = pedidos.filter(
        (p) => p.estado === "PENDIENTE" || p.estado === "EN_PREPARACION"
    );
    const listos = pedidos.filter((p) => p.estado === "LISTO");
    const facturasHoy = facturas.filter(
        (f) => f.fecha && String(f.fecha).slice(0, 10) === hoy()
    );

    return (
        <div className="page">
            <div className="page-header">
                <h1>Hola, {usuario?.nombre || "Usuario"}</h1>
                <p className="page-subtitle">Resumen del salón en tiempo real</p>
            </div>

            {error && <div className="alert alert-error">{error}</div>}

            <div className="stats-grid">
                <div className="stat-card">
                    <div className="stat-label">Mesas</div>
                    <div className="stat-value">{mesas.length}</div>
                    <div className="stat-note">{mesasOcupadas} ocupadas</div>
                </div>

                <div className="stat-card">
                    <div className="stat-label">Pedidos activos</div>
                    <div className="stat-value">
                        {pedidos.filter(
                            (p) => p.estado !== "CANCELADO" && p.estado !== "FACTURADO"
                        ).length}
                    </div>
                    <div className="stat-note">{enCocina.length} en cocina</div>
                </div>

                {puedeFacturar && (
                    <div className="stat-card">
                        <div className="stat-label">Facturas de hoy</div>
                        <div className="stat-value">{facturasHoy.length}</div>
                        <div className="stat-note">{facturas.length} en total</div>
                    </div>
                )}

                {admin && (
                    <div className="stat-card stat-accent">
                        <div className="stat-label">Ventas de hoy</div>
                        <div className="stat-value">{fmtMoney(ventaDiaria?.total)}</div>
                        <div className="stat-note">
                            {ventaDiaria?.cantidadPedidos || 0} facturas
                        </div>
                    </div>
                )}
            </div>

            <div className="dash-grid">
                <div className="card">
                    <div className="card-header">
                        <h2>Por atender en cocina</h2>
                        <Link to="/cocina" className="btn btn-ghost btn-sm">Ver cocina</Link>
                    </div>

                    {enCocina.length === 0 ? (
                        <p className="empty">No hay órdenes pendientes de preparar.</p>
                    ) : (
                        <ul className="simple-list">
                            {enCocina.slice(0, 5).map((pedido) => (
                                <li key={pedido.id}>
                                    <span>
                                        Pedido #{pedido.id}
                                        {pedido.mesaNumero ? ` · Mesa ${pedido.mesaNumero}` : ""}
                                    </span>
                                    <span className={`badge ${ESTADO_CLASS[pedido.estado]}`}>
                                        {ESTADO_LABEL[pedido.estado]}
                                    </span>
                                </li>
                            ))}
                        </ul>
                    )}
                </div>

                <div className="card">
                    <div className="card-header">
                        <h2>Pedidos listos</h2>
                        <Link to="/pedidos?tab=LISTO" className="btn btn-ghost btn-sm">Ver pedidos</Link>
                    </div>

                    {listos.length === 0 ? (
                        <p className="empty">No hay pedidos listos por facturar.</p>
                    ) : (
                        <ul className="simple-list">
                            {listos.slice(0, 5).map((pedido) => (
                                <li key={pedido.id}>
                                    <span>
                                        Pedido #{pedido.id}
                                        {pedido.mesaNumero ? ` · Mesa ${pedido.mesaNumero}` : ""}
                                    </span>
                                    <span className={`badge ${ESTADO_CLASS[pedido.estado]}`}>
                                        {fmtMoney(pedido.total)}
                                    </span>
                                </li>
                            ))}
                        </ul>
                    )}
                </div>

                {puedeFacturar && (
                    <div className="card">
                        <div className="card-header">
                            <h2>Facturas recientes</h2>
                            <Link to="/facturas" className="btn btn-ghost btn-sm">Ver todas</Link>
                        </div>

                        {facturas.length === 0 ? (
                            <p className="empty">No hay facturas emitidas.</p>
                        ) : (
                            <ul className="simple-list">
                                {facturas.slice(-5).reverse().map((factura) => (
                                    <li key={factura.id}>
                                        <span>
                                            {factura.numero || `#${factura.id}`} · {fmtFechaCorta(factura.fecha)}
                                        </span>
                                        <strong>{fmtMoney(factura.total)}</strong>
                                    </li>
                                ))}
                            </ul>
                        )}
                    </div>
                )}

                {puedeVerInventario && (
                    <div className="card">
                        <div className="card-header">
                            <h2>Bajo stock</h2>
                            <Link to="/inventario" className="btn btn-ghost btn-sm">Ver inventario</Link>
                        </div>

                        {bajoStock.length === 0 ? (
                            <p className="empty">Todo el inventario está en niveles adecuados.</p>
                        ) : (
                            <ul className="simple-list">
                                {bajoStock.slice(0, 5).map((item) => (
                                    <li key={item.id}>
                                        <span>{item.productoNombre}</span>
                                        <span className="badge badge-danger">
                                            {Number(item.cantidad)} / mín {Number(item.cantidadMinima)}
                                        </span>
                                    </li>
                                ))}
                            </ul>
                        )}
                    </div>
                )}
            </div>

            {admin && (
                <div className="card">
                    <div className="card-header">
                        <h2>Productos más vendidos</h2>
                        <Link to="/reportes" className="btn btn-ghost btn-sm">Ver reportes</Link>
                    </div>

                    {topProductos.length === 0 ? (
                        <p className="empty">Aún no hay ventas registradas.</p>
                    ) : (
                        <ul className="simple-list">
                            {topProductos.slice(0, 5).map((producto) => (
                                <li key={producto.productoId}>
                                    <span>{producto.productoNombre}</span>
                                    <span>
                                        {producto.cantidadVendida} uds · {fmtMoney(producto.totalIngresos)}
                                    </span>
                                </li>
                            ))}
                        </ul>
                    )}
                </div>
            )}
        </div>
    );
}

export default Dashboard;
