import { useState } from 'react';
import type { FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { cartStore, CheckoutFacade, CodPaymentStrategy, errorMessage, formatVnd, http, VnPayPaymentStrategy, useCart } from '@fashion/core';
import { demoProducts } from '../catalog';

const checkout = new CheckoutFacade();
const paymentStrategies = { COD: new CodPaymentStrategy(), VNPAY: new VnPayPaymentStrategy() };

export default function CheckoutPage() {
  const lines = useCart();
  const navigate = useNavigate();
  const subtotal = lines.reduce((sum, item) => sum + item.price * item.quantity, 0);
  const [paymentMethod, setPaymentMethod] = useState<'COD' | 'VNPAY'>('COD');
  const [couponCode, setCouponCode] = useState('');
  const [couponMessage, setCouponMessage] = useState('');
  const [couponValid, setCouponValid] = useState(false);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  async function submit(event: FormEvent<HTMLFormElement>): Promise<void> {
    event.preventDefault();
    if (!lines.length) return;
    const form = new FormData(event.currentTarget);
    const address = {
      receiverName: String(form.get('receiverName') ?? ''), phone: String(form.get('phone') ?? ''),
      province: String(form.get('province') ?? ''), district: String(form.get('district') ?? ''),
      ward: String(form.get('ward') ?? ''), street: String(form.get('street') ?? ''),
    };
    setBusy(true);
    setError('');
    try {
      const strategy = paymentStrategies[paymentMethod];
      const items = lines.map((item) => ({ productSlug: item.slug || demoProducts.find((product) => product.id === item.productId)?.slug || '', quantity: item.quantity }));
      if (items.some((item) => !item.productSlug)) throw new Error('Một sản phẩm trong túi không còn hợp lệ. Hãy xóa sản phẩm đó và thêm lại.');
      const result = await strategy.submit((method) => checkout.placeOrder({ paymentMethod: method, couponCode: couponCode || undefined, address, items }, crypto.randomUUID()));
      const data = result as { orderNo?: string };
      cartStore.clear();
      navigate(data.orderNo ? `/orders/${data.orderNo}/result` : '/account/orders');
    } catch (submitError) {
      setError(errorMessage(submitError));
    } finally {
      setBusy(false);
    }
  }

  async function previewCoupon(): Promise<void> {
    if (!couponCode) { setCouponMessage('Vui lòng nhập mã ưu đãi.'); setCouponValid(false); return; }
    try {
      const response = await http.post<{ data: { valid: boolean; message: string } }>('/coupons/validate', { code: couponCode, subtotal, shippingFee: 30000 });
      setCouponValid(response.data.data.valid);
      setCouponMessage(response.data.data.message);
    } catch (previewError) {
      setCouponValid(false);
      setCouponMessage(errorMessage(previewError));
    }
  }

  return <main className="page-shell checkout-shell"><div className="breadcrumb">TRANG CHỦ / TÚI / THANH TOÁN</div><p className="eyebrow">THÊM MỘT BƯỚC NỮA</p><h1 className="checkout-title">Hoàn tất đơn hàng.</h1>
    {!lines.length ? <p>Túi của bạn đang trống.</p> : <form className="checkout-layout" onSubmit={submit}><section className="checkout-form"><h2>Thông tin giao hàng</h2><div className="field-grid"><label>Người nhận<input name="receiverName" required /></label><label>Số điện thoại<input name="phone" required /></label><label>Tỉnh / Thành phố<input name="province" required /></label><label>Quận / Huyện<input name="district" required /></label><label>Phường / Xã<input name="ward" required /></label><label>Địa chỉ<input name="street" required /></label></div>
      <h2>Phương thức thanh toán</h2><div className="payment-choices"><label className={paymentMethod === 'COD' ? 'payment-choice selected' : 'payment-choice'}><input type="radio" checked={paymentMethod === 'COD'} onChange={() => setPaymentMethod('COD')} /> Thanh toán khi nhận hàng <span>COD</span></label><label className={paymentMethod === 'VNPAY' ? 'payment-choice selected' : 'payment-choice'}><input type="radio" checked={paymentMethod === 'VNPAY'} onChange={() => setPaymentMethod('VNPAY')} /> VNPay <span>Thanh toán trực tuyến</span></label></div>
      <h2>Mã ưu đãi</h2><div className="coupon-row"><input value={couponCode} onChange={(event) => { setCouponCode(event.target.value.toUpperCase()); setCouponMessage(''); }} placeholder="Nhập mã giảm giá"/><button type="button" onClick={() => void previewCoupon()}>ÁP DỤNG</button></div>{couponMessage && <p className={couponValid ? 'coupon-feedback' : 'form-error'} role="status">{couponMessage}</p>}{error && <p className="form-error" role="alert">{error}</p>}
      <button className="button button-dark full-button" disabled={busy}>{busy ? 'ĐANG TẠO ĐƠN…' : 'ĐẶT HÀNG'} <span>↗</span></button></section>
      <aside className="order-summary"><p className="eyebrow">ĐƠN HÀNG CỦA BẠN</p>{lines.map((item) => <div className="checkout-line" key={item.key}><span>{item.name} <small>× {item.quantity}</small></span><strong>{formatVnd(item.price * item.quantity)}</strong></div>)}<hr/><div><span>Tạm tính</span><strong>{formatVnd(subtotal)}</strong></div><div><span>Giao hàng</span><span>30.000₫</span></div><div className="summary-total"><span>Tổng cộng</span><strong>{formatVnd(subtotal + 30000)}</strong></div></aside></form>}
  </main>;
}
