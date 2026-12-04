export default function Cart({
  selectedProducts,
  loading,
  onUpdateQuantity,
  onRemove,
  onCreateOrder,
}) {
  const totalAmount = selectedProducts.reduce(
    (sum, item) => sum + Number(item.price) * Number(item.quantity),
    0
  );

  return (
    <aside className="cart-box">
      <div className="cart-header">
        <h3>🛒 Giỏ hàng ({selectedProducts.length})</h3>
      </div>

      {selectedProducts.length === 0 ? (
        <div className="cart-empty">
          Chưa có sản phẩm nào trong giỏ hàng. Hãy chọn sản phẩm bên trái để đặt hàng.
        </div>
      ) : (
        <>
          <div className="cart-items">
            {selectedProducts.map((item) => (
              <div key={item.id} className="cart-item">
                <div className="cart-item-top">
                  <div>
                    <div className="cart-item-name">{item.name}</div>
                    <div className="cart-item-price">
                      {Number(item.price).toLocaleString("vi-VN")} đ
                    </div>
                  </div>
                  <button
                    type="button"
                    className="btn-remove"
                    onClick={() => onRemove(item.id)}
                    title="Xóa khỏi giỏ"
                  >
                    Xóa
                  </button>
                </div>

                <div className="cart-item-controls">
                  <div className="qty-stepper">
                    <button
                      type="button"
                      className="qty-btn"
                      onClick={() => onUpdateQuantity(item.id, item.quantity - 1)}
                    >
                      −
                    </button>
                    <span>{item.quantity}</span>
                    <button
                      type="button"
                      className="qty-btn"
                      onClick={() => onUpdateQuantity(item.id, item.quantity + 1)}
                    >
                      +
                    </button>
                  </div>
                  <strong>
                    {(Number(item.price) * Number(item.quantity)).toLocaleString("vi-VN")} đ
                  </strong>
                </div>
              </div>
            ))}
          </div>

          <div className="cart-summary">
            <div className="cart-total-row">
              <span>Tổng tiền dự kiến:</span>
              <span className="cart-total-amount">
                {totalAmount.toLocaleString("vi-VN")} đ
              </span>
            </div>

            <button
              type="button"
              className="btn-primary"
              disabled={loading}
              onClick={onCreateOrder}
            >
              {loading ? "Đang xử lý..." : "Đặt hàng"}
            </button>
          </div>
        </>
      )}
    </aside>
  );
}
