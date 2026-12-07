import { Link } from 'react-router-dom';
import { cartStore, formatVnd, useCart } from '@fashion/core';

export default function CartPage() {
  const lines = useCart();
  const subtotal = lines.reduce((sum, item) => sum + item.price * item.quantity, 0);
  return <main className="page-shell cart-shell"><div className="breadcrumb">TRANG CHỦ / TÚI CỦA BẠN</div><div className="cart-title"><div><p className="eyebrow">ÉLAN — YOUR EDIT</p><h1>Túi của bạn<span> ({lines.length})</span></h1></div><Link className="text-link" to="/products">TIẾP TỤC MUA SẮM ↗</Link></div>
    {lines.length === 0 ? <div className="empty-cart"><p>Túi đang chờ những món đồ bạn yêu thích.</p><Link className="button button-dark" to="/products">KHÁM PHÁ SẢN PHẨM ↗</Link></div> : <div className="cart-layout"><section className="cart-items">{lines.map((item) => <article className="cart-item" key={item.key}><img src={item.image} alt={item.name}/><div className="cart-item-info"><h2>{item.name}</h2><p>Olive · Size {item.size}</p><button type="button" className="remove-button" onClick={() => cartStore.remove(item.key)}>XÓA</button></div><div className="quantity-control"><button type="button" onClick={() => cartStore.setQuantity(item.key, item.quantity - 1)}>−</button><span>{item.quantity}</span><button type="button" onClick={() => cartStore.setQuantity(item.key, item.quantity + 1)}>+</button></div><strong>{formatVnd(item.price * item.quantity)}</strong></article>)}</section>
      <aside className="order-summary"><p className="eyebrow">TÓM TẮT ĐƠN HÀNG</p><div><span>Tạm tính</span><strong>{formatVnd(subtotal)}</strong></div><div><span>Phí vận chuyển</span><span>Tính tại thanh toán</span></div><hr/><div className="summary-total"><span>Tổng cộng</span><strong>{formatVnd(subtotal)}</strong></div><p className="summary-note">Thuế đã bao gồm. Phí giao hàng được tính ở bước tiếp theo.</p><Link className="button button-dark full-button" to="/checkout">TIẾN HÀNH THANH TOÁN ↗</Link></aside></div>}
  </main>;
}
