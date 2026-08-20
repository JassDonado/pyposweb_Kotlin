import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import Layout from "./components/Layout";
import Login from "./pages/Login";
import Dashboard from "./pages/Dashboard";
import Mesas from "./pages/Mesas";
import Pedidos from "./pages/Pedidos";
import NuevoPedido from "./pages/NuevoPedido";
import Cocina from "./pages/Cocina";
import Facturas from "./pages/Facturas";
import NuevaFactura from "./pages/NuevaFactura";
import FacturaDetalle from "./pages/FacturaDetalle";
import Productos from "./pages/Productos";
import Categorias from "./pages/Categorias";
import Clientes from "./pages/Clientes";
import Usuarios from "./pages/Usuarios";
import Inventario from "./pages/Inventario";
import Proveedores from "./pages/Proveedores";
import Compras from "./pages/Compras";
import Reportes from "./pages/Reportes";

function App() {
    return (
        <BrowserRouter>
            <Routes>
                <Route path="/login" element={<Login />} />

                <Route element={<Layout />}>
                    <Route path="/" element={<Dashboard />} />
                    <Route path="/mesas" element={<Mesas />} />
                    <Route path="/pedidos" element={<Pedidos />} />
                    <Route path="/pedidos/nuevo" element={<NuevoPedido />} />
                    <Route path="/cocina" element={<Cocina />} />
                    <Route path="/facturas" element={<Facturas />} />
                    <Route path="/facturas/nueva" element={<NuevaFactura />} />
                    <Route path="/facturas/detalle/:id" element={<FacturaDetalle />} />
                    <Route path="/productos" element={<Productos />} />
                    <Route path="/categorias" element={<Categorias />} />
                    <Route path="/clientes" element={<Clientes />} />
                    <Route path="/inventario" element={<Inventario />} />
                    <Route path="/proveedores" element={<Proveedores />} />
                    <Route path="/compras" element={<Compras />} />
                    <Route path="/usuarios" element={<Usuarios />} />
                    <Route path="/reportes" element={<Reportes />} />
                </Route>

                <Route path="*" element={<Navigate to="/" replace />} />
            </Routes>
        </BrowserRouter>
    );
}

export default App;
