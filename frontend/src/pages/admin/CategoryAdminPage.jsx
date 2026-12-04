import { useEffect, useState } from "react";
import { categoryService } from "../../services/categoryService";

export default function CategoryAdminPage() {
  const [categories, setCategories] = useState([]);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState({ name: "", description: "" });
  const [fieldErrors, setFieldErrors] = useState({});
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  async function loadCategories() {
    try {
      const data = await categoryService.getAll();
      setCategories(data);
    } catch (err) {
      setError("Không thể tải danh sách loại sản phẩm.");
    }
  }

  useEffect(() => {
    loadCategories();
  }, []);

  function resetForm() {
    setEditingId(null);
    setForm({ name: "", description: "" });
    setFieldErrors({});
  }

  function handleEdit(category) {
    setEditingId(category.id);
    setForm({
      name: category.name || "",
      description: category.description || "",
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
        await categoryService.update(editingId, form);
        setMessage("Cập nhật loại sản phẩm thành công!");
      } else {
        await categoryService.create(form);
        setMessage("Thêm loại sản phẩm thành công!");
      }
      resetForm();
      await loadCategories();
    } catch (err) {
      const data = err.response?.data;
      if (data?.errors) {
        setFieldErrors(data.errors);
      }
      setError(data?.message || "Không thể lưu loại sản phẩm!");
    }
  }

  async function handleDelete(id) {
    if (!window.confirm("Bạn có chắc muốn xóa loại sản phẩm này?")) return;
    setMessage("");
    setError("");
    try {
      await categoryService.delete(id);
      setMessage("Xóa loại sản phẩm thành công!");
      await loadCategories();
    } catch (err) {
      setError(err.response?.data?.message || "Không thể xóa loại sản phẩm!");
    }
  }

  return (
    <div>
      <div className="admin-header">
        <h1>Quản lý loại sản phẩm</h1>
      </div>

      {message && <div className="status-banner success">{message}</div>}
      {error && <div className="status-banner error">{error}</div>}

      <div className="admin-card" style={{ marginBottom: "20px" }}>
        <h3 style={{ marginBottom: "14px", color: "var(--primary-dark)" }}>
          {editingId ? `Chỉnh sửa loại sản phẩm #${editingId}` : "Thêm loại sản phẩm mới"}
        </h3>

        <form onSubmit={handleSubmit}>
          <div className="admin-form">
            <div className="form-group">
              <label>Tên loại sản phẩm</label>
              <input
                type="text"
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                placeholder="Nhập tên loại sản phẩm..."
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
                <th>Tên loại sản phẩm</th>
                <th>Mô tả</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {categories.map((cat) => (
                <tr key={cat.id}>
                  <td>#{cat.id}</td>
                  <td><strong>{cat.name}</strong></td>
                  <td>{cat.description || "—"}</td>
                  <td>
                    <div className="table-actions">
                      <button type="button" className="btn-sm" onClick={() => handleEdit(cat)}>
                        Sửa
                      </button>
                      <button
                        type="button"
                        className="btn-sm danger"
                        onClick={() => handleDelete(cat.id)}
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
