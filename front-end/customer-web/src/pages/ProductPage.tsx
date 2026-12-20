import { useState } from 'react';
import { useParams } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { CatalogApiAdapter, cartStore, formatVnd } from '@fashion/core';
import { demoProducts, displayProduct, productPrice } from '../catalog';

const catalog = new CatalogApiAdapter();

export default function ProductPage() {
  const { slug = '' } = useParams();
  const { data } = useQuery({ queryKey: ['product', slug], queryFn: () => catalog.bySlug(slug), retry: false });
  const product = displayProduct(data ?? demoProducts.find((item) => item.slug === slug) ?? demoProducts[0]);
  const [size, setSize] = useState('M');
  const [added, setAdded] = useState(false);
  const image = product.primaryImage ?? demoProducts[0].primaryImage ?? '';
  const price = productPrice(product);
  return <main className="page-shell detail-shell"><div className="breadcrumb">TRANG CHỦ / SẢN PHẨM / {product.name.toUpperCase()}</div>
    <section className="detail-layout"><div className="detail-gallery"><img src={image} alt={product.name} /><div className="detail-thumbnails"><img src={image} alt="Góc nhìn sản phẩm"/><img src={image} alt="Chất liệu sản phẩm"/></div></div>
      <div className="detail-copy"><p className="eyebrow">ÉLAN ESSENTIALS · 2026</p><h1>{product.name}</h1><div className="detail-price">{product.salePrice && <del>{formatVnd(product.basePrice)}</del>}<strong>{formatVnd(price)}</strong></div>
        <p className="detail-description">Một thiết kế tối giản với phom dáng phóng khoáng, được hoàn thiện từ chất liệu tuyển chọn cho cảm giác nhẹ nhàng suốt ngày dài.</p>
        <div className="option-block"><div className="option-title"><span>KÍCH CỠ</span><button type="button">Hướng dẫn chọn size</button></div><div className="size-list">{['S', 'M', 'L', 'XL'].map((value) => <button type="button" className={size === value ? 'size-option selected' : 'size-option'} onClick={() => setSize(value)} key={value}>{value}</button>)}</div></div>
        <div className="option-block"><div className="option-title"><span>MÀU SẮC</span><span>Olive / 02</span></div><div className="color-list"><button className="color-option olive" aria-label="Olive"/><button className="color-option sand" aria-label="Sand"/><button className="color-option black" aria-label="Black"/></div></div>
        <button type="button" className="button button-dark add-button" onClick={() => { cartStore.add({ productId: product.id, slug: product.slug, name: product.name, price, image, size, color: 'Olive' }); setAdded(true); }}>{added ? 'ĐÃ THÊM VÀO TÚI ✓' : 'THÊM VÀO TÚI'} <span>↗</span></button>
        <div className="detail-perks"><p>↗ Giao hàng miễn phí từ 1.500.000₫</p><p>↗ Đổi trả trong vòng 14 ngày</p><p>↗ Thanh toán an toàn, linh hoạt</p></div>
      </div></section>
  </main>;
}
