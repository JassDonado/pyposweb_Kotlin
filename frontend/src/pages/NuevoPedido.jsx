import { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import { api } from "../services/api";
import { fmtMoney, getUsuario } from "../services/utils";

function NuevoPedido() {
    const navigate = useNavigate();

    const [mesas, setMesas] = useState([]);
    const [clientes, setClientes] = useState([]);
    const [productos, setProductos] = useState([]);
    const [categorias, setCategorias] = useState([]);

    const [mesaId, setMesaId] = useState("");
    const [clienteNombre, setClienteNombre] = useState("");
    const [nota, setNota] = useState("");
    const [busqueda, setBusqueda] = useState("");
    const [categoriaFiltro, setCategoriaFiltro] = useState("");
    const [items, setItems] = useState([]);
    const [error, setError] = useState("");
    const [enviando, setEnviando] = useState(false);

    useEffect(() => {
        const load = async () => {
            try {
                const [mesasData, clientesData, productosData, categoriasData] =
                    await Promise.all([
                        api.get("/mesas"),
                        api.get("/clientes").catch(() => []),
                        api.get("/productos?activos=true"),
                        api.get("/categorias").catch(() => [])
                    ]);

                setMesas(mesasData || []);
                setClientes(clientesData || []);
                setProductos(productosData || []);
                setCategorias(categoriasData || []);
            } catch (err) {
                setError(err.message);
            }
        };

        load();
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

    const total = items.reduce((acc, item) => acc + item.subtotal, 0);

    const agregarItem = (producto) => {
        setItems((prev) => {
            const existente = prev.find((item) => item.productoId === producto.id);
            if (existente) {
                return prev.map((item) =>
                    item.productoId === producto.id
                        ? { ...item, cantidad: item.cantidad + 1, subtotal: (item.cantidad + 1) * item.precio }
                        : item
                );
            }
            return [
                ...prev,
                {
                    productoId: producto.id,
                    nombre: producto.nombre,
                    precio: Number(producto.precio),
                    cantidad: 1,
                    subtotal: Number(producto.precio)
                }
            ];
        });
    };

    const cambiarCantidad = (productoId, cantidad) => {
        setItems((prev) =>
            prev.map((item) =>
                item.productoId === productoId
                    ? { ...item, cantidad, subtotal: cantidad * item.precio }
                    : item
            )
        );
    };

    const quitarItem = (productoId) => {
        setItems((prev) => prev.filter((item) => item.productoId !== productoId));
    };

    const enviar = async (e) => {
        e.preventDefault();

        if (items.length === 0) {
            setError("Agrega al menos un producto.");
            return;
        }

        const usuario = getUsuario();
        if (!usuario?.usuarioId) {
            setError("No se pudo identificar al usuario. Vuelve a iniciar sesión.");
            return;
        }

        setEnviando(true);
        setError("");

        try {
            await api.post("/pedidos", {
                mesaId: mesaId ? Number(mesaId) : null,
                usuarioId: usuario.usuarioId,
                clienteNombre: clienteNombre.trim() || null,
                nota: nota || null,
                items: items.map((item) => ({
                    productoId: item.productoId,
                    cantidad: item.cantidad
                }))
            });

            navigate("/pedidos");
        } catch (err) {
            setError(err.message);
        } finally {
            setEnviando(false);
        }
    };

    return (
        <div className="page">
            <div className="page-header">
                <h1>Nuevo pedido</h1>
            </div>

            <p className="page-subtitle">Selecciona mesa, productos y crea la orden</p>

            {error && <div className="alert alert-error">{error}</div>}

            <form onSubmit={enviar}>
                <div className="dash-grid">
                    <div className="card">
                        <h2>Datos del pedido</h2>

                        <div className="form">
                            <div className="form-field">
                                <label>Mesa</label>
                                <select value={mesaId} onChange={(e) => setMesaId(e.target.value)}>
                                    <option value="">Sin mesa</option>
                                    {mesas
                                        .filter((mesa) => mesa.estado === "DISPONIBLE")
                                        .map((mesa) => (
                                            <option key={mesa.id} value={mesa.id}>
                                                Mesa {mesa.numero} · {mesa.estado}
                                            </option>
                                        ))}
                                </select>
                                <p className="cell-desc">
                                    Solo se muestran mesas disponibles. Las ocupadas tienen un pedido abierto.
                                </p>
                            </div>

                            <div className="form-field">
                                <label>Cliente (opcional)</label>
                                <input
                                    type="text"
                                    list="lista-clientes"
                                    value={clienteNombre}
                                    onChange={(e) => setClienteNombre(e.target.value)}
                                    placeholder="Nombre del cliente"
                                />
                                <datalist id="lista-clientes">
                                    {clientes.map((cliente) => (
                                        <option key={cliente.id} value={cliente.nombre} />
                                    ))}
                                </datalist>
                                <p className="cell-desc">
                                    Si el nombre no existe se crea automáticamente en la base de clientes.
                                </p>
                            </div>

                            <div className="form-field">
                                <label>Nota</label>
                                <textarea
                                    rows="3"
                                    value={nota}
                                    onChange={(e) => setNota(e.target.value)}
                                    placeholder="Indicaciones para la cocina"
                                />
                            </div>
                        </div>
                    </div>

                    <div className="card">
                        <div className="card-header">
                            <h2>Productos ({items.length})</h2>
                        </div>

                        {items.length === 0 ? (
                            <p className="empty">Sin productos seleccionados.</p>
                        ) : (
                            <ul className="cart-list">
                                {items.map((item) => (
                                    <li key={item.productoId}>
                                        <span className="cart-nombre">{item.nombre}</span>
                                        <span className="cart-cantidad">
                                            <button
                                                type="button"
                                                className="btn btn-ghost btn-sm"
                                                onClick={() =>
                                                    cambiarCantidad(item.productoId, Math.max(1, item.cantidad - 1))
                                                }
                                            >
                                                −
                                            </button>
                                            {item.cantidad}
                                            <button
                                                type="button"
                                                className="btn btn-ghost btn-sm"
                                                onClick={() => cambiarCantidad(item.productoId, item.cantidad + 1)}
                                            >
                                                +
                                            </button>
                                        </span>
                                        <span className="cart-subtotal">{fmtMoney(item.subtotal)}</span>
                                        <button
                                            type="button"
                                            className="btn btn-danger btn-sm"
                                            onClick={() => quitarItem(item.productoId)}
                                        >
                                            ×
                                        </button>
                                    </li>
                                ))}
                            </ul>
                        )}

                        <div className="cart-total">
                            <span>Total</span>
                            <strong>{fmtMoney(total)}</strong>
                        </div>
                    </div>
                </div>

                <div className="card">
                    <h2>Agregar productos</h2>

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

                    {productosFiltrados.length === 0 ? (
                        <p className="empty">No hay productos que coincidan.</p>
                    ) : (
                        <div className="productos-mini-grid">
                            {productosFiltrados.map((producto) => (
                                <div key={producto.id} className="producto-mini">
                                    <div className="producto-mini-nombre">{producto.nombre}</div>
                                    <div className="producto-mini-precio">{fmtMoney(producto.precio)}</div>
                                    <button
                                        type="button"
                                        className="btn btn-primary btn-sm btn-block"
                                        onClick={() => agregarItem(producto)}
                                        disabled={producto.stock <= 0}
                                    >
                                        {producto.stock > 0 ? "Agregar" : "Sin stock"}
                                    </button>
                                </div>
                            ))}
                        </div>
                    )}
                </div>

                <button
                    type="submit"
                    className="btn btn-primary btn-lg"
                    disabled={enviando}
                >
                    {enviando ? "Creando…" : "Crear pedido"}
                </button>
            </form>
        </div>
    );
}

export default NuevoPedido;
