import { useEffect, useMemo, useRef } from 'react';
import { useQuery } from '@tanstack/react-query';
import { useSearchParams } from 'react-router-dom';
import { CatalogApiAdapter } from '@fashion/core';
import ProductCard from '../components/ProductCard';
import { demoProducts, productPrice } from '../catalog';

const catalog = new CatalogApiAdapter();

export default function ProductsPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const searchInput = useRef<HTMLInputElement>(null);
  const query = searchParams.get('q') ?? '';
  const sort = searchParams.get('sort') ?? 'newest';
  const gender = searchParams.get('gender');
  const { data } = useQuery({ queryKey: ['products', sort], queryFn: () => catalog.list({ page: 0, size: 24, sort }), retry: false });
  useEffect(() => {
    if (searchParams.get('focus') !== 'search') return;
    searchInput.current?.scrollIntoView({ behavior: 'smooth', block: 'center' });
    searchInput.current?.focus({ preventScroll: true });
    const next = new URLSearchParams(searchParams);
    next.delete('focus');
    setSearchParams(next, { replace: true });
  }, [searchParams, setSearchParams]);

  const products = useMemo(() => {
    const normalizedQuery = query.trim().toLocaleLowerCase('vi');
    const filtered = (data?.items?.length ? data.items : demoProducts)
      .filter((item) => !gender || item.gender?.toUpperCase() === gender)
      .filter((item) => !normalizedQuery || item.name.toLocaleLowerCase('vi').includes(normalizedQuery));
    if (sort === 'priceAsc') return [...filtered].sort((a, b) => productPrice(a) - productPrice(b));
    if (sort === 'priceDesc') return [...filtered].sort((a, b) => productPrice(b) - productPrice(a));
    return filtered;
  }, [data, gender, query, sort]);

  const updateParam = (key: string, value: string) => {
    const next = new URLSearchParams(searchParams);
    if (value) next.set(key, value);
    else next.delete(key);
    setSearchParams(next, { replace: true });
  };

  return <main className="page-shell"><div className="breadcrumb">TRANG CHỦ / CỬA HÀNG</div>
    <section className="shop-intro"><p className="eyebrow">BỘ SƯU TẬP ÉLAN</p><h1>Mặc theo<br /><em>cách của bạn.</em></h1><p>Mỗi thiết kế là một lời mời sống chậm hơn và chọn lựa có chủ đích.</p></section>
    <div className="shop-toolbar"><span>{products.length} SẢN PHẨM</span><div className="shop-controls"><label className="search-box"><span>⌕</span><input ref={searchInput} value={query} onChange={(event) => updateParam('q', event.target.value)} placeholder="Tìm sản phẩm" /></label>
      <select aria-label="Sắp xếp sản phẩm" value={sort} onChange={(event) => updateParam('sort', event.target.value)}><option value="newest">Mới nhất</option><option value="priceAsc">Giá thấp đến cao</option><option value="priceDesc">Giá cao đến thấp</option><option value="bestSelling">Bán chạy</option></select></div></div>
    <div className="product-grid shop-grid">{products.map((product, index) => <ProductCard key={product.id} product={product} index={index} />)}</div>
    {products.length === 0 && <p className="empty-state">Chưa tìm thấy sản phẩm phù hợp.</p>}
  </main>;
}
