import { NavLink, Link } from "react-router-dom";

export default function Header() {
  return (
    <header className="site-header">
      <div className="container">
        <div className="header-top">
          <Link to="/" className="brand-logo">
            <div className="brand-icon">F</div>
            <div className="brand-text">
              <strong>FreshMart</strong>
              <span>Tiện lợi mỗi ngày</span>
            </div>
          </Link>

          <div className="header-search">
            <span>🔍</span>
            <input
              type="text"
              placeholder="Tìm kiếm sản phẩm..."
              readOnly
            />
          </div>

          <div className="header-actions">
            <Link to="/admin" className="btn-outline">
              Quản trị
            </Link>
            <Link to="/products" className="btn-primary">
              🛒 Mua sắm ngay
            </Link>
          </div>
        </div>
      </div>

      <nav className="header-nav">
        <div className="container">
          <div className="nav-links">
            <NavLink
              to="/"
              end
              className={({ isActive }) => `nav-link ${isActive ? "active" : ""}`}
            >
              Trang chủ
            </NavLink>
            <NavLink
              to="/products"
              className={({ isActive }) => `nav-link ${isActive ? "active" : ""}`}
            >
              Danh sách sản phẩm
            </NavLink>
            <NavLink
              to="/admin"
              className={({ isActive }) => `nav-link ${isActive ? "active" : ""}`}
            >
              Trang quản trị
            </NavLink>
          </div>
        </div>
      </nav>
    </header>
  );
}
