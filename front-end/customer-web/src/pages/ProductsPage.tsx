import { useMemo, useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { CatalogApiAdapter } from '@fashion/core';
import ProductCard from '../components/ProductCard';
import { demoProducts } from '../catalog';

const catalog = new CatalogApiAdapter();

export default function ProductsPage() {
  const [query, setQuery] = useState('');
  const [sort, setSort] = useState('newest');
  const { data } = useQuery({ queryKey: ['products', sort], queryFn: () => catalog.list({ page: 0, size: 24, sort }), retry: false });
  const products = useMemo(() => (data?.items?.length ? data.items : demoProducts)
    .filter((item) => item.name.toLowerCase().includes(query.toLowerCase())), [data, query]);
  return <main className="page-shell"><div className="breadcrumb">TRANG CHỦ / CỬA HÀNG</div>
    <section className="shop-intro"><p className="eyebrow">BỘ SƯU TẬP ÉLAN</p><h1>Mặc theo<br /><em>cách của bạn.</em></h1><p>Mỗi thiết kế là một lời mời sống chậm hơn và chọn lựa có chủ đích.</p></section>
    <div className="shop-toolbar"><span>{products.length} SẢN PHẨM</span><div className="shop-controls"><label className="search-box"><span>⌕</span><input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Tìm sản phẩm" /></label>
      <select aria-label="Sắp xếp sản phẩm" value={sort} onChange={(event) => setSort(event.target.value)}><option value="newest">Mới nhất</option><option value="priceAsc">Giá thấp đến cao</option><option value="priceDesc">Giá cao đến thấp</option><option value="bestSelling">Bán chạy</option></select></div></div>
    <div className="product-grid shop-grid">{products.map((product, index) => <ProductCard key={product.id} product={product} index={index} />)}</div>
    {products.length === 0 && <p className="empty-state">Chưa tìm thấy sản phẩm phù hợp.</p>}
  </main>;
}
