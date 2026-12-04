import { useState } from "react";

export default function ProductCard({ product, onAddToCart }) {
  const [quantity, setQuantity] = useState(1);

  function handleAdd() {
    const qty = Math.max(1, Number(quantity) || 1);
    onAddToCart(product, qty);
    setQuantity(1);
  }

  return (
    <div className="product-card">
      <div className="product-thumb">📦</div>
      <div className="product-title">{product.name}</div>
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
