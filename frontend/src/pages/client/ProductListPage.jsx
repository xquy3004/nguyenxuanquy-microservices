import { useEffect, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { productService } from "../../services/productService";
import { orderService } from "../../services/orderService";
import ProductCard from "../../components/ProductCard";
import Cart from "../../components/Cart";

export default function ProductListPage() {
  const [products, setProducts] = useState([]);
  const [selectedProducts, setSelectedProducts] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [searchParams, setSearchParams] = useSearchParams();
  const navigate = useNavigate();

  const keyword = (searchParams.get("q") || "").trim().toLowerCase();

  useEffect(() => {
    async function loadProducts() {
      try {
        setError("");
        const data = await productService.getAll();
        setProducts(data);
      } catch (err) {
        setError(
          err.response?.data?.message ||
            "Không thể kết nối đến Product Service (port 8081)!"
        );
      }
    }
    loadProducts();
  }, []);

  const filteredProducts = keyword
    ? products.filter((p) => (p.name || "").toLowerCase().includes(keyword))
    : products;

  function handleAddToCart(product, quantity) {
    setSelectedProducts((prev) => {
      const existing = prev.find((item) => item.id === product.id);
      if (existing) {
        return prev.map((item) =>
          item.id === product.id
            ? { ...item, quantity: Number(item.quantity) + Number(quantity) }
            : item
        );
      }
      return [...prev, { ...product, quantity: Number(quantity) }];
    });
  }

  function handleUpdateQuantity(productId, newQuantity) {
    if (newQuantity <= 0) {
      handleRemoveFromCart(productId);
      return;
    }
    setSelectedProducts((prev) =>
      prev.map((item) =>
        item.id === productId ? { ...item, quantity: Number(newQuantity) } : item
      )
    );
  }

  function handleRemoveFromCart(productId) {
    setSelectedProducts((prev) => prev.filter((item) => item.id !== productId));
  }

  async function handleCreateOrder() {
    if (selectedProducts.length === 0) {
      alert("Vui lòng chọn sản phẩm!");
      return;
    }

    const orderData = {
      items: selectedProducts.map((product) => ({
        productId: product.id,
        quantity: Number(product.quantity),
      })),
    };

    try {
      setLoading(true);
      const result = await orderService.create(orderData);
      console.log(result);
      setSelectedProducts([]);
      navigate("/order-success", { state: { order: result } });
    } catch (error) {
      alert(error.response?.data?.message || "Không thể đặt hàng!");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div>
      <div className="section-header">
        <h2>
          Danh sách sản phẩm
          {keyword && (
            <span style={{ fontSize: "15px", fontWeight: 400, marginLeft: "10px", color: "var(--text-muted)" }}>
              (Tìm kiếm: &quot;{searchParams.get("q")}&quot;)
            </span>
          )}
        </h2>
        {keyword && (
          <button
            type="button"
            className="btn-outline"
            onClick={() => setSearchParams({})}
          >
            Xóa bộ lọc
          </button>
        )}
      </div>

      {error && <div className="status-banner error">{error}</div>}

      <div className="shop-layout">
        <div className="product-grid">
          {filteredProducts.length === 0 ? (
            <div className="admin-card" style={{ gridColumn: "1 / -1" }}>
              Không tìm thấy sản phẩm phù hợp.
            </div>
          ) : (
            filteredProducts.map((product) => (
              <ProductCard
                key={product.id}
                product={product}
                onAddToCart={handleAddToCart}
              />
            ))
          )}
        </div>

        <Cart
          selectedProducts={selectedProducts}
          loading={loading}
          onUpdateQuantity={handleUpdateQuantity}
          onRemove={handleRemoveFromCart}
          onCreateOrder={handleCreateOrder}
        />
      </div>
    </div>
  );
}
