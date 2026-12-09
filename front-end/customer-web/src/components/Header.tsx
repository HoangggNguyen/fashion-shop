import { Link, NavLink } from 'react-router-dom';
import { useAuth, useCart } from '@fashion/core';

export default function Header() {
  const cart = useCart();
  const user = useAuth();
  const count = cart.reduce((total, item) => total + item.quantity, 0);
  return <>
    <div className="announcement">MIỄN PHÍ VẬN CHUYỂN CHO ĐƠN HÀNG TỪ 1.500.000₫ <span>·</span> ĐỔI TRẢ TRONG 14 NGÀY</div>
    <header className="site-header">
      <Link className="wordmark" to="/">ÉLAN<span>®</span></Link>
      <nav className="main-nav" aria-label="Điều hướng chính">
        <NavLink to="/products?gender=WOMEN">NỮ</NavLink><NavLink to="/products?gender=MEN">NAM</NavLink>
        <NavLink to="/products?sort=newest">HÀNG MỚI</NavLink><NavLink to="/about">CÂU CHUYỆN</NavLink>
      </nav>
      <div className="header-actions"><Link to="/products" aria-label="Tìm kiếm">⌕ <span className="hide-small">Tìm kiếm</span></Link>
        <Link to={user ? '/account' : '/login'} aria-label="Tài khoản">♙</Link>
        <Link to="/cart" className="bag-link" aria-label="Giỏ hàng">TÚI <span className="bag-count">{count}</span></Link>
      </div>
    </header>
  </>;
}
