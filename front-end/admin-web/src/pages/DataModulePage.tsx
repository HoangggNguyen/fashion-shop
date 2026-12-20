import { useMemo, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { apiData, errorMessage, http } from '@fashion/core';

type ModuleName = 'products' | 'categories' | 'inventory' | 'orders' | 'customers' | 'coupons' | 'reviews';
interface TableRow { id?: number; variantId?: number; name?: string; orderNo?: string; email?: string; sku?: string; status?: string; quantity?: number; reserved?: number; available?: number; price?: number; total?: number; code?: string; rating?: number }
const nextOrderStatuses: Record<string, string[]> = { PENDING: ['CONFIRMED', 'CANCELLED'], PENDING_PAYMENT: ['CONFIRMED', 'CANCELLED'], CONFIRMED: ['PROCESSING', 'CANCELLED'], PROCESSING: ['SHIPPING'], SHIPPING: ['DELIVERED'], DELIVERED: ['COMPLETED', 'RETURN_REQUESTED'], RETURN_REQUESTED: ['RETURNED', 'DELIVERED'] };
const configs: Record<ModuleName, { title: string; subtitle: string; endpoint: string; columns: Array<{ label: string; key: keyof TableRow }> }> = {
  products: { title: 'Sản phẩm', subtitle: 'Quản lý bộ sưu tập và thông tin sản phẩm.', endpoint: '/products', columns: [{ label: 'TÊN SẢN PHẨM', key: 'name' }, { label: 'SKU', key: 'sku' }, { label: 'GIÁ', key: 'price' }, { label: 'TRẠNG THÁI', key: 'status' }] },
  categories: { title: 'Danh mục', subtitle: 'Sắp xếp danh mục sản phẩm trong cửa hàng.', endpoint: '/categories', columns: [{ label: 'TÊN DANH MỤC', key: 'name' }, { label: 'TRẠNG THÁI', key: 'status' }] },
  inventory: { title: 'Tồn kho', subtitle: 'Theo dõi số lượng có thể bán và cần nhập thêm.', endpoint: '/inventory', columns: [{ label: 'MÃ SKU', key: 'sku' }, { label: 'SẢN PHẨM', key: 'name' }, { label: 'SỐ LƯỢNG', key: 'quantity' }, { label: 'TRẠNG THÁI', key: 'status' }] },
  orders: { title: 'Đơn hàng', subtitle: 'Theo dõi và xử lý đơn hàng của khách.', endpoint: '/admin/orders', columns: [{ label: 'MÃ ĐƠN', key: 'orderNo' }, { label: 'KHÁCH HÀNG', key: 'name' }, { label: 'TỔNG TIỀN', key: 'total' }, { label: 'TRẠNG THÁI', key: 'status' }] },
  customers: { title: 'Khách hàng', subtitle: 'Thông tin và trạng thái tài khoản khách hàng.', endpoint: '/users', columns: [{ label: 'KHÁCH HÀNG', key: 'name' }, { label: 'EMAIL', key: 'email' }, { label: 'TRẠNG THÁI', key: 'status' }] },
  coupons: { title: 'Khuyến mãi', subtitle: 'Mã ưu đãi và chương trình dành cho khách hàng.', endpoint: '/coupons', columns: [{ label: 'MÃ ƯU ĐÃI', key: 'code' }, { label: 'TRẠNG THÁI', key: 'status' }] },
  reviews: { title: 'Đánh giá', subtitle: 'Phản hồi của khách hàng về sản phẩm.', endpoint: '/reviews', columns: [{ label: 'SẢN PHẨM', key: 'name' }, { label: 'ĐÁNH GIÁ', key: 'rating' }, { label: 'TRẠNG THÁI', key: 'status' }] },
};

function rowsFrom(payload: unknown): TableRow[] {
  if (Array.isArray(payload)) return payload as TableRow[];
  if (payload && typeof payload === 'object' && 'items' in payload && Array.isArray(payload.items)) return payload.items as TableRow[];
  return [];
}

export default function DataModulePage({ module }: { module: ModuleName }) {
  const config = configs[module];
  const [search, setSearch] = useState('');
  const [lowStock, setLowStock] = useState(false);
  const [editingStock, setEditingStock] = useState<TableRow | null>(null);
  const [showCreateStock, setShowCreateStock] = useState(false);
  const [showCouponForm, setShowCouponForm] = useState(false);
  const [stockQuantity, setStockQuantity] = useState('');
  const [stockNote, setStockNote] = useState('');
  const [newVariantId, setNewVariantId] = useState('');
  const [newSku, setNewSku] = useState('');
  const [newStockName, setNewStockName] = useState('');
  const [coupon, setCoupon] = useState({ code: '', description: '', discountType: 'PERCENT', discountValue: '', minOrderValue: '0', endsAt: '' });
  const [saveError, setSaveError] = useState('');
  const queryClient = useQueryClient();
  const { data, isLoading, error } = useQuery({
    queryKey: ['admin-module', module, module === 'inventory' ? search : '', lowStock],
    queryFn: () => apiData<unknown>(http.get(config.endpoint, { params: {
      page: 0, size: 50,
      ...(module === 'inventory' ? { sku: search || undefined, lowStock } : {}),
    } })),
    retry: false,
  });
  const adjustStock = useMutation({
    mutationFn: () => http.put(`/inventory/${editingStock?.variantId}`, { quantity: Number(stockQuantity), note: stockNote }),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ['admin-module', 'inventory'] });
      setEditingStock(null);
      setSaveError('');
    },
    onError: (error) => setSaveError(errorMessage(error)),
  });
  const createStock = useMutation({
    mutationFn: () => http.post('/inventory', { variantId: Number(newVariantId), sku: newSku, name: newStockName, quantity: Number(stockQuantity) }),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ['admin-module', 'inventory'] });
      setShowCreateStock(false);
      setStockQuantity(''); setNewVariantId(''); setNewSku(''); setNewStockName(''); setSaveError('');
    },
    onError: (error) => setSaveError(errorMessage(error)),
  });
  const reviewStatus = useMutation({
    mutationFn: ({ id, status }: { id: number; status: string }) => http.put(`/reviews/${id}/status`, { status }),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['admin-module', 'reviews'] }),
    onError: (error) => setSaveError(errorMessage(error)),
  });
  const orderStatus = useMutation({
    mutationFn: ({ orderNo, status }: { orderNo: string; status: string }) => http.put(`/admin/orders/${encodeURIComponent(orderNo)}/status`, { status, note: 'Cập nhật từ trang quản trị' }),
    onSuccess: async () => { await queryClient.invalidateQueries({ queryKey: ['admin-module', 'orders'] }); await queryClient.invalidateQueries({ queryKey: ['admin-order-badge'] }); await queryClient.invalidateQueries({ queryKey: ['admin-stats'] }); },
    onError: (error) => setSaveError(errorMessage(error)),
  });
  const createCoupon = useMutation({
    mutationFn: () => http.post('/coupons', { ...coupon, discountValue: Number(coupon.discountValue), minOrderValue: Number(coupon.minOrderValue), endsAt: coupon.endsAt ? new Date(coupon.endsAt).toISOString() : null, startsAt: null, usageLimit: null, active: true }),
    onSuccess: async () => { await queryClient.invalidateQueries({ queryKey: ['admin-module', 'coupons'] }); setShowCouponForm(false); setCoupon({ code: '', description: '', discountType: 'PERCENT', discountValue: '', minOrderValue: '0', endsAt: '' }); },
    onError: (error) => setSaveError(errorMessage(error)),
  });
  const rows = useMemo(() => rowsFrom(data).filter((row) => JSON.stringify(row).toLowerCase().includes(search.toLowerCase())), [data, search]);
  return <main className="admin-content"><div className="page-title-row"><div><p className="admin-eyebrow">QUẢN LÝ CỬA HÀNG</p><h1>{config.title}</h1><p>{config.subtitle}</p></div>{module === 'inventory' && <div className="inventory-page-actions"><button className="outline-action" onClick={() => setLowStock((value) => !value)}>{lowStock ? 'TẤT CẢ TỒN KHO' : 'CHỈ HÀNG SẮP HẾT'}</button><button className="admin-primary compact" onClick={() => { setStockQuantity(''); setSaveError(''); setShowCreateStock(true); }}>＋ THÊM TỒN KHO</button></div>}{module === 'coupons' && <button className="admin-primary compact" onClick={() => { setSaveError(''); setShowCouponForm(true); }}>＋ TẠO KHUYẾN MÃI</button>}</div>
    <section className={`panel module-panel ${module}-module`}><div className="module-toolbar"><div className="admin-search"><span>⌕</span><input value={search} onChange={(event) => setSearch(event.target.value)} placeholder={`Tìm ${config.title.toLowerCase()}…`}/></div><span className="module-result-count">{rows.length} kết quả</span></div>
      {isLoading ? <p className="module-message">Đang tải dữ liệu…</p> : error ? <p className="module-message warn">{errorMessage(error)} <small>Không thể tải dữ liệu từ API.</small></p> : rows.length === 0 ? <p className="module-message">Chưa có dữ liệu để hiển thị.</p> : <div className="admin-table"><div className="table-head">{config.columns.map((column) => <span key={column.key}>{column.label}</span>)}{(module === 'inventory' || module === 'reviews' || module === 'orders') && <span>THAO TÁC</span>}</div>{rows.map((row, index) => <div className="table-row" key={row.id ?? index}>{config.columns.map((column) => <span key={column.key}>{column.key === 'status' ? <b className={`status-pill ${row.status === 'LOW_STOCK' ? 'low-stock' : 'in-stock'}`}>{row[column.key] ?? 'ACTIVE'}</b> : String(row[column.key] ?? '—')}</span>)}{module === 'inventory' && <span><button className="table-action" onClick={() => { setEditingStock(row); setStockQuantity(String(row.quantity ?? 0)); setStockNote(''); setSaveError(''); }}>Điều chỉnh</button></span>}{module === 'reviews' && <span><select aria-label={`Trạng thái đánh giá ${row.id}`} value={row.status ?? 'PENDING'} disabled={reviewStatus.isPending} onChange={(event) => row.id && reviewStatus.mutate({ id: row.id, status: event.target.value })}><option value="PENDING">Chờ duyệt</option><option value="PUBLISHED">Hiển thị</option><option value="HIDDEN">Ẩn</option></select></span>}{module === 'orders' && <span><select aria-label={`Cập nhật trạng thái đơn ${row.orderNo}`} value="" disabled={orderStatus.isPending || !(nextOrderStatuses[row.status ?? '']?.length)} onChange={(event) => row.orderNo && event.target.value && orderStatus.mutate({ orderNo: row.orderNo, status: event.target.value })}><option value="">{nextOrderStatuses[row.status ?? '']?.length ? 'Chuyển trạng thái…' : 'Hoàn tất'}</option>{(nextOrderStatuses[row.status ?? ''] ?? []).map((status) => <option value={status} key={status}>{status}</option>)}</select></span>}</div>)}</div>}
      {module === 'reviews' && saveError && <p className="module-message warn" role="alert">{saveError}</p>}
      {module === 'orders' && saveError && <p className="module-message warn" role="alert">{saveError}</p>}
    </section>
    {editingStock && <div className="stock-modal-backdrop" role="presentation" onClick={(event) => { if (event.target === event.currentTarget) setEditingStock(null); }}><section className="stock-modal" role="dialog" aria-modal="true" aria-labelledby="stock-modal-title"><button type="button" className="stock-modal-close" onClick={() => setEditingStock(null)} aria-label="Đóng">×</button><p className="admin-eyebrow">QUẢN LÝ KHO</p><h2 id="stock-modal-title">Điều chỉnh tồn kho</h2><p className="stock-modal-product">{editingStock.name} · {editingStock.sku}</p><form onSubmit={(event) => { event.preventDefault(); adjustStock.mutate(); }}><label>Số lượng thực tế<input type="number" min={editingStock.reserved ?? 0} required value={stockQuantity} onChange={(event) => setStockQuantity(event.target.value)} /></label><label>Ghi chú<input required maxLength={500} value={stockNote} onChange={(event) => setStockNote(event.target.value)} placeholder="Ví dụ: nhập thêm hàng" /></label>{saveError && <p className="admin-error" role="alert">{saveError}</p>}<button className="admin-primary" disabled={adjustStock.isPending}>{adjustStock.isPending ? 'ĐANG LƯU…' : 'LƯU ĐIỀU CHỈNH'} <span>↗</span></button></form></section></div>}
    {showCreateStock && <div className="stock-modal-backdrop" role="presentation" onClick={(event) => { if (event.target === event.currentTarget) setShowCreateStock(false); }}><section className="stock-modal" role="dialog" aria-modal="true" aria-labelledby="create-stock-title"><button type="button" className="stock-modal-close" onClick={() => setShowCreateStock(false)} aria-label="Đóng">×</button><p className="admin-eyebrow">QUẢN LÝ KHO</p><h2 id="create-stock-title">Thêm mặt hàng vào kho</h2><form onSubmit={(event) => { event.preventDefault(); createStock.mutate(); }}><label>Mã biến thể<input type="number" min="1" required value={newVariantId} onChange={(event) => setNewVariantId(event.target.value)} /></label><label>SKU<input required maxLength={100} value={newSku} onChange={(event) => setNewSku(event.target.value)} /></label><label>Tên sản phẩm<input required maxLength={255} value={newStockName} onChange={(event) => setNewStockName(event.target.value)} /></label><label>Số lượng ban đầu<input type="number" min="0" required value={stockQuantity} onChange={(event) => setStockQuantity(event.target.value)} /></label>{saveError && <p className="admin-error" role="alert">{saveError}</p>}<button className="admin-primary" disabled={createStock.isPending}>{createStock.isPending ? 'ĐANG LƯU…' : 'THÊM VÀO KHO'} <span>↗</span></button></form></section></div>}
    {showCouponForm && <div className="stock-modal-backdrop" role="presentation" onClick={(event) => { if (event.target === event.currentTarget) setShowCouponForm(false); }}><section className="stock-modal" role="dialog" aria-modal="true" aria-labelledby="coupon-modal-title"><button type="button" className="stock-modal-close" onClick={() => setShowCouponForm(false)} aria-label="Đóng">×</button><p className="admin-eyebrow">CHƯƠNG TRÌNH ƯU ĐÃI</p><h2 id="coupon-modal-title">Tạo mã khuyến mãi</h2><form onSubmit={(event) => { event.preventDefault(); createCoupon.mutate(); }}><label>Mã ưu đãi<input required maxLength={60} value={coupon.code} onChange={(event) => setCoupon({ ...coupon, code: event.target.value.toUpperCase() })}/></label><label>Mô tả<input maxLength={500} value={coupon.description} onChange={(event) => setCoupon({ ...coupon, description: event.target.value })}/></label><label>Loại giảm giá<select value={coupon.discountType} onChange={(event) => setCoupon({ ...coupon, discountType: event.target.value })}><option value="PERCENT">Phần trăm</option><option value="FIXED">Số tiền cố định</option></select></label><label>Giá trị giảm<input type="number" min="1" required value={coupon.discountValue} onChange={(event) => setCoupon({ ...coupon, discountValue: event.target.value })}/></label><label>Đơn tối thiểu<input type="number" min="0" value={coupon.minOrderValue} onChange={(event) => setCoupon({ ...coupon, minOrderValue: event.target.value })}/></label><label>Hạn sử dụng<input type="datetime-local" value={coupon.endsAt} onChange={(event) => setCoupon({ ...coupon, endsAt: event.target.value })}/></label>{saveError && <p className="admin-error" role="alert">{saveError}</p>}<button className="admin-primary" disabled={createCoupon.isPending}>{createCoupon.isPending ? 'ĐANG LƯU…' : 'TẠO MÃ ƯU ĐÃI'} <span>↗</span></button></form></section></div>}
  </main>;
}
