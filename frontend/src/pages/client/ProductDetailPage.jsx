import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { productService } from "../../services/productService";
import { orderService } from "../../services/orderService";

export default function ProductDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [product, setProduct] = useState(null);
  const [quantity, setQuantity] = useState(1);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadProduct() {
      try {
        setError("");
        const data = await productService.getById(id);
        setProduct(data);
      } catch (err) {
        setError(err.response?.data?.message || "Không tìm thấy thông tin sản phẩm!");
      }
    }
    loadProduct();
  }, [id]);

  async function handleOrderNow() {
    if (!product) return;
    const qty = Math.max(1, Number(quantity) || 1);

    try {
      setLoading(true);
      const result = await orderService.create({
        items: [{ productId: product.id, quantity: qty }],
      });
      navigate("/order-success", { state: { order: result } });
    } catch (err) {
      alert(err.response?.data?.message || "Không thể đặt hàng!");
    } finally {
      setLoading(false);
    }
  }

  if (error) {
    return (
      <div className="admin-card">
        <div className="status-banner error">{error}</div>
        <Link to="/products" className="btn-outline">
          ← Quay lại danh sách sản phẩm
        </Link>
      </div>
    );
  }

  if (!product) {
    return <div className="admin-card">Đang tải thông tin sản phẩm...</div>;
  }

  return (
    <div>
      <div style={{ marginBottom: "16px" }}>
        <Link to="/products" className="btn-outline">
          ← Quay lại danh sách sản phẩm
        </Link>
      </div>

      <div
        className="admin-card"
        style={{
          display: "grid",
          gridTemplateColumns: "minmax(220px, 320px) 1fr",
          gap: "28px",
          alignItems: "center",
        }}
      >
        <div className="product-thumb" style={{ height: "240px", fontSize: "72px" }}>
          📦
        </div>

        <div style={{ display: "flex", flexDirection: "column", gap: "12px" }}>
          <div style={{ display: "flex", gap: "8px", flexWrap: "wrap" }}>
            {product.categoryName && <span className="badge">{product.categoryName}</span>}
            {product.brandName && <span className="badge">{product.brandName}</span>}
          </div>

          <h1 style={{ fontSize: "26px", color: "var(--primary-dark)" }}>{product.name}</h1>

          <div className="product-price" style={{ fontSize: "24px" }}>
            {Number(product.price).toLocaleString("vi-VN")} đ
          </div>

          <p style={{ color: "var(--text-muted)", fontSize: "14px" }}>
            Tồn kho hiện tại: <strong>{product.quantity ?? "—"}</strong> sản phẩm
          </p>

          <div style={{ display: "flex", alignItems: "center", gap: "12px", marginTop: "6px" }}>
            <label htmlFor="detail-qty" style={{ fontSize: "14px", fontWeight: 600 }}>
              Số lượng:
            </label>
            <input
              id="detail-qty"
              type="number"
              min="1"
              value={quantity}
              onChange={(e) => setQuantity(e.target.value)}
              style={{
                width: "84px",
                padding: "8px 10px",
                border: "1px solid var(--border)",
                borderRadius: "8px",
                textAlign: "center",
              }}
            />
          </div>

          <div style={{ marginTop: "8px" }}>
            <button
              type="button"
              className="btn-primary"
              disabled={loading}
              onClick={handleOrderNow}
            >
              {loading ? "Đang xử lý..." : "Đặt mua ngay"}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
