import { NavLink, Navigate, Outlet, useNavigate } from "react-router-dom";
import { getRol, getUsuario, logout } from "../services/utils";

const NAV_ITEMS = [
    { to: "/", label: "Dashboard", icon: "🏠", roles: ["ADMIN", "CAJERO", "MESERO"] },
    { to: "/pedidos", label: "Pedidos", icon: "🧾", roles: ["ADMIN", "CAJERO", "MESERO"] },
    { to: "/mesas", label: "Mesas", icon: "🪑", roles: ["ADMIN", "CAJERO", "MESERO"] },
    { to: "/cocina", label: "Cocina", icon: "👨‍🍳", roles: ["ADMIN", "CAJERO", "MESERO"] },
    { to: "/facturas", label: "Facturas", icon: "💵", roles: ["ADMIN", "CAJERO"] },
    { to: "/productos", label: "Productos", icon: "🍔", roles: ["ADMIN", "CAJERO", "MESERO"] },
    { to: "/categorias", label: "Categorías", icon: "🏷️", roles: ["ADMIN", "CAJERO", "MESERO"] },
    { to: "/clientes", label: "Clientes", icon: "👤", roles: ["ADMIN", "CAJERO", "MESERO"] },
    { to: "/inventario", label: "Inventario", icon: "📦", roles: ["ADMIN", "CAJERO"] },
    { to: "/proveedores", label: "Proveedores", icon: "🚚", roles: ["ADMIN"] },
    { to: "/compras", label: "Compras", icon: "🛒", roles: ["ADMIN"] },
    { to: "/usuarios", label: "Usuarios", icon: "👥", roles: ["ADMIN"] },
    { to: "/reportes", label: "Reportes", icon: "📊", roles: ["ADMIN"] }
];

const ROL_LABEL = {
    ADMIN: "Administrador",
    CAJERO: "Cajero",
    MESERO: "Mesero"
};

function Layout() {
    const navigate = useNavigate();
    const rol = getRol();
    const usuario = getUsuario();

    if (!rol) {
        return <Navigate to="/login" replace />;
    }

    const items = NAV_ITEMS.filter((item) => item.roles.includes(rol));

    const handleLogout = () => {
        logout();
        navigate("/login");
    };

    return (
        <div className="layout">
            <aside className="sidebar">
                <div className="sidebar-brand">
                    <span className="brand-logo">POS</span>
                    <span className="brand-name">POSWEB</span>
                </div>

                <nav className="sidebar-nav">
                    {items.map((item) => (
                        <NavLink
                            key={item.to}
                            to={item.to}
                            end={item.to === "/"}
                            className={({ isActive }) =>
                                "nav-link" + (isActive ? " active" : "")
                            }
                        >
                            <span className="nav-icon">{item.icon}</span>
                            <span>{item.label}</span>
                        </NavLink>
                    ))}
                </nav>

                <div className="sidebar-user">
                    <div className="user-info">
                        <div className="user-name">{usuario?.nombre || "Usuario"}</div>
                        <div className="user-rol">{ROL_LABEL[rol] || rol}</div>
                    </div>
                    <button className="btn btn-ghost btn-sm" onClick={handleLogout}>
                        Salir
                    </button>
                </div>
            </aside>

            <main className="content">
                <Outlet />
            </main>
        </div>
    );
}

export default Layout;
