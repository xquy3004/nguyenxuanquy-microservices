import { useState } from "react";
import { NavLink, Link, useNavigate } from "react-router-dom";

export default function Header() {
  const [keyword, setKeyword] = useState("");
  const navigate = useNavigate();

  function handleSearch(e) {
    e.preventDefault();
    const q = keyword.trim();
    if (q) {
      navigate(`/products?q=${encodeURIComponent(q)}`);
    } else {
      navigate("/products");
    }
  }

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

          <form className="header-search" onSubmit={handleSearch}>
            <span>🔍</span>
            <input
              type="text"
              value={keyword}
              onChange={(e) => setKeyword(e.target.value)}
              placeholder="Tìm kiếm sản phẩm..."
            />
          </form>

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
