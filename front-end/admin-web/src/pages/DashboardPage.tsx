import { useQuery } from '@tanstack/react-query';
import { apiData, formatVnd, http } from '@fashion/core';

interface Stats { revenue: number; orderCount: number; pendingOrders: number; customerCount: number; topProducts?: Array<{ name: string; sku?: string; quantity: number; revenue?: number }> }

const demoStats: Omit<Stats, 'revenue'> = { orderCount: 186, pendingOrders: 12, customerCount: 842, topProducts: [
  { name: 'Áo khoác linen dáng rộng', quantity: 82 }, { name: 'Sơ mi cotton cổ mở', quantity: 64 }, { name: 'Quần suông tailored', quantity: 58 },
] };

function MetricCard({ label, value, change, icon, tone }: { label: string; value: string; change: string; icon: string; tone: string }) {
  return <article className="metric-card"><div className="metric-top"><span>{label}</span><span className={`metric-icon ${tone}`}>{icon}</span></div><strong>{value}</strong><div className="metric-change"><b>↗ {change}</b><span> so với tháng trước</span></div></article>;
}

function RevenueChart() {
  const points = '0,96 36,82 72,88 108,63 144,76 180,51 216,61 252,35 288,45 324,24 360,33 396,7';
  return <div className="chart-wrap"><div className="chart-labels"><span>160tr</span><span>120tr</span><span>80tr</span><span>40tr</span><span>0</span></div><div className="chart-plot"><div className="chart-gridlines"><i/><i/><i/><i/><i/></div><svg viewBox="0 0 396 110" preserveAspectRatio="none" aria-label="Biểu đồ doanh thu"><defs><linearGradient id="fill" x1="0" x2="0" y1="0" y2="1"><stop offset="0" stopColor="#719587" stopOpacity=".24"/><stop offset="1" stopColor="#719587" stopOpacity="0"/></linearGradient></defs><polygon points={`0,110 ${points} 396,110`} fill="url(#fill)"/><polyline points={points} fill="none" stroke="#457263" strokeWidth="2.5" vectorEffect="non-scaling-stroke"/><circle cx="396" cy="7" r="4" fill="#fff" stroke="#457263" strokeWidth="2" vectorEffect="non-scaling-stroke"/></svg><div className="chart-months"><span>01 TH11</span><span>05 TH11</span><span>10 TH11</span><span>15 TH11</span><span>20 TH11</span><span>25 TH11</span><span>30 TH11</span></div></div></div>;
}

export default function DashboardPage() {
  const { data } = useQuery({ queryKey: ['admin-stats'], queryFn: () => apiData<Stats>(http.get('/admin/stats/summary')), retry: false });
  const stats = data ?? demoStats;
  const displayRevenue = data?.revenue ?? 0;
  return <main className="admin-content"><div className="page-title-row"><div><p className="admin-eyebrow">THỨ HAI, 30 THÁNG 11, 2026</p><h1>Chào buổi sáng, Admin <span>✳</span></h1><p>Đây là những gì đang diễn ra tại cửa hàng hôm nay.</p></div><button className="outline-action">↓ TẢI BÁO CÁO</button></div>
    <section className="metric-grid"><MetricCard label="DOANH THU THÁNG" value={formatVnd(displayRevenue)} change="12,8%" icon="↗" tone="mint"/><MetricCard label="ĐƠN HÀNG" value={String(stats.orderCount)} change="8,2%" icon="▧" tone="lavender"/><MetricCard label="CHỜ XỬ LÝ" value={String(stats.pendingOrders)} change="Cần chú ý" icon="◷" tone="peach"/><MetricCard label="KHÁCH HÀNG" value={String(stats.customerCount)} change="5,4%" icon="♙" tone="blue"/></section>
    <section className="dashboard-grid"><article className="panel revenue-panel"><div className="panel-heading"><div><span>HIỆU SUẤT</span><h2>Doanh thu cửa hàng</h2></div><select aria-label="Khoảng thời gian"><option>30 ngày qua</option><option>7 ngày qua</option><option>Năm nay</option></select></div><div className="revenue-total"><strong>{formatVnd(displayRevenue)}</strong><span>Doanh thu nền và các đơn đã thanh toán trong tháng</span></div><RevenueChart/></article>
      <article className="panel channel-panel"><div className="panel-heading"><div><span>ĐƠN HÀNG</span><h2>Tình trạng hôm nay</h2></div><button className="more-button">···</button></div><div className="donut-wrap"><div className="donut"><div><strong>{stats.orderCount}</strong><small>TỔNG ĐƠN</small></div></div><div className="donut-legend"><p><i className="legend-green"/>Hoàn thành <b>64%</b></p><p><i className="legend-sand"/>Đang xử lý <b>23%</b></p><p><i className="legend-light"/>Chờ thanh toán <b>13%</b></p></div></div><a href="/orders" className="panel-link">XEM TẤT CẢ ĐƠN HÀNG ↗</a></article></section>
    <section className="panel table-panel"><div className="panel-heading"><div><span>SẢN PHẨM</span><h2>Bán chạy nhất</h2></div><a href="/products" className="panel-link">XEM TẤT CẢ ↗</a></div><div className="admin-table"><div className="table-head"><span>SẢN PHẨM</span><span>MÃ SKU</span><span>ĐÃ BÁN</span><span>DOANH THU</span><span>TRẠNG THÁI</span></div>{(stats.topProducts ?? demoStats.topProducts ?? []).map((product, index) => <div className="table-row" key={product.name}><span><i className={`product-thumb thumb-${index}`} />{product.name}</span><span>{product.sku ?? '—'}</span><span>{product.quantity}</span><span>{formatVnd(product.revenue ?? 0)}</span><span><b className="status-pill in-stock">ĐANG BÁN</b></span></div>)}</div></section>
  </main>;
}
