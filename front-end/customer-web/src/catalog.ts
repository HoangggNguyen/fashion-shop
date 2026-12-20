import type { Product } from '@fashion/core';

export const demoProducts: Product[] = [
  { id: 1, name: 'Áo khoác linen dáng rộng', slug: 'ao-khoac-linen', basePrice: 1280000, salePrice: 1090000, primaryImage: 'https://images.unsplash.com/photo-1539109136881-3be0616acf4b?auto=format&fit=crop&w=900&q=85', gender: 'WOMEN', status: 'ACTIVE' },
  { id: 2, name: 'Sơ mi cotton cổ mở', slug: 'so-mi-cotton', basePrice: 890000, primaryImage: 'https://images.unsplash.com/photo-1598554747436-c9293d6a588f?auto=format&fit=crop&w=900&q=85', gender: 'MEN', status: 'ACTIVE' },
  { id: 3, name: 'Quần suông tailored', slug: 'quan-suong-tailored', basePrice: 1190000, salePrice: 990000, primaryImage: 'https://images.unsplash.com/photo-1548883354-7622d03aca27?auto=format&fit=crop&w=900&q=85', gender: 'MEN', status: 'ACTIVE' },
  { id: 4, name: 'Đầm midi Solène', slug: 'dam-midi-solene', basePrice: 1590000, primaryImage: 'https://images.unsplash.com/photo-1566174053879-31528523f8ae?auto=format&fit=crop&w=900&q=85', gender: 'WOMEN', status: 'ACTIVE' },
  { id: 5, name: 'Áo thun organic essential', slug: 'ao-thun-organic', basePrice: 590000, primaryImage: 'https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?auto=format&fit=crop&w=900&q=85', gender: 'MEN', status: 'ACTIVE' },
  { id: 6, name: 'Túi đeo vai mini', slug: 'tui-deo-vai-mini', basePrice: 980000, primaryImage: 'https://images.unsplash.com/photo-1584917865442-de89df76afd3?auto=format&fit=crop&w=900&q=85', gender: 'WOMEN', status: 'ACTIVE' },
];

export function productPrice(product: Product): number {
  return product.salePrice ?? product.basePrice;
}

export function displayProduct(product: Product): Product {
  return {
    ...product,
    primaryImage: product.primaryImage || demoProducts.find((item) => item.id === product.id)?.primaryImage || demoProducts[0].primaryImage,
  };
}
