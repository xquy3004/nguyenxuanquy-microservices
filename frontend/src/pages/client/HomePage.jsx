import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { productService } from "../../services/productService";

export default function HomePage() {
  const [featuredProducts, setFeaturedProducts] = useState([]);
  const [error, setError] = useState("");

  useEffect(() => {
    async function fetchProducts() {
      try {
        const data = await productService.getAll();
        setFeaturedProducts(data.slice(0, 4));
      } catch (err) {
        setError("Không thể tải danh sách sản phẩm từ Product Service.");
      }
    }
    fetchProducts();
  }, []);

  return (
    <div>
      <section className="hero-banner">
        <div className="hero-content">
          <span className="hero-badge">FreshMart • Mua sắm tiện lợi</span>
          <h1>Mua sắm tiện lợi cho cuộc sống thêm đầy đủ</h1>
          <p>
            Khám phá danh sách sản phẩm chính hãng, chọn số lượng và đặt hàng
            nhanh chóng với hệ thống Microservices.
          </p>
          <Link to="/products" className="btn-primary">
            Khám phá sản phẩm →
          </Link>
        </div>

        <div className="hero-visual">
          <div className="emoji">🛒</div>
          <span>Giao hàng nhanh chóng</span>
        </div>
      </section>

      <section className="promo-grid">
        <div className="promo-card green">
          <h3>Sản phẩm đa dạng</h3>
          <p>Dữ liệu đồng bộ trực tiếp từ Product Service (MySQL).</p>
        </div>
        <div className="promo-card warm">
          <h3>Đặt hàng tức thì</h3>
          <p>Xử lý tính tổng tiền và lưu đơn hàng qua Order Service (SQL Server).</p>
        </div>
        <div className="promo-card mint">
          <h3>Giao hàng nhanh 2H</h3>
          <p>Trải nghiệm mua sắm tiện lợi, minh bạch giá bán mỗi ngày.</p>
        </div>
      </section>

      <section>
        <div className="section-header">
          <h2>Sản phẩm nổi bật</h2>
          <Link to="/products" className="btn-outline">
            Xem tất cả →
          </Link>
        </div>

        {error && <div className="status-banner error">{error}</div>}

        <div className="product-grid">
          {featuredProducts.map((product) => (
            <div key={product.id} className="product-card">
              <div className="product-thumb">📦</div>
              <div className="product-title">{product.name}</div>
              <div className="product-price">
                {Number(product.price).toLocaleString("vi-VN")} đ
              </div>
              <Link to="/products" className="btn-primary">
                Đi đến đặt hàng
              </Link>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
