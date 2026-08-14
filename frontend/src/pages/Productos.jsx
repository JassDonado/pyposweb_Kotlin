import { useEffect, useMemo, useState } from "react";
import { api } from "../services/api";
import { fmtMoney, isAdmin } from "../services/utils";

function Productos() {
    const admin = isAdmin();

    const [productos, setProductos] = useState([]);
    const [categorias, setCategorias] = useState([]);
    const [busqueda, setBusqueda] = useState("");
    const [categoriaFiltro, setCategoriaFiltro] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(true);

    const [editando, setEditando] = useState(null);
    const [mostrarForm, setMostrarForm] = useState(false);
    const [form, setForm] = useState({
        nombre: "",
        descripcion: "",
        precio: "",
        stock: "",
        categoriaId: ""
    });

    const cargar = () => {
        Promise.all([
            api.get("/productos"),
            api.get("/categorias").catch(() => [])
        ])
            .then(([productosData, categoriasData]) => {
                setProductos(productosData || []);
                setCategorias(categoriasData || []);
            })
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    };

    useEffect(() => {
        cargar();
    }, []);

    const productosFiltrados = useMemo(() => {
        return productos.filter((producto) => {
            const coincideBusqueda = producto.nombre
                .toLowerCase()
                .includes(busqueda.toLowerCase());
            const coincideCategoria =
                !categoriaFiltro || String(producto.categoriaId) === categoriaFiltro;
            return coincideBusqueda && coincideCategoria;
        });
    }, [productos, busqueda, categoriaFiltro]);

    const iniciarEdicion = (producto) => {
        setEditando(producto.id);
        setMostrarForm(true);
        setForm({
            nombre: producto.nombre,
            descripcion: producto.descripcion || "",
            precio: producto.precio,
            stock: producto.stock,
            categoriaId: producto.categoriaId ? String(producto.categoriaId) : ""
        });
        window.scrollTo({ top: 0, behavior: "smooth" });
    };

    const iniciarNuevo = () => {
        setEditando(null);
        setMostrarForm(true);
        setForm({ nombre: "", descripcion: "", precio: "", stock: "", categoriaId: "" });
        window.scrollTo({ top: 0, behavior: "smooth" });
    };

    const limpiarForm = () => {
        setEditando(null);
        setMostrarForm(false);
        setForm({ nombre: "", descripcion: "", precio: "", stock: "", categoriaId: "" });
    };

    const guardar = async (e) => {
        e.preventDefault();

        const body = {
            nombre: form.nombre,
            descripcion: form.descripcion || null,
            precio: Number(form.precio),
            stock: Number(form.stock || 0),
            categoriaId: form.categoriaId ? Number(form.categoriaId) : null
        };

        try {
            if (editando) {
                await api.put(`/productos/${editando}`, body);
            } else {
                await api.post("/productos", body);
            }
            limpiarForm();
            await cargar();
        } catch (err) {
            setError(err.message);
        }
    };

    const toggleActivo = async (producto) => {
        try {
            await api.patch(`/productos/${producto.id}/estado`);
            await cargar();
        } catch (err) {
            setError(err.message);
        }
    };

    const eliminar = async (producto) => {
        if (!window.confirm(`¿Eliminar "${producto.nombre}"?`)) return;
        try {
            await api.delete(`/productos/${producto.id}`);
            await cargar();
        } catch (err) {
            setError(err.message);
        }
    };

    const actualizarStock = async (producto, stock) => {
        try {
            await api.patch(`/productos/${producto.id}/stock`, Number(stock));
            await cargar();
        } catch (err) {
            setError(err.message);
        }
    };

    return (
        <div className="page">
            <div className="page-header">
                <h1>Productos</h1>
                {admin && (
                    <div className="page-actions">
                        {mostrarForm ? (
                            <button className="btn btn-ghost" onClick={limpiarForm}>
                                Cancelar
                            </button>
                        ) : (
                            <button
                                className="btn btn-primary"
                                onClick={iniciarNuevo}
                            >
                                + Nuevo producto
                            </button>
                        )}
                    </div>
                )}
            </div>

            <p className="page-subtitle">Catálogo de productos</p>

            {error && <div className="alert alert-error">{error}</div>}

            {admin && mostrarForm && (
                <div className="card">
                    <h2>{editando ? `Editando producto #${editando}` : "Nuevo producto"}</h2>
                    <form onSubmit={guardar} className="form form-grid">
                        <div className="form-field">
                            <label>Nombre</label>
                            <input
                                type="text"
                                value={form.nombre}
                                onChange={(e) => setForm({ ...form, nombre: e.target.value })}
                                required
                            />
                        </div>

                        <div className="form-field">
                            <label>Categoría</label>
                            <select
                                value={form.categoriaId}
                                onChange={(e) => setForm({ ...form, categoriaId: e.target.value })}
                            >
                                <option value="">Sin categoría</option>
                                {categorias.map((categoria) => (
                                    <option key={categoria.id} value={categoria.id}>
                                        {categoria.nombre}
                                    </option>
                                ))}
                            </select>
                        </div>

                        <div className="form-field">
                            <label>Precio</label>
                            <input
                                type="number"
                                min="0"
                                step="0.01"
                                value={form.precio}
                                onChange={(e) => setForm({ ...form, precio: e.target.value })}
                                required
                            />
                        </div>

                        <div className="form-field">
                            <label>Stock</label>
                            <input
                                type="number"
                                min="0"
                                value={form.stock}
                                onChange={(e) => setForm({ ...form, stock: e.target.value })}
                            />
                        </div>

                        <div className="form-field form-field-full">
                            <label>Descripción</label>
                            <textarea
                                rows="2"
                                value={form.descripcion}
                                onChange={(e) => setForm({ ...form, descripcion: e.target.value })}
                            />
                        </div>

                        <button type="submit" className="btn btn-primary">
                            {editando ? "Guardar cambios" : "Crear producto"}
                        </button>
                    </form>
                </div>
            )}

            <div className="filter-bar">
                <input
                    type="text"
                    placeholder="Buscar producto…"
                    value={busqueda}
                    onChange={(e) => setBusqueda(e.target.value)}
                />

                <select
                    value={categoriaFiltro}
                    onChange={(e) => setCategoriaFiltro(e.target.value)}
                >
                    <option value="">Todas las categorías</option>
                    {categorias.map((categoria) => (
                        <option key={categoria.id} value={categoria.id}>
                            {categoria.nombre}
                        </option>
                    ))}
                </select>
            </div>

            {loading ? (
                <p>Cargando…</p>
            ) : productosFiltrados.length === 0 ? (
                <p className="empty">No hay productos.</p>
            ) : (
                <div className="card">
                    <table className="table">
                        <thead>
                            <tr>
                                <th>Nombre</th>
                                <th>Categoría</th>
                                <th>Precio</th>
                                <th>Stock</th>
                                <th>Estado</th>
                                {admin && <th>Acciones</th>}
                            </tr>
                        </thead>
                        <tbody>
                            {productosFiltrados.map((producto) => (
                                <tr key={producto.id}>
                                    <td>
                                        {producto.nombre}
                                        {producto.descripcion && (
                                            <div className="cell-desc">{producto.descripcion}</div>
                                        )}
                                    </td>
                                    <td>{producto.categoriaNombre || "—"}</td>
                                    <td>{fmtMoney(producto.precio)}</td>
                                    <td>
                                        {admin ? (
                                            <input
                                                type="number"
                                                min="0"
                                                defaultValue={producto.stock}
                                                className="input-sm"
                                                onBlur={(e) => {
                                                    if (Number(e.target.value) !== producto.stock) {
                                                        actualizarStock(producto, e.target.value);
                                                    }
                                                }}
                                            />
                                        ) : (
                                            producto.stock
                                        )}
                                    </td>
                                    <td>
                                        <span className={`badge ${producto.activo ? "badge-success" : "badge-danger"}`}>
                                            {producto.activo ? "ACTIVO" : "INACTIVO"}
                                        </span>
                                    </td>
                                    {admin && (
                                        <td className="cell-actions">
                                            <button
                                                className="btn btn-ghost btn-sm"
                                                onClick={() => iniciarEdicion(producto)}
                                            >
                                                Editar
                                            </button>
                                            <button
                                                className="btn btn-ghost btn-sm"
                                                onClick={() => toggleActivo(producto)}
                                            >
                                                {producto.activo ? "Desactivar" : "Activar"}
                                            </button>
                                            <button
                                                className="btn btn-danger btn-sm"
                                                onClick={() => eliminar(producto)}
                                            >
                                                Eliminar
                                            </button>
                                        </td>
                                    )}
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            )}
        </div>
    );
}

export default Productos;
