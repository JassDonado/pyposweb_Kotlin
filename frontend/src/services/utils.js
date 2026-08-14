export function getToken() {
    return localStorage.getItem("token");
}

export function getUsuario() {
    try {
        return JSON.parse(localStorage.getItem("usuario") || "null");
    } catch {
        return null;
    }
}

export function getRol() {
    const usuario = getUsuario();
    return usuario?.rol || null;
}

export function isAdmin() {
    return getRol() === "ADMIN";
}

export function hasRol(...roles) {
    return roles.includes(getRol());
}

export function logout() {
    localStorage.removeItem("token");
    localStorage.removeItem("usuario");
}

export function fmtMoney(value) {
    const numero = Number(value || 0);
    return "$" + numero.toLocaleString("es-CO", {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    });
}

export function fmtFecha(value) {
    if (!value) return "—";
    const fecha = new Date(value);
    if (isNaN(fecha.getTime())) return "—";
    return fecha.toLocaleString("es-CO", {
        day: "2-digit",
        month: "2-digit",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit"
    });
}

export function fmtFechaCorta(value) {
    if (!value) return "—";
    const fecha = new Date(value);
    if (isNaN(fecha.getTime())) return "—";
    return fecha.toLocaleDateString("es-CO", {
        day: "2-digit",
        month: "2-digit",
        year: "numeric"
    });
}
