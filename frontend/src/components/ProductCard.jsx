import { useState } from "react";
import { Link } from "react-router-dom";

export default function ProductCard({ product, onAddToCart }) {
  const [quantity, setQuantity] = useState(1);

  function handleAdd() {
    const qty = Math.max(1, Number(quantity) || 1);
    onAddToCart(product, qty);
    setQuantity(1);
  }

  return (
    <div className="product-card">
      <Link to={`/products/${product.id}`} className="product-thumb">
        📦
      </Link>

      <Link to={`/products/${product.id}`} className="product-title">
        {product.name}
      </Link>

      {(product.categoryName || product.brandName) && (
        <div style={{ fontSize: "12px", color: "var(--text-muted)" }}>
          {[product.categoryName, product.brandName].filter(Boolean).join(" • ")}
        </div>
      )}

      <div className="product-price">
        {Number(product.price).toLocaleString("vi-VN")} đ
      </div>

      <div className="product-qty-row">
        <label htmlFor={`qty-${product.id}`}>Số lượng:</label>
        <input
          id={`qty-${product.id}`}
          type="number"
          min="1"
          value={quantity}
          onChange={(e) => setQuantity(e.target.value)}
        />
      </div>

      <button type="button" className="btn-primary" onClick={handleAdd}>
        🛒 Thêm vào giỏ
      </button>
    </div>
  );
}
