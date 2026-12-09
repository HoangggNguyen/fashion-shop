import { Link, Route, Routes } from 'react-router-dom';
import Header from './components/Header';
import HomePage from './pages/HomePage';
import ProductsPage from './pages/ProductsPage';
import ProductPage from './pages/ProductPage';
import AuthPage from './pages/AuthPage';
import CartPage from './pages/CartPage';
import CheckoutPage from './pages/CheckoutPage';
import AccountPage from './pages/AccountPage';

function Footer() {
  return <footer className="site-footer"><div><Link className="wordmark" to="/">ÉLAN<span>®</span></Link><p>Phong cách có chủ đích.<br/>Thiết kế tại Sài Gòn.</p></div><div><span>KHÁM PHÁ</span><Link to="/products">Cửa hàng</Link><Link to="/about">Câu chuyện Élan</Link><Link to="/coupons">Ưu đãi</Link></div><div><span>HỖ TRỢ</span><Link to="/contact">Liên hệ</Link><Link to="/policy">Giao hàng & đổi trả</Link><Link to="/faq">Câu hỏi thường gặp</Link></div><small>© 2026 ÉLAN STUDIO. MADE TO LAST.</small></footer>;
}

function StaticPage({ title }: { title: string }) {
  return <main className="page-shell static-page"><p className="eyebrow">ÉLAN — SÀI GÒN</p><h1>{title}</h1><p>Những thiết kế được chọn lọc để đồng hành cùng bạn qua nhiều mùa.</p><Link to="/products" className="text-link">KHÁM PHÁ CỬA HÀNG ↗</Link></main>;
}

export default function App() {
  return <><Header/><Routes>
    <Route path="/" element={<HomePage/>}/><Route path="/products" element={<ProductsPage/>}/><Route path="/products/:slug" element={<ProductPage/>}/>
    <Route path="/cart" element={<CartPage/>}/><Route path="/checkout" element={<CheckoutPage/>}/><Route path="/login" element={<AuthPage/>}/><Route path="/register" element={<AuthPage register/>}/><Route path="/account/*" element={<AccountPage/>}/>
    <Route path="/orders/:orderNo/result" element={<StaticPage title="Đơn hàng đã được ghi nhận."/>}/><Route path="/about" element={<StaticPage title="Mặc ít hơn. Sống nhiều hơn."/>}/><Route path="/contact" element={<StaticPage title="Chúng tôi luôn sẵn lòng lắng nghe."/>}/><Route path="*" element={<StaticPage title="Trang bạn tìm không tồn tại."/>}/>
  </Routes><Footer/></>;
}
