import { useEffect, useState } from "react";
import { productService } from "../../services/productService";
import { categoryService } from "../../services/categoryService";
import { brandService } from "../../services/brandService";

const initialForm = {
  name: "",
  price: "",
  quantity: "",
  categoryId: "",
  brandId: "",
};

export default function ProductAdminPage() {
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [brands, setBrands] = useState([]);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(initialForm);
  const [fieldErrors, setFieldErrors] = useState({});
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  async function loadAll() {
    try {
      const [prods, cats, brs] = await Promise.all([
        productService.getAll(),
        categoryService.getAll(),
        brandService.getAll(),
      ]);
      setProducts(prods);
      setCategories(cats);
      setBrands(brs);
    } catch (err) {
      setError("Không thể tải dữ liệu sản phẩm.");
    }
  }

  useEffect(() => {
    loadAll();
  }, []);

  function resetForm() {
    setEditingId(null);
    setForm(initialForm);
    setFieldErrors({});
  }

  function handleEdit(product) {
    setEditingId(product.id);
    setForm({
      name: product.name || "",
      price: product.price ?? "",
      quantity: product.quantity ?? "",
      categoryId: product.categoryId ?? "",
      brandId: product.brandId ?? "",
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
      name: form.name,
      price: form.price === "" ? null : Number(form.price),
      quantity: form.quantity === "" ? null : Number(form.quantity),
      categoryId: form.categoryId === "" ? null : Number(form.categoryId),
      brandId: form.brandId === "" ? null : Number(form.brandId),
    };

    try {
      if (editingId) {
        await productService.update(editingId, payload);
        setMessage("Cập nhật sản phẩm thành công!");
      } else {
        await productService.create(payload);
        setMessage("Thêm sản phẩm thành công!");
      }
      resetForm();
      await loadAll();
    } catch (err) {
      const data = err.response?.data;
      if (data?.errors) {
        setFieldErrors(data.errors);
      }
      setError(data?.message || "Không thể lưu sản phẩm!");
    }
  }

  async function handleDelete(id) {
    if (!window.confirm("Bạn có chắc muốn xóa sản phẩm này?")) return;
    setMessage("");
    setError("");
    try {
      await productService.delete(id);
      setMessage("Xóa sản phẩm thành công!");
      await loadAll();
    } catch (err) {
      setError(err.response?.data?.message || "Không thể xóa sản phẩm!");
    }
  }

  return (
    <div>
      <div className="admin-header">
        <h1>Quản lý sản phẩm</h1>
      </div>

      {message && <div className="status-banner success">{message}</div>}
      {error && <div className="status-banner error">{error}</div>}

      <div className="admin-card" style={{ marginBottom: "20px" }}>
        <h3 style={{ marginBottom: "14px", color: "var(--primary-dark)" }}>
          {editingId ? `Chỉnh sửa sản phẩm #${editingId}` : "Thêm sản phẩm mới"}
        </h3>

        <form onSubmit={handleSubmit}>
          <div className="admin-form">
            <div className="form-group">
              <label>Tên sản phẩm</label>
              <input
                type="text"
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                placeholder="Nhập tên sản phẩm..."
              />
              {fieldErrors.name && <span className="field-error">{fieldErrors.name}</span>}
            </div>

            <div className="form-group">
              <label>Giá (VNĐ)</label>
              <input
                type="number"
                step="any"
                value={form.price}
                onChange={(e) => setForm({ ...form, price: e.target.value })}
                placeholder="Ví dụ: 150000"
              />
              {fieldErrors.price && <span className="field-error">{fieldErrors.price}</span>}
            </div>

            <div className="form-group">
              <label>Số lượng tồn kho</label>
              <input
                type="number"
                value={form.quantity}
                onChange={(e) => setForm({ ...form, quantity: e.target.value })}
                placeholder="Ví dụ: 20"
              />
              {fieldErrors.quantity && (
                <span className="field-error">{fieldErrors.quantity}</span>
              )}
            </div>

            <div className="form-group">
              <label>Loại sản phẩm</label>
              <select
                value={form.categoryId}
                onChange={(e) => setForm({ ...form, categoryId: e.target.value })}
              >
                <option value="">-- Chọn loại sản phẩm --</option>
                {categories.map((cat) => (
                  <option key={cat.id} value={cat.id}>
                    {cat.name}
                  </option>
                ))}
              </select>
              {fieldErrors.categoryId && (
                <span className="field-error">{fieldErrors.categoryId}</span>
              )}
            </div>

            <div className="form-group">
              <label>Thương hiệu</label>
              <select
                value={form.brandId}
                onChange={(e) => setForm({ ...form, brandId: e.target.value })}
              >
                <option value="">-- Chọn thương hiệu --</option>
                {brands.map((brand) => (
                  <option key={brand.id} value={brand.id}>
                    {brand.name}
                  </option>
                ))}
              </select>
              {fieldErrors.brandId && (
                <span className="field-error">{fieldErrors.brandId}</span>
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
                <th>Tên sản phẩm</th>
                <th>Giá</th>
                <th>Tồn kho</th>
                <th>Loại</th>
                <th>Thương hiệu</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {products.map((product) => (
                <tr key={product.id}>
                  <td>#{product.id}</td>
                  <td><strong>{product.name}</strong></td>
                  <td style={{ color: "var(--danger)", fontWeight: 600 }}>
                    {Number(product.price).toLocaleString("vi-VN")} đ
                  </td>
                  <td>{product.quantity}</td>
                  <td>{product.categoryName || "—"}</td>
                  <td>{product.brandName || "—"}</td>
                  <td>
                    <div className="table-actions">
                      <button
                        type="button"
                        className="btn-sm"
                        onClick={() => handleEdit(product)}
                      >
                        Sửa
                      </button>
                      <button
                        type="button"
                        className="btn-sm danger"
                        onClick={() => handleDelete(product.id)}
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
