import { useEffect, useState } from "react";
import { customerService } from "../../services/customerService";

const initialForm = {
  fullName: "",
  email: "",
  phone: "",
  address: "",
  points: 0,
};

export default function CustomerAdminPage() {
  const [customers, setCustomers] = useState([]);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(initialForm);
  const [fieldErrors, setFieldErrors] = useState({});
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  async function loadCustomers() {
    try {
      const data = await customerService.getAll();
      setCustomers(data);
    } catch (err) {
      setError("Không thể tải danh sách khách hàng từ Customer Service (port 8083).");
    }
  }

  useEffect(() => {
    loadCustomers();
  }, []);

  function resetForm() {
    setEditingId(null);
    setForm(initialForm);
    setFieldErrors({});
  }

  function handleEdit(customer) {
    setEditingId(customer.id);
    setForm({
      fullName: customer.fullName || "",
      email: customer.email || "",
      phone: customer.phone || "",
      address: customer.address || "",
      points: customer.points ?? 0,
    });
    setFieldErrors({});
    setMessage("");
    setError("");
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setFieldErrors({});
    setMessage("");
    setError("");

    const payload = {
      ...form,
      points: form.points === "" ? 0 : Number(form.points),
    };

    try {
      if (editingId) {
        await customerService.update(editingId, payload);
        setMessage("Cập nhật khách hàng thành công!");
      } else {
        await customerService.create(payload);
        setMessage("Thêm khách hàng thành công!");
      }
      resetForm();
      await loadCustomers();
    } catch (err) {
      const data = err.response?.data;
      if (data?.errors) {
        setFieldErrors(data.errors);
      }
      setError(data?.message || "Không thể lưu thông tin khách hàng!");
    }
  }

  async function handleDelete(id) {
    if (!window.confirm("Bạn có chắc muốn xóa khách hàng này?")) return;
    setMessage("");
    setError("");
    try {
      await customerService.delete(id);
      setMessage("Xóa khách hàng thành công!");
      await loadCustomers();
    } catch (err) {
      setError(err.response?.data?.message || "Không thể xóa khách hàng!");
    }
  }

  return (
    <div>
      <div className="admin-header">
        <h1>Quản lý khách hàng</h1>
      </div>

      {message && <div className="status-banner success">{message}</div>}
      {error && <div className="status-banner error">{error}</div>}

      <div className="admin-card" style={{ marginBottom: "20px" }}>
        <h3 style={{ marginBottom: "14px", color: "var(--primary-dark)" }}>
          {editingId ? `Chỉnh sửa khách hàng #${editingId}` : "Thêm khách hàng mới"}
        </h3>

        <form onSubmit={handleSubmit}>
          <div className="admin-form">
            <div className="form-group">
              <label>Họ tên</label>
              <input
                type="text"
                value={form.fullName}
                onChange={(e) => setForm({ ...form, fullName: e.target.value })}
                placeholder="Nhập họ tên khách hàng..."
              />
              {fieldErrors.fullName && (
                <span className="field-error">{fieldErrors.fullName}</span>
              )}
            </div>

            <div className="form-group">
              <label>Email</label>
              <input
                type="email"
                value={form.email}
                onChange={(e) => setForm({ ...form, email: e.target.value })}
                placeholder="example@email.com"
              />
              {fieldErrors.email && <span className="field-error">{fieldErrors.email}</span>}
            </div>

            <div className="form-group">
              <label>Số điện thoại</label>
              <input
                type="text"
                value={form.phone}
                onChange={(e) => setForm({ ...form, phone: e.target.value })}
                placeholder="0901234567"
              />
              {fieldErrors.phone && <span className="field-error">{fieldErrors.phone}</span>}
            </div>

            <div className="form-group">
              <label>Địa chỉ</label>
              <input
                type="text"
                value={form.address}
                onChange={(e) => setForm({ ...form, address: e.target.value })}
                placeholder="Nhập địa chỉ giao hàng..."
              />
              {fieldErrors.address && (
                <span className="field-error">{fieldErrors.address}</span>
              )}
            </div>

            <div className="form-group">
              <label>Điểm tích lũy</label>
              <input
                type="number"
                value={form.points}
                onChange={(e) => setForm({ ...form, points: e.target.value })}
              />
              {fieldErrors.points && <span className="field-error">{fieldErrors.points}</span>}
            </div>
          </div>

          <div className="form-actions">
            <button type="submit" className="btn-primary">
              {editingId ? "Cập nhật" : "Thêm mới"}
            </button>
            {editingId && (
              <button type="button" className="btn-outline" onClick={resetForm}>
                Hủy
              </button>
            )}
          </div>
        </form>
      </div>

      <div className="admin-card">
        <div className="admin-table-wrap">
          <table className="admin-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Họ tên</th>
                <th>Email</th>
                <th>SĐT</th>
                <th>Địa chỉ</th>
                <th>Điểm</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {customers.map((c) => (
                <tr key={c.id}>
                  <td>#{c.id}</td>
                  <td><strong>{c.fullName}</strong></td>
                  <td>{c.email}</td>
                  <td>{c.phone}</td>
                  <td>{c.address || "—"}</td>
                  <td><span className="badge">{c.points} điểm</span></td>
                  <td>
                    <div className="table-actions">
                      <button type="button" className="btn-sm" onClick={() => handleEdit(c)}>
                        Sửa
                      </button>
                      <button
                        type="button"
                        className="btn-sm danger"
                        onClick={() => handleDelete(c.id)}
                      >
                        Xóa
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
