import { useEffect, useState, useCallback } from "react";
import { api } from "../services/api";
import { fmtMoney } from "../services/utils";

function Compras() {
    const [compras, setCompras] = useState([]);
    const [proveedores, setProveedores] = useState([]);
    const [productosProveedor, setProductosProveedor] = useState([]);
    const [filtro, setFiltro] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(true);
    const [cargandoCatalogos, setCargandoCatalogos] = useState(true);
    const [cargandoProductos, setCargandoProductos] = useState(false);

    const [form, setForm] = useState({
        proveedorId: "",
        notas: "",
        detalles: [{ productoId: "", cantidad: 1 }]
    });

    const [compraExpandida, setCompraExpandida] = useState(null);

    const cargar = useCallback(() => {
        setLoading(true);
        const url = filtro ? `/compras?estado=${filtro}` : "/compras";
        api.get(url)
            .then((data) => setCompras(data || []))
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    }, [filtro]);

    useEffect(() => {
        api.get("/proveedores")
            .then((data) => setProveedores(data || []))
            .catch((err) => setError("Error cargando proveedores: " + err.message))
            .finally(() => setCargandoCatalogos(false));
    }, []);

    useEffect(() => {
        cargar();
    }, [cargar]);

    useEffect(() => {
        if (!form.proveedorId) {
            setProductosProveedor([]);
            return;
        }
        setCargandoProductos(true);
        api.get(`/productos/proveedor/${form.proveedorId}`)
            .then((data) => {
                setProductosProveedor(data || []);
                const nuevosDetalles = form.detalles.map((d) => {
                    const existe = (data || []).some((p) => p.id === Number(d.productoId));
                    return existe ? d : { ...d, productoId: "" };
                });
                setForm((prev) => ({ ...prev, detalles: nuevosDetalles }));
            })
            .catch((err) => setError("Error cargando productos del proveedor: " + err.message))
            .finally(() => setCargandoProductos(false));
    }, [form.proveedorId]);

    const obtenerPrecioProducto = (productoId) => {
        const prod = productosProveedor.find((p) => p.id === Number(productoId));
        return prod ? Number(prod.precio) : 0;
    };

    const agregarDetalle = () => {
        setForm({
            ...form,
            detalles: [...form.detalles, { productoId: "", cantidad: 1 }]
        });
    };

    const eliminarDetalle = (index) => {
        if (form.detalles.length <= 1) return;
        setForm({ ...form, detalles: form.detalles.filter((_, i) => i !== index) });
    };

    const actualizarDetalle = (index, campo, valor) => {
        const nuevos = [...form.detalles];
        nuevos[index] = { ...nuevos[index], [campo]: valor };
        setForm({ ...form, detalles: nuevos });
    };

    const guardar = async (e) => {
        e.preventDefault();

        if (!form.proveedorId) {
            setError("Selecciona un proveedor.");
            return;
        }

        const detallesValidos = form.detalles.filter((d) => d.productoId && Number(d.cantidad) > 0);
        if (detallesValidos.length === 0) {
            setError("Agrega al menos un producto con cantidad válida.");
            return;
        }

        const body = {
            proveedorId: Number(form.proveedorId),
            notas: form.notas || null,
            detalles: detallesValidos.map((d) => ({
                productoId: Number(d.productoId),
                cantidad: Number(d.cantidad),
                precioUnitario: obtenerPrecioProducto(d.productoId)
            }))
        };

        try {
            await api.post("/compras", body);
            setForm({ proveedorId: "", notas: "", detalles: [{ productoId: "", cantidad: 1 }] });
            setProductosProveedor([]);
            cargar();
        } catch (err) {
            setError(err.message);
        }
    };

    const cambiarEstado = async (compra, nuevoEstado) => {
        const accion = nuevoEstado === "RECIBIDA" ? "recibir" : "cancelar";
        if (!window.confirm(`¿${accion.charAt(0).toUpperCase() + accion.slice(1)} compra #${compra.id}?${nuevoEstado === "RECIBIDA" ? "\n\nEsto actualizará el stock de los productos." : ""}`)) return;
        try {
            await api.patch(`/compras/${compra.id}/estado`, { estado: nuevoEstado });
            cargar();
        } catch (err) {
            setError(err.message);
        }
    };

    const eliminar = async (compra) => {
        if (!window.confirm(`¿Eliminar compra #${compra.id}?`)) return;
        try {
            await api.delete(`/compras/${compra.id}`);
            cargar();
        } catch (err) {
            setError(err.message);
        }
    };

    const totalForm = form.detalles.reduce((acc, d) => {
        const precio = obtenerPrecioProducto(d.productoId);
        const sub = Number(d.cantidad) * precio;
        return acc + (isNaN(sub) ? 0 : sub);
    }, 0);

    const nombreProveedor = (id) => {
        const p = proveedores.find((x) => x.id === id);
        return p ? p.nombre : "—";
    };

    return (
        <div className="page">
            <div className="page-header">
                <h1>Compras a Proveedores</h1>
            </div>

            <p className="page-subtitle">Registro y seguimiento de compras</p>

            {error && <div className="alert alert-error">{error}</div>}

            <div className="card">
                <h2>Nueva compra</h2>
                <form onSubmit={guardar} className="form">
                    <div className="form form-grid-2">
                        <div className="form-field">
                            <label>Proveedor</label>
                            <select
                                value={form.proveedorId}
                                onChange={(e) => setForm({ ...form, proveedorId: e.target.value, detalles: [{ productoId: "", cantidad: 1 }] })}
                                required
                                disabled={cargandoCatalogos}
                            >
                                <option value="">Seleccionar proveedor</option>
                                {proveedores.map((p) => (
                                    <option key={p.id} value={p.id}>{p.nombre}</option>
                                ))}
                            </select>
                        </div>

                        <div className="form-field">
                            <label>Notas</label>
                            <input
                                type="text"
                                value={form.notas}
                                onChange={(e) => setForm({ ...form, notas: e.target.value })}
                                placeholder="Opcional"
                            />
                        </div>
                    </div>

                    <div className="detalles-seccion">
                        <div className="detalles-header">
                            <h3>Productos</h3>
                            <button type="button" className="btn btn-ghost btn-sm" onClick={agregarDetalle} disabled={!form.proveedorId}>
                                + Agregar producto
                            </button>
                        </div>

                        {!form.proveedorId ? (
                            <p className="empty">Selecciona un proveedor para ver sus productos.</p>
                        ) : cargandoProductos ? (
                            <p>Cargando productos del proveedor…</p>
                        ) : productosProveedor.length === 0 ? (
                            <p className="empty">Este proveedor no tiene productos registrados en inventario.</p>
                        ) : (
                            <div className="detalles-lista">
                                {form.detalles.map((detalle, index) => (
                                    <div key={index} className="detalle-fila">
                                        <div className="detalle-campos">
                                            <div className="form-field">
                                                <label>Producto</label>
                                                <select
                                                    value={detalle.productoId}
                                                    onChange={(e) => actualizarDetalle(index, "productoId", e.target.value)}
                                                    required
                                                >
                                                    <option value="">Seleccionar</option>
                                                    {productosProveedor.map((p) => (
                                                        <option key={p.id} value={p.id}>
                                                            {p.nombre} — stock: {p.stock}
                                                        </option>
                                                    ))}
                                                </select>
                                            </div>

                                            <div className="form-field campo-cantidad">
                                                <label>Cantidad</label>
                                                <input
                                                    type="number"
                                                    min="1"
                                                    value={detalle.cantidad}
                                                    onChange={(e) => actualizarDetalle(index, "cantidad", e.target.value)}
                                                    required
                                                />
                                            </div>

                                            <div className="form-field campo-precio">
                                                <label>Precio unitario</label>
                                                <input
                                                    type="text"
                                                    className="input-readonly"
                                                    value={fmtMoney(obtenerPrecioProducto(detalle.productoId))}
                                                    readOnly
                                                />
                                            </div>

                                            <div className="form-field campo-subtotal">
                                                <label>Subtotal</label>
                                                <div className="form-value">
                                                    {fmtMoney(Number(detalle.cantidad) * obtenerPrecioProducto(detalle.productoId))}
                                                </div>
                                            </div>
                                        </div>

                                        {form.detalles.length > 1 && (
                                            <button
                                                type="button"
                                                className="btn btn-danger btn-sm"
                                                onClick={() => eliminarDetalle(index)}
                                            >
                                                Quitar
                                            </button>
                                        )}
                                    </div>
                                ))}
                            </div>
                        )}

                        {form.detalles.length > 0 && form.proveedorId && (
                            <div className="detalles-footer">
                                <div className="form-total">Total: {fmtMoney(totalForm)}</div>
                                <button type="submit" className="btn btn-primary" disabled={cargandoProductos}>
                                    Registrar compra
                                </button>
                            </div>
                        )}
                    </div>
                </form>
            </div>

            <div className="card">
                <div className="card-header">
                    <h2>Historial de compras</h2>
                    <div className="filter-bar">
                        <select value={filtro} onChange={(e) => setFiltro(e.target.value)}>
                            <option value="">Todas</option>
                            <option value="PENDIENTE">Pendientes</option>
                            <option value="RECIBIDA">Recibidas</option>
                            <option value="CANCELADA">Canceladas</option>
                        </select>
                    </div>
                </div>

                {loading ? (
                    <p>Cargando…</p>
                ) : compras.length === 0 ? (
                    <p className="empty">No hay compras registradas.</p>
                ) : (
                    <div className="compras-historial">
                        {compras.map((compra) => (
                            <div key={compra.id} className={`compra-item ${compraExpandida === compra.id ? "compra-item-expanded" : ""}`}>
                                <div className="compra-item-header" onClick={() => setCompraExpandida(compraExpandida === compra.id ? null : compra.id)}>
                                    <div className="compra-item-info">
                                        <span className="compra-item-id">#{compra.id}</span>
                                        <span className="compra-item-proveedor">{compra.proveedorNombre}</span>
                                        <span className={`badge ${
                                            compra.estado === "PENDIENTE" ? "badge-warning" :
                                            compra.estado === "RECIBIDA" ? "badge-success" :
                                            "badge-danger"
                                        }`}>
                                            {compra.estado}
                                        </span>
                                    </div>
                                    <div className="compra-item-meta">
                                        <span className="compra-item-total">{fmtMoney(compra.total)}</span>
                                        <span className="compra-item-fecha">{compra.createdAt || "—"}</span>
                                        <span className="compra-item-toggle">{compraExpandida === compra.id ? "▲" : "▼"}</span>
                                    </div>
                                </div>

                                {compraExpandida === compra.id && (
                                    <div className="compra-item-detalle">
                                        {compra.notas && <p className="compra-nota">Notas: {compra.notas}</p>}

                                        {compra.detalles && compra.detalles.length > 0 ? (
                                            <table className="table table-sm">
                                                <thead>
                                                    <tr>
                                                        <th>Producto</th>
                                                        <th className="text-right">Cantidad</th>
                                                        <th className="text-right">Precio Unit.</th>
                                                        <th className="text-right">Subtotal</th>
                                                    </tr>
                                                </thead>
                                                <tbody>
                                                    {compra.detalles.map((d) => (
                                                        <tr key={d.id}>
                                                            <td>{d.productoNombre || "—"}</td>
                                                            <td className="text-right">{d.cantidad}</td>
                                                            <td className="text-right">{fmtMoney(d.precioUnitario)}</td>
                                                            <td className="text-right">{fmtMoney(d.subtotal)}</td>
                                                        </tr>
                                                    ))}
                                                </tbody>
                                            </table>
                                        ) : (
                                            <p className="empty">Sin detalles.</p>
                                        )}

                                        <div className="compra-acciones">
                                            {compra.estado === "PENDIENTE" && (
                                                <>
                                                    <button className="btn btn-primary btn-sm" onClick={() => cambiarEstado(compra, "RECIBIDA")}>
                                                        Recibir
                                                    </button>
                                                    <button className="btn btn-ghost btn-sm" onClick={() => cambiarEstado(compra, "CANCELADA")}>
                                                        Cancelar
                                                    </button>
                                                </>
                                            )}
                                            {compra.estado !== "RECIBIDA" && (
                                                <button className="btn btn-danger btn-sm" onClick={() => eliminar(compra)}>
                                                    Eliminar
                                                </button>
                                            )}
                                        </div>
                                    </div>
                                )}
                            </div>
                        ))}
                    </div>
                )}
            </div>
        </div>
    );
}

export default Compras;
