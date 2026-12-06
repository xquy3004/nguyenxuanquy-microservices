import { NavLink, Outlet, Link } from "react-router-dom";

export default function AdminLayout() {
  return (
    <div className="admin-shell">
      <aside className="admin-sidebar">
        <h2>FreshMart Admin</h2>
        <nav className="admin-nav">
          <NavLink
            to="/admin"
            end
            className={({ isActive }) => (isActive ? "active" : "")}
          >
            Dashboard
          </NavLink>
          <NavLink
            to="/admin/categories"
            className={({ isActive }) => (isActive ? "active" : "")}
          >
            Quản lý loại sản phẩm
          </NavLink>
          <NavLink
            to="/admin/brands"
            className={({ isActive }) => (isActive ? "active" : "")}
          >
            Quản lý thương hiệu
          </NavLink>
          <NavLink
            to="/admin/products"
            className={({ isActive }) => (isActive ? "active" : "")}
          >
            Quản lý sản phẩm
          </NavLink>
          <NavLink
            to="/admin/customers"
            className={({ isActive }) => (isActive ? "active" : "")}
          >
            Quản lý khách hàng
          </NavLink>
          <NavLink
            to="/admin/orders"
            className={({ isActive }) => (isActive ? "active" : "")}
          >
            Quản lý đơn hàng
          </NavLink>
          <Link to="/" style={{ marginTop: "12px", borderTop: "1px solid rgba(255,255,255,0.15)", paddingTop: "14px" }}>
            ← Về trang Client
          </Link>
        </nav>
      </aside>

      <main className="admin-main">
        <Outlet />
      </main>
    </div>
  );
}
