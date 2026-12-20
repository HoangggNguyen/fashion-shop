import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { apiData, authStore, errorMessage, http, useAuth } from '@fashion/core';

interface Address { id: number; receiverName: string; phone: string; province: string; district: string; ward: string; street: string; defaultAddress: boolean }
interface CustomerOrder { orderNo: string; total: number; status: string; createdAt: string }

export default function AccountPage() {
  const auth = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const queryClient = useQueryClient();
  const section = location.pathname.split('/')[2] ?? '';
  const [fullName, setFullName] = useState(auth?.user.fullName ?? '');
  const [address, setAddress] = useState({ receiverName: '', phone: '', province: '', district: '', ward: '', street: '', defaultAddress: false });
  const [message, setMessage] = useState('');
  const addresses = useQuery({ queryKey: ['account-addresses'], queryFn: () => apiData<Address[]>(http.get('/addresses')), enabled: Boolean(auth) && section === 'addresses', retry: false });
  const orders = useQuery({ queryKey: ['account-orders'], queryFn: () => apiData<{ items: CustomerOrder[] }>(http.get('/orders/my', { params: { page: 0, size: 20 } })), enabled: Boolean(auth) && section === 'orders', retry: false });
  const saveProfile = useMutation({ mutationFn: () => apiData(http.put('/users/me', { fullName })), onSuccess: () => setMessage('Đã cập nhật thông tin cá nhân.'), onError: (error) => setMessage(errorMessage(error)) });
  const addAddress = useMutation({ mutationFn: () => apiData(http.post('/addresses', address)), onSuccess: async () => { await queryClient.invalidateQueries({ queryKey: ['account-addresses'] }); setAddress({ receiverName: '', phone: '', province: '', district: '', ward: '', street: '', defaultAddress: false }); setMessage('Đã lưu địa chỉ.'); }, onError: (error) => setMessage(errorMessage(error)) });
  if (!auth) return <main className="page-shell empty-cart"><p>Bạn cần đăng nhập để xem tài khoản.</p><Link className="button button-dark" to="/login">ĐĂNG NHẬP ↗</Link></main>;

  return <main className="page-shell account-page"><p className="eyebrow">TÀI KHOẢN CỦA BẠN</p><h1>Xin chào, {auth.user.fullName}.</h1><p>{auth.user.email}</p>
    <nav className="account-links"><Link to="/account/orders">Đơn hàng của tôi ↗</Link><Link to="/account/addresses">Sổ địa chỉ ↗</Link><Link to="/account/profile">Thông tin cá nhân ↗</Link></nav>
    {section === 'orders' && <section className="account-section"><h2>Đơn hàng của tôi</h2>{orders.isLoading ? <p>Đang tải đơn hàng…</p> : orders.error ? <p className="account-error">{errorMessage(orders.error)}</p> : !orders.data?.items.length ? <p>Bạn chưa có đơn hàng nào.</p> : <div className="account-order-list">{orders.data.items.map((order) => <article key={order.orderNo}><strong>{order.orderNo}</strong><span>{new Date(order.createdAt).toLocaleDateString('vi-VN')}</span><span>{order.status}</span><b>{Number(order.total).toLocaleString('vi-VN')} ₫</b></article>)}</div>}</section>}
    {section === 'addresses' && <section className="account-section"><h2>Sổ địa chỉ</h2>{addresses.isLoading ? <p>Đang tải địa chỉ…</p> : addresses.error ? <p className="account-error">{errorMessage(addresses.error)}</p> : addresses.data?.map((item) => <article className="account-address" key={item.id}><strong>{item.receiverName} · {item.phone}</strong>{item.defaultAddress && <small>ĐỊA CHỈ MẶC ĐỊNH</small>}<p>{item.street}, {item.ward}, {item.district}, {item.province}</p></article>)}<form className="account-form" onSubmit={(event) => { event.preventDefault(); setMessage(''); addAddress.mutate(); }}><h3>Thêm địa chỉ</h3>{(['receiverName','phone','province','district','ward','street'] as const).map((key) => <label key={key}>{({receiverName:'Người nhận',phone:'Số điện thoại',province:'Tỉnh/thành',district:'Quận/huyện',ward:'Phường/xã',street:'Địa chỉ'})[key]}<input required value={address[key]} onChange={(event) => setAddress({ ...address, [key]: event.target.value })}/></label>)}<button className="button button-dark" disabled={addAddress.isPending}>LƯU ĐỊA CHỈ ↗</button></form></section>}
    {section === 'profile' && <section className="account-section"><h2>Thông tin cá nhân</h2><form className="account-form" onSubmit={(event) => { event.preventDefault(); setMessage(''); saveProfile.mutate(); }}><label>Họ và tên<input required value={fullName} onChange={(event) => setFullName(event.target.value)}/></label><label>Email<input value={auth.user.email} disabled/></label><button className="button button-dark" disabled={saveProfile.isPending}>LƯU THAY ĐỔI ↗</button></form></section>}
    {message && <p className="account-feedback" role="status">{message}</p>}<button className="text-link" onClick={() => { authStore.clear(); navigate('/'); }}>ĐĂNG XUẤT</button>
  </main>;
}
