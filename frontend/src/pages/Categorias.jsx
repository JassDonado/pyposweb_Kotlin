import { useEffect, useState } from "react";
import { api } from "../services/api";
import { isAdmin, fmtMoney } from "../services/utils";

function Categorias() {
    const admin = isAdmin();

    const [categorias, setCategorias] = useState([]);
    const [productosPorCategoria, setProductosPorCategoria] = useState({});
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(true);

    const [editando, setEditando] = useState(null);
    const [form, setForm] = useState({ nombre: "", descripcion: "" });

    const obtenerProductosPorCategoria = (lista) =>
        Promise.all(
            lista.map((categoria) =>
                api.get(`/productos/categoria/${categoria.id}`).catch(() => [])
            )
        ).then((resultados) => {
            const map = {};
            lista.forEach((categoria, idx) => {
                map[categoria.id] = resultados[idx] || [];
            });
            return map;
        });

    const cargar = () => {
        setLoading(true);
        setError("");
        api.get("/categorias")
            .then((data) => {
                const lista = data || [];
                setCategorias(lista);
                return obtenerProductosPorCategoria(lista);
            })
            .then(setProductosPorCategoria)
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    };

    useEffect(() => {
        api.get("/categorias")
            .then((data) => {
                const lista = data || [];
                setCategorias(lista);
                return obtenerProductosPorCategoria(lista);
            })
            .then(setProductosPorCategoria)
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    }, []);

    const iniciarEdicion = (categoria) => {
        setEditando(categoria.id);
        setForm({ nombre: categoria.nombre, descripcion: categoria.descripcion || "" });
    };

    const limpiarForm = () => {
        setEditando(null);
        setForm({ nombre: "", descripcion: "" });
    };

    const guardar = async (e) => {
        e.preventDefault();

        try {
            if (editando) {
                await api.put(`/categorias/${editando}`, form);
            } else {
                await api.post("/categorias", form);
            }
            limpiarForm();
            await cargar();
        } catch (err) {
            setError(err.message);
        }
    };

    const eliminar = async (categoria) => {
        if (!window.confirm(`¿Eliminar la categoría "${categoria.nombre}"?`)) return;
        try {
            await api.delete(`/categorias/${categoria.id}`);
            await cargar();
        } catch (err) {
            setError(err.message);
        }
    };

    return (
        <div className="page">
            <div className="page-header">
                <h1>Categorías</h1>
            </div>

            <p className="page-subtitle">Menú del restaurante</p>

            {error && <div className="alert alert-error">{error}</div>}

            {admin && (
                <div className="card">
                    <h2>{editando ? `Editando categoría #${editando}` : "Nueva categoría"}</h2>
                    <form onSubmit={guardar} className="form form-inline">
                        <div className="form-field">
                            <label>Nombre</label>
                            <input
                                type="text"
                                value={form.nombre}
                                onChange={(e) => setForm({ ...form, nombre: e.target.value })}
                                required
                            />
                        </div>

                        <div className="form-field form-field-grow">
                            <label>Descripción</label>
                            <input
                                type="text"
                                value={form.descripcion}
                                onChange={(e) => setForm({ ...form, descripcion: e.target.value })}
                            />
                        </div>

                        <button type="submit" className="btn btn-primary">
                            {editando ? "Guardar" : "Crear"}
                        </button>

                        {editando && (
                            <button type="button" className="btn btn-ghost" onClick={limpiarForm}>
                                Cancelar
                            </button>
                        )}
                    </form>
                </div>
            )}

            {loading ? (
                <p>Cargando…</p>
            ) : categorias.length === 0 ? (
                <p className="empty">No hay categorías.</p>
            ) : (
                <div className="dash-grid">
                    {categorias.map((categoria) => {
                        const productos = (productosPorCategoria[categoria.id] || []).filter(
                            (p) => p.activo
                        );

                        return (
                            <div key={categoria.id} className="card">
                                <div className="card-header">
                                    <h2>{categoria.nombre}</h2>
                                    {categoria.descripcion && (
                                        <span className="cell-desc">{categoria.descripcion}</span>
                                    )}
                                </div>

                                {productos.length === 0 ? (
                                    <p className="empty">Sin productos en esta categoría.</p>
                                ) : (
                                    <div className="productos-mini-grid">
                                        {productos.map((producto) => (
                                            <div key={producto.id} className="producto-mini">
                                                <div className="producto-mini-nombre">
                                                    {producto.nombre}
                                                </div>
                                                {producto.descripcion && (
                                                    <div className="cell-desc">
                                                        {producto.descripcion}
                                                    </div>
                                                )}
                                                <div className="producto-mini-precio">
                                                    {fmtMoney(producto.precio)}
                                                </div>
                                            </div>
                                        ))}
                                    </div>
                                )}
                            </div>
                        );
                    })}
                </div>
            )}

            {admin && categorias.length > 0 && (
                <div className="card">
                    <div className="card-header">
                        <h2>Administrar categorías</h2>
                    </div>
                    <table className="table">
                        <thead>
                            <tr>
                                <th>Nombre</th>
                                <th>Descripción</th>
                                <th>Acciones</th>
                            </tr>
                        </thead>
                        <tbody>
                            {categorias.map((categoria) => (
                                <tr key={categoria.id}>
                                    <td>{categoria.nombre}</td>
                                    <td>{categoria.descripcion || "—"}</td>
                                    <td className="cell-actions">
                                        <button
                                            className="btn btn-ghost btn-sm"
                                            onClick={() => iniciarEdicion(categoria)}
                                        >
                                            Editar
                                        </button>
                                        <button
                                            className="btn btn-danger btn-sm"
                                            onClick={() => eliminar(categoria)}
                                        >
                                            Eliminar
                                        </button>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            )}
        </div>
    );
}

export default Categorias;
