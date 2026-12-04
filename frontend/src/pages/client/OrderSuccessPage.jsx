import { Link, useLocation } from "react-router-dom";

export default function OrderSuccessPage() {
  const location = useLocation();
  const order = location.state?.order;

  return (
    <div className="success-card">
      <div className="success-icon">✓</div>
      <h2>Đặt hàng thành công!</h2>
      <p style={{ color: "var(--text-muted)", marginTop: "8px" }}>
        Đơn hàng của bạn đã được tạo và lưu vào hệ thống Order Service.
      </p>

      {order && (
        <div className="success-info">
          <p>
            <span>Mã đơn hàng:</span>
            <strong>#{order.id}</strong>
          </p>
          <p>
            <span>Tổng tiền:</span>
            <strong style={{ color: "var(--danger)" }}>
              {Number(order.totalAmount).toLocaleString("vi-VN")} đ
            </strong>
          </p>
        </div>
      )}

      <div style={{ display: "flex", gap: "12px", justifyContent: "center" }}>
        <Link to="/products" className="btn-primary">
          Tiếp tục mua sắm
        </Link>
        <Link to="/" className="btn-outline">
          Về trang chủ
        </Link>
      </div>
    </div>
  );
}
