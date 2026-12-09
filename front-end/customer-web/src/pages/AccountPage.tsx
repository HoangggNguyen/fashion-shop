import { Link, useNavigate } from 'react-router-dom';
import { authStore, useAuth } from '@fashion/core';

export default function AccountPage() {
  const auth = useAuth();
  const navigate = useNavigate();
  if (!auth) return <main className="page-shell empty-cart"><p>Bạn cần đăng nhập để xem tài khoản.</p><Link className="button button-dark" to="/login">ĐĂNG NHẬP ↗</Link></main>;
  return <main className="page-shell account-page"><p className="eyebrow">TÀI KHOẢN CỦA BẠN</p><h1>Xin chào, {auth.user.fullName}.</h1><p>{auth.user.email}</p><div className="account-links"><Link to="/account/orders">Đơn hàng của tôi ↗</Link><Link to="/account/addresses">Sổ địa chỉ ↗</Link><Link to="/account/profile">Thông tin cá nhân ↗</Link></div><button className="text-link" onClick={() => { authStore.clear(); navigate('/'); }}>ĐĂNG XUẤT</button></main>;
}
