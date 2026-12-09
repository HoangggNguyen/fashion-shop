import { useMemo, useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { apiData, errorMessage, http } from '@fashion/core';

type ModuleName = 'products' | 'categories' | 'inventory' | 'orders' | 'customers' | 'coupons' | 'reviews';
interface TableRow { id?: number; name?: string; orderNo?: string; email?: string; sku?: string; status?: string; quantity?: number; price?: number; total?: number; code?: string; rating?: number }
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
  const { data, isLoading, error } = useQuery({ queryKey: ['admin-module', module], queryFn: () => apiData<unknown>(http.get(config.endpoint, { params: { page: 0, size: 50 } })), retry: false });
  const rows = useMemo(() => rowsFrom(data).filter((row) => JSON.stringify(row).toLowerCase().includes(search.toLowerCase())), [data, search]);
  return <main className="admin-content"><div className="page-title-row"><div><p className="admin-eyebrow">QUẢN LÝ CỬA HÀNG</p><h1>{config.title}</h1><p>{config.subtitle}</p></div><button className="admin-primary compact" onClick={() => window.alert(`Biểu mẫu ${config.title.toLowerCase()} sẽ được mở khi API nghiệp vụ được kết nối.`)}>＋ THÊM MỚI</button></div>
    <section className="panel module-panel"><div className="module-toolbar"><div className="admin-search"><span>⌕</span><input value={search} onChange={(event) => setSearch(event.target.value)} placeholder={`Tìm ${config.title.toLowerCase()}…`}/></div><button className="outline-action">BỘ LỌC ⌄</button></div>
      {isLoading ? <p className="module-message">Đang tải dữ liệu…</p> : error ? <p className="module-message warn">{errorMessage(error)} <small>Kết nối API đang được hoàn thiện.</small></p> : rows.length === 0 ? <p className="module-message">Chưa có dữ liệu để hiển thị.</p> : <div className="admin-table"><div className="table-head">{config.columns.map((column) => <span key={column.key}>{column.label}</span>)}</div>{rows.map((row, index) => <div className="table-row" key={row.id ?? index}>{config.columns.map((column) => <span key={column.key}>{column.key === 'status' ? <b className="status-pill in-stock">{row[column.key] ?? 'ACTIVE'}</b> : String(row[column.key] ?? '—')}</span>)}</div>)}</div>}
    </section></main>;
}
