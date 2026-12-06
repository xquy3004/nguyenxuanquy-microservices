import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { categoryService } from "../../services/categoryService";
import { brandService } from "../../services/brandService";
import { productService } from "../../services/productService";
import { orderService } from "../../services/orderService";
import { customerService } from "../../services/customerService";

export default function DashboardPage() {
  const [stats, setStats] = useState({
    categories: 0,
    brands: 0,
    products: 0,
    customers: 0,
    orders: 0,
    revenue: 0,
  });
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadStats() {
      try {
        setError("");
        const [categories, brands, products, customers, orders] = await Promise.all([
          categoryService.getAll(),
          brandService.getAll(),
          productService.getAll(),
          customerService.getAll(),
          orderService.getAll(),
        ]);

        const revenue = orders.reduce(
          (sum, order) => sum + Number(order.totalAmount || 0),
          0
        );

        setStats({
          categories: categories.length,
          brands: brands.length,
          products: products.length,
          customers: customers.length,
          orders: orders.length,
          revenue,
        });
      } catch (err) {
        setError("Không thể tải đầy đủ thống kê. Hãy đảm bảo cả 3 Microservices (8081, 8082, 8083) đang chạy.");
      }
    }
    loadStats();
  }, []);

  return (
    <div>
      <div className="admin-header">
        <h1>Tổng quan quản trị (Dashboard)</h1>
      </div>

      {error && <div className="status-banner error">{error}</div>}

      <div className="stats-grid">
        <div className="stat-card">
          <span>Loại sản phẩm</span>
          <strong>{stats.categories}</strong>
        </div>
        <div className="stat-card">
          <span>Thương hiệu</span>
          <strong>{stats.brands}</strong>
        </div>
        <div className="stat-card">
          <span>Sản phẩm</span>
          <strong>{stats.products}</strong>
        </div>
        <div className="stat-card">
          <span>Khách hàng</span>
          <strong>{stats.customers}</strong>
        </div>
        <div className="stat-card">
          <span>Đơn hàng</span>
          <strong>{stats.orders}</strong>
        </div>
        <div className="stat-card">
          <span>Tổng doanh thu</span>
          <strong style={{ color: "var(--danger)", fontSize: "20px" }}>
            {stats.revenue.toLocaleString("vi-VN")} đ
          </strong>
        </div>
      </div>

      <div className="admin-card">
        <h3 style={{ marginBottom: "12px", color: "var(--primary-dark)" }}>
          Truy cập nhanh các chức năng CRUD
        </h3>
        <div className="form-actions" style={{ flexWrap: "wrap" }}>
          <Link to="/admin/categories" className="btn-outline">
            Quản lý loại sản phẩm
          </Link>
          <Link to="/admin/brands" className="btn-outline">
            Quản lý thương hiệu
          </Link>
          <Link to="/admin/products" className="btn-outline">
            Quản lý sản phẩm
          </Link>
          <Link to="/admin/customers" className="btn-outline">
            Quản lý khách hàng
          </Link>
          <Link to="/admin/orders" className="btn-primary">
            Quản lý đơn hàng
          </Link>
        </div>
      </div>
    </div>
  );
}
