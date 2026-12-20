import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import type { FormEvent } from 'react';
import { Link, Navigate, NavLink, Route, Routes, useNavigate } from 'react-router-dom';
import { authStore, errorMessage, http, type AuthSession, useAuth } from '@fashion/core';
import DashboardPage from './pages/DashboardPage';
import DataModulePage from './pages/DataModulePage';
import './styles.css';

interface Envelope<T> { data: T; success: boolean; error: { message: string } | null }
interface AdminStats { pendingOrders: number }

function AdminLogin() {
  const navigate = useNavigate();
  const [email, setEmail] = useState('admin@fashionshop.vn');
  const [password, setPassword] = useState('');
  const [message, setMessage] = useState('');
  const [busy, setBusy] = useState(false);
  async function submit(event: FormEvent<HTMLFormElement>): Promise<void> {
    event.preventDefault(); setBusy(true); setMessage('');
    try {
      const response = await http.post<Envelope<AuthSession>>('/auth/login', { email, password });
      if (response.data.data.user.role !== 'ADMIN') { setMessage('Tài khoản này không có quyền quản trị.'); return; }
      authStore.set(response.data.data); navigate('/');
    } catch (error) { setMessage(errorMessage(error)); }
    finally { setBusy(false); }
  }
  return <main className="login-screen"><div className="login-brand"><div className="brand-mark">É</div><p>ÉLAN <span>STUDIO</span></p><small>STORE MANAGEMENT</small></div><section className="login-card"><p className="admin-eyebrow">KHU VỰC QUẢN TRỊ</p><h1>Chào mừng trở lại.</h1><p className="login-sub">Đăng nhập để quản lý cửa hàng Élan.</p>
    <form onSubmit={submit}><label>Email quản trị<input type="email" required value={email} onChange={(event) => setEmail(event.target.value)} autoComplete="username" /></label><label>Mật khẩu<input type="password" required value={password} onChange={(event) => setPassword(event.target.value)} autoComplete="current-password" /></label>{message && <p className="admin-error" role="alert">{message}</p>}<button className="admin-primary" disabled={busy}>{busy ? 'ĐANG ĐĂNG NHẬP…' : 'ĐĂNG NHẬP'} <span>↗</span></button></form>
    <small className="login-hint">Tài khoản khởi tạo theo ADMIN_EMAIL và ADMIN_PASSWORD trong .env</small></section></main>;
}

function AdminLayout() {
  const auth = useAuth();
  const navigate = useNavigate();
  const { data: orderStats } = useQuery({ queryKey: ['admin-order-badge'], queryFn: async () => (await http.get<Envelope<AdminStats>>('/admin/stats/summary')).data.data, retry: false, refetchInterval: 30_000, enabled: auth?.user.role === 'ADMIN' });
  if (!auth) return <Navigate to="/login" replace />;
  if (auth.user.role !== 'ADMIN') return <Navigate to="/login" replace />;
  const links = [
    { label: 'Tổng quan', path: '/', icon: '⌂' }, { label: 'Sản phẩm', path: '/products', icon: '◈' },
    { label: 'Danh mục', path: '/categories', icon: '▤' }, { label: 'Tồn kho', path: '/inventory', icon: '▦' },
    { label: 'Đơn hàng', path: '/orders', icon: '▧' }, { label: 'Khách hàng', path: '/customers', icon: '♙' },
    { label: 'Khuyến mãi', path: '/coupons', icon: '％' }, { label: 'Đánh giá', path: '/reviews', icon: '☆' },
  ];
  return <div className="admin-shell"><aside className="sidebar"><Link to="/" className="admin-logo"><span>É</span><div>ÉLAN<small>STORE STUDIO</small></div></Link><div className="side-label">MENU CHÍNH</div><nav>{links.map((link) => <NavLink end={link.path === '/'} to={link.path} key={link.path} className={({ isActive }) => isActive ? 'side-link active' : 'side-link'}><span className="side-icon">{link.icon}</span>{link.label}{link.path === '/orders' && (orderStats?.pendingOrders ?? 0) > 0 && <i>{orderStats!.pendingOrders}</i>}</NavLink>)}</nav><div className="sidebar-bottom"><div className="admin-user"><div className="avatar">{auth.user.fullName.slice(0, 1).toUpperCase()}</div><div><strong>{auth.user.fullName}</strong><small>Quản trị viên</small></div><button aria-label="Đăng xuất" onClick={() => { authStore.clear(); navigate('/login'); }}>↗</button></div><a className="view-store" href="http://localhost:5173" target="_blank" rel="noreferrer">XEM CỬA HÀNG ↗</a></div></aside>
    <div className="admin-main"><header className="admin-topbar"><div><span className="topbar-dot"/> Hệ thống đang hoạt động</div><div><button aria-label="Thông báo">♧<i>2</i></button><span className="topbar-date">THỨ HAI · 30 THÁNG 11, 2026</span></div></header><Routes><Route path="/" element={<DashboardPage/>}/><Route path="/products" element={<DataModulePage module="products"/>}/><Route path="/categories" element={<DataModulePage module="categories"/>}/><Route path="/inventory" element={<DataModulePage module="inventory"/>}/><Route path="/orders" element={<DataModulePage module="orders"/>}/><Route path="/customers" element={<DataModulePage module="customers"/>}/><Route path="/coupons" element={<DataModulePage module="coupons"/>}/><Route path="/reviews" element={<DataModulePage module="reviews"/>}/><Route path="*" element={<Navigate to="/" replace/>}/></Routes></div></div>;
}

export default function App() {
  return <Routes><Route path="/login" element={<AdminLogin/>}/><Route path="/*" element={<AdminLayout/>}/></Routes>;
}
