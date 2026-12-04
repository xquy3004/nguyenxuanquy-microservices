import { useEffect, useState } from "react";
import { brandService } from "../../services/brandService";

export default function BrandAdminPage() {
  const [brands, setBrands] = useState([]);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState({ name: "", description: "" });
  const [fieldErrors, setFieldErrors] = useState({});
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  async function loadBrands() {
    try {
      const data = await brandService.getAll();
      setBrands(data);
    } catch (err) {
      setError("Không thể tải danh sách thương hiệu.");
    }
  }

  useEffect(() => {
    loadBrands();
  }, []);

  function resetForm() {
    setEditingId(null);
    setForm({ name: "", description: "" });
    setFieldErrors({});
  }

  function handleEdit(brand) {
    setEditingId(brand.id);
    setForm({
      name: brand.name || "",
      description: brand.description || "",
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

    try {
      if (editingId) {
        await brandService.update(editingId, form);
        setMessage("Cập nhật thương hiệu thành công!");
      } else {
        await brandService.create(form);
        setMessage("Thêm thương hiệu thành công!");
      }
      resetForm();
      await loadBrands();
    } catch (err) {
      const data = err.response?.data;
      if (data?.errors) {
        setFieldErrors(data.errors);
      }
      setError(data?.message || "Không thể lưu thương hiệu!");
    }
  }

  async function handleDelete(id) {
    if (!window.confirm("Bạn có chắc muốn xóa thương hiệu này?")) return;
    setMessage("");
    setError("");
    try {
      await brandService.delete(id);
      setMessage("Xóa thương hiệu thành công!");
      await loadBrands();
    } catch (err) {
      setError(err.response?.data?.message || "Không thể xóa thương hiệu!");
    }
  }

  return (
    <div>
      <div className="admin-header">
        <h1>Quản lý thương hiệu</h1>
      </div>

      {message && <div className="status-banner success">{message}</div>}
      {error && <div className="status-banner error">{error}</div>}

      <div className="admin-card" style={{ marginBottom: "20px" }}>
        <h3 style={{ marginBottom: "14px", color: "var(--primary-dark)" }}>
          {editingId ? `Chỉnh sửa thương hiệu #${editingId}` : "Thêm thương hiệu mới"}
        </h3>

        <form onSubmit={handleSubmit}>
          <div className="admin-form">
            <div className="form-group">
              <label>Tên thương hiệu</label>
              <input
                type="text"
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                placeholder="Nhập tên thương hiệu..."
              />
              {fieldErrors.name && <span className="field-error">{fieldErrors.name}</span>}
            </div>

            <div className="form-group">
              <label>Mô tả</label>
              <input
                type="text"
                value={form.description}
                onChange={(e) => setForm({ ...form, description: e.target.value })}
                placeholder="Nhập mô tả..."
              />
              {fieldErrors.description && (
                <span className="field-error">{fieldErrors.description}</span>
              )}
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
                <th>Tên thương hiệu</th>
                <th>Mô tả</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {brands.map((brand) => (
                <tr key={brand.id}>
                  <td>#{brand.id}</td>
                  <td><strong>{brand.name}</strong></td>
                  <td>{brand.description || "—"}</td>
                  <td>
                    <div className="table-actions">
                      <button type="button" className="btn-sm" onClick={() => handleEdit(brand)}>
                        Sửa
                      </button>
                      <button
                        type="button"
                        className="btn-sm danger"
                        onClick={() => handleDelete(brand.id)}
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
