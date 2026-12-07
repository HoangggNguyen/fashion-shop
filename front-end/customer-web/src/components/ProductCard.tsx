import { Link } from 'react-router-dom';
import { formatVnd, type Product } from '@fashion/core';
import { displayProduct, productPrice } from '../catalog';

export default function ProductCard({ product: rawProduct, index = 0 }: { product: Product; index?: number }) {
  const product = displayProduct(rawProduct);
  return <article className="product-card" style={{ animationDelay: `${index * 55}ms` }}>
    <Link className="product-image-wrap" to={`/products/${product.slug}`}>
      <img src={product.primaryImage} alt={product.name} loading="lazy" />
      {product.salePrice && <span className="product-tag">ĐANG ƯU ĐÃI</span>}
      <span className="favorite" aria-hidden="true">♡</span>
    </Link>
    <div className="product-meta"><div><Link to={`/products/${product.slug}`} className="product-name">{product.name}</Link>
      <div className="swatches"><i /><i /><i /></div></div>
      <div className="product-prices">{product.salePrice && <del>{formatVnd(product.basePrice)}</del>}<strong>{formatVnd(productPrice(product))}</strong></div></div>
  </article>;
}
