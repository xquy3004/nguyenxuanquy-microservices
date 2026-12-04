import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { productService } from "../../services/productService";
import { orderService } from "../../services/orderService";
import ProductCard from "../../components/ProductCard";
import Cart from "../../components/Cart";

export default function ProductListPage() {
  const [products, setProducts] = useState([]);
  const [selectedProducts, setSelectedProducts] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const navigate = useNavigate();

  // Lấy danh sách sản phẩm từ API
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

  // Xử lý lựa chọn sản phẩm (thêm vào giỏ)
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

  // Xử lý thay đổi số lượng trong giỏ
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

  // Xóa sản phẩm khỏi giỏ
  function handleRemoveFromCart(productId) {
    setSelectedProducts((prev) => prev.filter((item) => item.id !== productId));
  }

  // Xử lý sự kiện đặt hàng (handleCreateOrder)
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
        <h2>Danh sách sản phẩm</h2>
      </div>

      {error && <div className="status-banner error">{error}</div>}

      <div className="shop-layout">
        <div className="product-grid">
          {products.map((product) => (
            <ProductCard
              key={product.id}
              product={product}
              onAddToCart={handleAddToCart}
            />
          ))}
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
