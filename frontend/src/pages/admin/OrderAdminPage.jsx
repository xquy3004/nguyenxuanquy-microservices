import { useEffect, useState } from "react";
import { orderService } from "../../services/orderService";

const STATUS_OPTIONS = ["PENDING", "CONFIRMED", "SHIPPING", "COMPLETED", "CANCELLED"];

export default function OrderAdminPage() {
  const [orders, setOrders] = useState([]);
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  async function loadOrders() {
    try {
      const data = await orderService.getAll();
      setOrders(data);
    } catch (err) {
      setError("Không thể tải danh sách đơn hàng từ Order Service.");
    }
  }

  useEffect(() => {
    loadOrders();
  }, []);

  async function handleStatusChange(orderId, newStatus) {
    setMessage("");
    setError("");
    try {
      const updated = await orderService.update(orderId, { status: newStatus });
      setMessage(`Đã cập nhật trạng thái đơn hàng #${orderId} thành ${newStatus}.`);
      setOrders((prev) => prev.map((o) => (o.id === orderId ? updated : o)));
      if (selectedOrder?.id === orderId) {
        setSelectedOrder(updated);
      }
    } catch (err) {
      setError(err.response?.data?.message || "Không thể cập nhật trạng thái đơn hàng!");
    }
  }

  async function handleDelete(orderId) {
    if (!window.confirm(`Bạn có chắc muốn xóa đơn hàng #${orderId}?`)) return;
    setMessage("");
    setError("");
    try {
      await orderService.delete(orderId);
      setMessage(`Đã xóa đơn hàng #${orderId}.`);
      if (selectedOrder?.id === orderId) {
        setSelectedOrder(null);
      }
      await loadOrders();
    } catch (err) {
      setError(err.response?.data?.message || "Không thể xóa đơn hàng!");
    }
  }

  return (
    <div>
      <div className="admin-header">
        <h1>Quản lý đơn hàng</h1>
      </div>

      {message && <div className="status-banner success">{message}</div>}
      {error && <div className="status-banner error">{error}</div>}

      <div className="admin-card" style={{ marginBottom: "20px" }}>
        <div className="admin-table-wrap">
          <table className="admin-table">
            <thead>
              <tr>
                <th>Mã ĐH</th>
                <th>Mã KH</th>
                <th>Số mặt hàng</th>
                <th>Tổng tiền</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {orders.length === 0 ? (
                <tr>
                  <td colSpan="6" style={{ textAlign: "center", color: "var(--text-muted)" }}>
                    Chưa có đơn hàng nào.
                  </td>
                </tr>
              ) : (
                orders.map((order) => (
                  <tr key={order.id}>
                    <td><strong>#{order.id}</strong></td>
                    <td>{order.customerId}</td>
                    <td>{order.items?.length || 0}</td>
                    <td style={{ color: "var(--danger)", fontWeight: 600 }}>
                      {Number(order.totalAmount).toLocaleString("vi-VN")} đ
                    </td>
                    <td>
                      <select
                        value={order.status}
                        onChange={(e) => handleStatusChange(order.id, e.target.value)}
                        style={{
                          padding: "6px 10px",
                          borderRadius: "6px",
                          border: "1px solid var(--border)",
                        }}
                      >
                        {STATUS_OPTIONS.map((st) => (
                          <option key={st} value={st}>
                            {st}
                          </option>
                        ))}
                      </select>
                    </td>
                    <td>
                      <div className="table-actions">
                        <button
                          type="button"
                          className="btn-sm"
                          onClick={() => setSelectedOrder(order)}
                        >
                          Chi tiết
                        </button>
                        <button
                          type="button"
                          className="btn-sm danger"
                          onClick={() => handleDelete(order.id)}
                        >
                          Xóa
                        </button>
                      </div>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {selectedOrder && (
        <div className="admin-card">
          <div className="admin-header" style={{ marginBottom: "12px" }}>
            <h3 style={{ color: "var(--primary-dark)" }}>
              Chi tiết đơn hàng #{selectedOrder.id} ({selectedOrder.status})
            </h3>
            <button
              type="button"
              className="btn-sm"
              onClick={() => setSelectedOrder(null)}
            >
              Đóng
            </button>
          </div>

          <div className="admin-table-wrap">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Mã sản phẩm (Product ID)</th>
                  <th>Số lượng</th>
                  <th>Đơn giá</th>
                  <th>Thành tiền</th>
                </tr>
              </thead>
              <tbody>
                {(selectedOrder.items || []).map((item) => (
                  <tr key={item.id}>
                    <td>#{item.id}</td>
                    <td>SP #{item.productId}</td>
                    <td>{item.quantity}</td>
                    <td>{Number(item.unitPrice).toLocaleString("vi-VN")} đ</td>
                    <td>
                      <strong>
                        {(Number(item.unitPrice) * Number(item.quantity)).toLocaleString("vi-VN")} đ
                      </strong>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
